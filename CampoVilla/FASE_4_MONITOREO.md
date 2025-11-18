# MONITOREO AVANZADO CON ACTUATOR Y PROMETHEUS

## 📊 SISTEMA DE MONITOREO IMPLEMENTADO

He implementado un sistema completo de **monitoreo y métricas personalizadas** usando Spring Boot Actuator y Micrometer.

---

## 🚀 CARACTERÍSTICAS

### **1. Health Indicators Personalizados**
- ✅ **DatabaseHealthIndicator** - Estado de conexión MySQL + estadísticas
- ✅ **DiskSpaceHealthIndicator** - Espacio en disco disponible
- ✅ Health checks automáticos de Spring Boot

### **2. Métricas Personalizadas**
- ✅ `reservas.creadas.total` - Contador de reservas creadas
- ✅ `reservas.canceladas.total` - Contador de cancelaciones
- ✅ `pagos.completados.total` - Contador de pagos exitosos
- ✅ `usuarios.registrados.total` - Contador de registros
- ✅ `reservas.duracion` - Timer de performance

### **3. Endpoint Personalizado**
- ✅ `/actuator/system-stats` - Estadísticas completas del sistema

### **4. Soporte Prometheus**
- ✅ Métricas en formato Prometheus
- ✅ Endpoint `/actuator/prometheus`
- ✅ Listo para Grafana

---

## 📡 ENDPOINTS DISPONIBLES

### **1. Health Check**
```http
GET /actuator/health
```

**Respuesta:**
```json
{
  "status": "UP",
  "components": {
    "database": {
      "status": "UP",
      "details": {
        "database": "MySQL",
        "status": "Connected",
        "totalReservas": 150,
        "totalUsuarios": 45
      }
    },
    "diskSpace": {
      "status": "UP",
      "details": {
        "freeSpace": "50.23 GB",
        "totalSpace": "500.00 GB",
        "usedPercentage": "89.95%"
      }
    },
    "ping": {
      "status": "UP"
    }
  }
}
```

### **2. Información de la Aplicación**
```http
GET /actuator/info
```

**Respuesta:**
```json
{
  "app": {
    "name": "Campo Villa - Sistema de Reservas",
    "description": "Sistema Web de Gestión de Reservas de Canchas Deportivas",
    "version": "1.0.0",
    "encoding": "UTF-8",
    "java": {
      "version": "21"
    }
  }
}
```

### **3. Métricas del Sistema**
```http
GET /actuator/metrics
```

**Respuesta:**
```json
{
  "names": [
    "jvm.memory.used",
    "jvm.gc.pause",
    "process.cpu.usage",
    "http.server.requests",
    "reservas.creadas.total",
    "reservas.canceladas.total",
    "pagos.completados.total",
    "usuarios.registrados.total",
    "reservas.duracion",
    ...
  ]
}
```

### **4. Métrica Específica**
```http
GET /actuator/metrics/reservas.creadas.total
```

**Respuesta:**
```json
{
  "name": "reservas.creadas.total",
  "description": "Total de reservas creadas",
  "measurements": [
    {
      "statistic": "COUNT",
      "value": 150.0
    }
  ],
  "availableTags": [
    {
      "tag": "tipo",
      "values": ["reserva"]
    }
  ]
}
```

### **5. Estadísticas del Sistema (Custom)**
```http
GET /actuator/system-stats
```

**Respuesta:**
```json
{
  "totalReservas": 150,
  "totalUsuarios": 45,
  "totalCanchas": 8,
  "totalPagos": 120,
  "usuariosActivos": 42,
  "reservasPorEstado": {
    "pendientes": 5,
    "confirmadas": 35,
    "completadas": 95,
    "canceladas": 15
  },
  "canchasPorEstado": {
    "disponibles": 7,
    "enMantenimiento": 1
  },
  "ingresosTotales": 15750.50,
  "timestamp": "2025-01-20T15:30:45.123"
}
```

### **6. Prometheus Metrics**
```http
GET /actuator/prometheus
```

**Respuesta (formato Prometheus):**
```prometheus
# HELP reservas_creadas_total Total de reservas creadas
# TYPE reservas_creadas_total counter
reservas_creadas_total{tipo="reserva"} 150.0

# HELP reservas_canceladas_total Total de reservas canceladas
# TYPE reservas_canceladas_total counter
reservas_canceladas_total{tipo="reserva"} 15.0

# HELP pagos_completados_total Total de pagos completados
# TYPE pagos_completados_total counter
pagos_completados_total{tipo="pago"} 120.0

# HELP jvm_memory_used_bytes The amount of used memory
# TYPE jvm_memory_used_bytes gauge
jvm_memory_used_bytes{area="heap",id="G1 Survivor Space"} 8388608.0
```

---

## 🔧 CONFIGURACIÓN

### **application.properties**
```properties
# Actuator Endpoints
management.endpoints.web.exposure.include=health,info,metrics,prometheus,system-stats
management.endpoint.health.show-details=when-authorized
management.endpoint.health.show-components=always
management.metrics.export.prometheus.enabled=true
management.metrics.distribution.percentiles-histogram.http.server.requests=true

# Application Info
info.app.name=Campo Villa - Sistema de Reservas
info.app.description=Sistema Web de Gestión de Reservas de Canchas Deportivas
info.app.version=1.0.0
info.app.encoding=@project.build.sourceEncoding@
info.app.java.version=@java.version@
```

### **Seguridad**
En producción, los endpoints de Actuator están protegidos y requieren rol ADMIN:

```java
// SecurityConfig.java
.requestMatchers("/actuator/**").hasRole("ADMIN")
```

---

## 📈 INTEGRACIÓN CON PROMETHEUS Y GRAFANA

### **1. Configurar Prometheus**

Crear `prometheus.yml`:
```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'campovilla'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:8080']
```

### **2. Iniciar Prometheus**
```bash
# Descargar Prometheus
wget https://github.com/prometheus/prometheus/releases/download/v2.45.0/prometheus-2.45.0.linux-amd64.tar.gz
tar xvf prometheus-*.tar.gz
cd prometheus-*

# Iniciar
./prometheus --config.file=prometheus.yml
```

Acceder a: http://localhost:9090

### **3. Configurar Grafana**

```bash
# Descargar Grafana
wget https://dl.grafana.com/oss/release/grafana-10.2.0.linux-amd64.tar.gz
tar -zxvf grafana-*.tar.gz
cd grafana-*

# Iniciar
./bin/grafana-server
```

Acceder a: http://localhost:3000 (admin/admin)

**Agregar Data Source:**
1. Configuration → Data Sources
2. Add data source → Prometheus
3. URL: `http://localhost:9090`
4. Save & Test

**Crear Dashboard:**
1. Import Dashboard ID: 4701 (JVM Micrometer)
2. O crear custom dashboard con tus métricas

### **4. Queries de Grafana Útiles**

```promql
# Total de reservas creadas (rate)
rate(reservas_creadas_total[5m])

# Reservas por estado
reservas_por_estado

# Uso de memoria JVM
jvm_memory_used_bytes{area="heap"}

# Latencia de requests HTTP
http_server_requests_seconds_sum / http_server_requests_seconds_count

# CPU Usage
process_cpu_usage
```

---

## 🧪 PROBAR ENDPOINTS

### **Con Curl**
```bash
# Health check
curl http://localhost:8080/actuator/health

# Info
curl http://localhost:8080/actuator/info

# Métricas generales
curl http://localhost:8080/actuator/metrics

# Métrica específica
curl http://localhost:8080/actuator/metrics/reservas.creadas.total

# Stats personalizadas (requiere autenticación ADMIN)
curl -u admin:password http://localhost:8080/actuator/system-stats

# Prometheus
curl http://localhost:8080/actuator/prometheus
```

### **Con Navegador**
```
http://localhost:8080/actuator/health
http://localhost:8080/actuator/info
http://localhost:8080/actuator/metrics
http://localhost:8080/actuator/system-stats
```

---

## 📊 DASHBOARDS RECOMENDADOS PARA GRAFANA

### **Dashboard 1: Overview del Sistema**
- Total de usuarios activos
- Reservas por estado (pie chart)
- Ingresos totales (gauge)
- Tendencia de reservas (time series)

### **Dashboard 2: Performance**
- Latencia de requests HTTP
- Throughput (requests/segundo)
- Duración de procesamiento de reservas
- Tasa de errores

### **Dashboard 3: Recursos del Sistema**
- Uso de memoria JVM
- Uso de CPU
- Espacio en disco
- Conexiones a BD activas

### **Dashboard 4: Negocio**
- Reservas creadas vs canceladas
- Conversión de pagos
- Top canchas más reservadas
- Ingresos por día/semana/mes

---

## 🔔 ALERTAS RECOMENDADAS

### **1. Alta Latencia**
```promql
rate(http_server_requests_seconds_sum[5m]) / rate(http_server_requests_seconds_count[5m]) > 1.0
```

### **2. Tasa de Errores Alta**
```promql
rate(http_server_requests_total{status=~"5.."}[5m]) / rate(http_server_requests_total[5m]) > 0.05
```

### **3. Poco Espacio en Disco**
```
disk_free_bytes < 1073741824  # Menos de 1 GB
```

### **4. Alto Uso de Memoria**
```promql
jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"} > 0.9
```

---

## 📱 EJEMPLO: DASHBOARD DE MONITOREO EN REACT

```jsx
// src/components/SystemMonitor.jsx
import React, { useEffect, useState } from 'react';
import axios from 'axios';

function SystemMonitor() {
  const [stats, setStats] = useState(null);
  const [health, setHealth] = useState(null);

  useEffect(() => {
    const fetchData = async () => {
      const [statsRes, healthRes] = await Promise.all([
        axios.get('/actuator/system-stats'),
        axios.get('/actuator/health')
      ]);
      setStats(statsRes.data);
      setHealth(healthRes.data);
    };

    fetchData();
    const interval = setInterval(fetchData, 30000); // Actualizar cada 30s

    return () => clearInterval(interval);
  }, []);

  if (!stats || !health) return <div>Cargando...</div>;

  return (
    <div className="monitoring-dashboard">
      <div className="card">
        <h3>Estado del Sistema</h3>
        <div className={`status ${health.status.toLowerCase()}`}>
          {health.status}
        </div>
      </div>

      <div className="card">
        <h3>Estadísticas</h3>
        <div className="stats-grid">
          <div className="stat">
            <span className="label">Total Reservas</span>
            <span className="value">{stats.totalReservas}</span>
          </div>
          <div className="stat">
            <span className="label">Usuarios Activos</span>
            <span className="value">{stats.usuariosActivos}</span>
          </div>
          <div className="stat">
            <span className="label">Ingresos Totales</span>
            <span className="value">S/ {stats.ingresosTotales.toFixed(2)}</span>
          </div>
        </div>
      </div>

      <div className="card">
        <h3>Reservas por Estado</h3>
        <ul>
          <li>Pendientes: {stats.reservasPorEstado.pendientes}</li>
          <li>Confirmadas: {stats.reservasPorEstado.confirmadas}</li>
          <li>Completadas: {stats.reservasPorEstado.completadas}</li>
          <li>Canceladas: {stats.reservasPorEstado.canceladas}</li>
        </ul>
      </div>
    </div>
  );
}

export default SystemMonitor;
```

---

## ✅ ARCHIVOS CREADOS

- `MetricsConfig.java` - Configuración de métricas personalizadas
- `DatabaseHealthIndicator.java` - Health check de BD
- `DiskSpaceHealthIndicator.java` - Health check de disco
- `SystemStatsEndpoint.java` - Endpoint personalizado de estadísticas

---

## 🚀 PRÓXIMOS PASOS

1. **Configurar alertas en Grafana** - Notificaciones por email/Slack
2. **Agregar más métricas de negocio** - Tasa de conversión, churn, etc.
3. **Implementar APM** - Distributed tracing con Zipkin/Jaeger
4. **Log aggregation** - ELK Stack (Elasticsearch, Logstash, Kibana)
5. **Monitoreo de frontend** - Sentry, New Relic

---

**Sistema de Monitoreo Avanzado implementado exitosamente ✅**

Accede a:
- 👉 http://localhost:8080/actuator/health
- 👉 http://localhost:8080/actuator/system-stats
- 👉 http://localhost:8080/actuator/prometheus
