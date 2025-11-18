# 🔧 Corrección del Dashboard - Campo Villa

## ❌ Problema Identificado

El dashboard mostraba "Cargando datos..." y los gráficos no se renderizaban porque:

1. **Spring Security bloqueaba `/pago/api`** - Las peticiones AJAX fallaban con error 401/403
2. **Serialización de fechas inconsistente** - Java SQL types (Date, Time) se serializan como arrays o objetos
3. **Sin manejo de errores** - Los fallos en carga de datos no se mostraban al usuario
4. **Sin soporte para respuestas paginadas** - El dashboard esperaba arrays simples

## ✅ Soluciones Implementadas

### 1. SecurityConfig.java
**Permitir acceso sin autenticación a `/pago/api/**`:**

```java
.requestMatchers("/cancha/api/**", "/reserva/api/**", "/usuario/api/**", "/pago/api/**").permitAll()
```

Ahora todas las APIs necesarias para el dashboard están permitidas.

### 2. dashboard.html - JavaScript Mejorado

#### a) Carga de datos con manejo de errores:
```javascript
async function cargarDatos() {
    try {
        const [reservasRes, pagosRes, canchasRes, usuariosRes] = await Promise.all([
            fetch('/reserva/api?size=1000'),
            fetch('/pago/api'),
            fetch('/cancha/api'),
            fetch('/usuario/api')
        ]);

        if (!reservasRes.ok || !pagosRes.ok || !canchasRes.ok || !usuariosRes.ok) {
            throw new Error('Error al cargar datos del servidor');
        }

        // Manejar respuestas paginadas o listas directas
        const reservasData = await reservasRes.json();
        reservas = Array.isArray(reservasData) ? reservasData : (reservasData.reservas || []);
        
        console.log('Datos cargados:', {
            reservas: reservas.length,
            pagos: pagos.length,
            canchas: canchas.length,
            usuarios: usuarios.length
        });
    } catch (error) {
        alert('⚠️ Error al cargar datos del dashboard');
    }
}
```

#### b) Manejo robusto de formatos de fecha:
```javascript
function filtrarPorPeriodo(items, fechaCampo = 'fechaReserva') {
    return items.filter(item => {
        if (!item || !item[fechaCampo]) return false;
        
        let fecha;
        // Soporta múltiples formatos:
        if (Array.isArray(fechaValor)) {
            // [2025, 11, 18]
            fecha = new Date(fechaValor[0], fechaValor[1] - 1, fechaValor[2]);
        } else if (fechaValor?.year) {
            // {year: 2025, month: 11, day: 18}
            fecha = new Date(fechaValor.year, fechaValor.month - 1, fechaValor.day);
        } else {
            // "2025-11-18"
            fecha = new Date(fechaValor);
        }
        
        // Lógica de filtrado por período...
    });
}
```

#### c) Gráficos con manejo de errores:
```javascript
function crearGraficoReservasPorDia(reservasFiltradas) {
    reservasFiltradas.forEach(r => {
        try {
            let fecha;
            if (Array.isArray(r.fechaReserva)) {
                fecha = new Date(r.fechaReserva[0], r.fechaReserva[1] - 1, r.fechaReserva[2]);
            } else if (r.fechaReserva?.year) {
                fecha = new Date(r.fechaReserva.year, r.fechaReserva.month - 1, r.fechaReserva.day);
            } else {
                fecha = new Date(r.fechaReserva);
            }
            
            const diaStr = fecha.toLocaleDateString('es-ES', { weekday: 'short' });
            dias[diaStr] = (dias[diaStr] || 0) + 1;
        } catch (e) {
            console.warn('Error procesando fecha:', r.fechaReserva);
        }
    });
}
```

#### d) Tablas con formateo robusto:
```javascript
// Formatear fecha en tabla
let fechaStr = '-';
try {
    if (Array.isArray(r.fechaReserva)) {
        fechaStr = new Date(r.fechaReserva[0], r.fechaReserva[1] - 1, r.fechaReserva[2]).toLocaleDateString('es-ES');
    } else if (r.fechaReserva?.year) {
        fechaStr = new Date(r.fechaReserva.year, r.fechaReserva.month - 1, r.fechaReserva.day).toLocaleDateString('es-ES');
    } else {
        fechaStr = new Date(r.fechaReserva).toLocaleDateString('es-ES');
    }
} catch (e) {}

// Formatear hora en tabla
let horaStr = '-';
try {
    if (Array.isArray(r.horaInicio)) {
        horaStr = `${String(r.horaInicio[0]).padStart(2, '0')}:${String(r.horaInicio[1] || 0).padStart(2, '0')}`;
    } else if (r.horaInicio?.hour !== undefined) {
        horaStr = `${String(r.horaInicio.hour).padStart(2, '0')}:${String(r.horaInicio.minute || 0).padStart(2, '0')}`;
    } else if (typeof r.horaInicio === 'string') {
        horaStr = r.horaInicio.substring(0, 5);
    }
} catch (e) {}
```

## 🚀 Cómo Probar

### Paso 1: Reiniciar la aplicación
```bash
# Detener la aplicación actual (Ctrl+C)
# Ejecutar nuevamente:
mvn spring-boot:run
```

### Paso 2: Abrir el Dashboard
http://localhost:8080/dashboard

### Paso 3: Verificar en consola del navegador (F12)
Deberías ver:
```
Datos cargados: {reservas: X, pagos: Y, canchas: Z, usuarios: W}
```

### Paso 4: Verificar gráficos renderizados
- ✅ Gráfico de barras "Reservas por Día"
- ✅ Gráfico de dona "Distribución por Estado"
- ✅ Gráfico de línea "Ingresos por Semana"
- ✅ Gráfico de barras horizontales "Canchas Más Populares"

### Paso 5: Verificar filtros de período
- Clic en "Hoy", "Esta Semana", "Este Mes", "Este Año"
- Los gráficos y estadísticas deben actualizarse

## 📊 Datos de Prueba Necesarios

Para que el dashboard muestre gráficos, necesitas datos en la BD:

### Verificar reservas:
```sql
SELECT COUNT(*) FROM reserva;
SELECT * FROM reserva LIMIT 5;
```

### Verificar pagos:
```sql
SELECT COUNT(*) FROM pago;
SELECT * FROM pago LIMIT 5;
```

### Si no hay datos, insertar pruebas:
```sql
-- Ejemplo: insertar pago de prueba
INSERT INTO pago (id_reserva, id_metodo_pago, monto, fecha_pago, estado)
VALUES (1, 1, 50.00, NOW(), 'Completado');

-- Más reservas con diferentes estados
UPDATE reserva SET estado = 'Confirmada' WHERE id_reserva = 1;
UPDATE reserva SET estado = 'Pendiente de Pago' WHERE id_reserva = 2;
UPDATE reserva SET estado = 'Cancelada' WHERE id_reserva = 3;
```

## 🎯 Resultado Esperado

### Estadísticas (Tarjetas Superiores):
- ✅ Total Reservas: Número > 0
- ✅ Ingresos Totales: $XX.XX
- ✅ Tasa de Ocupación: XX%
- ✅ Clientes Activos: Número > 0

### Gráficos:
- ✅ **Reservas por Día**: Barras azules por día de la semana
- ✅ **Distribución por Estado**: Dona con colores (verde=confirmada, amarillo=pendiente, rojo=cancelada)
- ✅ **Ingresos por Semana**: Línea verde con tendencia de ingresos
- ✅ **Canchas Más Populares**: Barras horizontales moradas

### Tablas:
- ✅ **Clientes Más Frecuentes**: Top 5 clientes con más reservas
- ✅ **Próximas Reservas**: Siguientes 5 reservas ordenadas por fecha

## 🐛 Troubleshooting

### 1. Los gráficos no aparecen:

**Verificar consola del navegador (F12):**
```javascript
// Debe mostrar datos cargados, no errores
Datos cargados: {reservas: 10, pagos: 8, canchas: 5, usuarios: 15}
```

**Si hay errores 401/403:**
- Verifica que reiniciaste la aplicación
- Verifica SecurityConfig tiene `/pago/api/**` permitido

**Si hay errores de Chart.js:**
- Verifica que se carga: `https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js`
- Abre Network tab y busca `chart.umd.min.js`

### 2. Las estadísticas muestran 0:

**No hay datos en la base de datos:**
```sql
SELECT COUNT(*) FROM reserva;  -- Debe ser > 0
SELECT COUNT(*) FROM pago;     -- Debe ser > 0
SELECT COUNT(*) FROM cancha;   -- Debe ser > 0
SELECT COUNT(*) FROM usuario;  -- Debe ser > 0
```

**Los filtros de período son muy restrictivos:**
- Intenta "Este Año" o "Este Mes"
- Verifica que las fechas de reservas sean recientes

### 3. Error "Cannot read property 'year' of undefined":

**Las fechas vienen en formato array:**
```javascript
// Verificar en consola:
console.log(reservas[0].fechaReserva);
// Resultado correcto: [2025, 11, 18] o "2025-11-18"
```

**Si el formato es inesperado:**
- El código ahora maneja 3 formatos automáticamente
- Revisa logs del servidor para ver errores de serialización

### 4. Gráficos vacíos pero hay datos:

**Fechas fuera del período seleccionado:**
```javascript
// En consola del navegador:
console.log('Período:', periodoActual);
console.log('Reservas filtradas:', filtrarPorPeriodo(reservas).length);
```

**Cambiar período a "Este Año" para ver todos los datos.**

## 📝 Formatos de Fecha/Hora Soportados

### java.sql.Date → JSON:
- **String**: `"2025-11-18"`
- **Array**: `[2025, 11, 18]`
- **Object**: `{year: 2025, month: 11, day: 18}`

### java.sql.Time → JSON:
- **String**: `"14:30:00"`
- **Array**: `[14, 30, 0]`
- **Object**: `{hour: 14, minute: 30, second: 0}`

### BigDecimal (monto) → JSON:
- **Number**: `50.00`
- **String**: `"50.00"`

**Todos estos formatos están manejados automáticamente por el código corregido.**

## ✨ Próximos Pasos

Una vez que el dashboard funcione correctamente:

1. ✅ Verificar que los 4 gráficos se rendericen
2. ✅ Probar los 4 filtros de período
3. ✅ Verificar las 2 tablas con datos
4. ✅ Validar que las estadísticas sean correctas
5. 🔜 Implementar endpoint `/dashboard/api/metricas` para centralizar cálculos
6. 🔜 Completar Fase 4 - Tareas 5 y 6

## 🔗 Recursos

- **Chart.js Documentation**: https://www.chartjs.org/docs/latest/
- **Spring Security Configuration**: https://docs.spring.io/spring-security/reference/servlet/configuration/java.html
- **Jackson Date Serialization**: https://www.baeldung.com/jackson-serialize-dates

---

**Nota**: Todos los cambios están aplicados. Solo necesitas **reiniciar la aplicación** para que los cambios de `SecurityConfig.java` surtan efecto.
