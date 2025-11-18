# FASE 4 - FUNCIONALIDADES AVANZADAS

## 📋 SISTEMAS IMPLEMENTADOS

### 1. ⭐ SISTEMA DE CALIFICACIONES Y RESEÑAS

#### **Características**
- ✅ Calificación de 1-5 estrellas
- ✅ Comentarios de texto (máx 1000 caracteres)
- ✅ Sistema de moderación (aprobación de reseñas)
- ✅ Reseñas verificadas (de reservas completadas)
- ✅ Reportar reseñas inapropiadas
- ✅ Respuestas del propietario a reseñas
- ✅ Estadísticas de calificación por cancha
- ✅ Top canchas mejor calificadas

#### **Modelo de Datos**
```sql
CREATE TABLE resena (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_cancha INT NOT NULL,
    id_reserva INT,
    calificacion INT CHECK (1-5),
    comentario TEXT,
    fecha_creacion DATETIME,
    aprobada BOOLEAN DEFAULT FALSE,
    verificada BOOLEAN DEFAULT FALSE,
    reportada BOOLEAN DEFAULT FALSE,
    respuesta_propietario TEXT,
    ...
);
```

#### **API Endpoints - Reseñas**

##### **Crear Reseña**
```http
POST /api/resenas
Content-Type: application/json

{
  "idUsuario": 1,
  "idCancha": 2,
  "idReserva": 15,
  "calificacion": 5,
  "comentario": "Excelente cancha, muy bien mantenida"
}
```

##### **Obtener Reseñas de una Cancha**
```http
GET /api/resenas/cancha/{idCancha}?page=0&size=10&sortBy=fechaCreacion&sortDir=desc
```

**Respuesta:**
```json
{
  "resenas": [
    {
      "id": 1,
      "nombreUsuario": "Juan Pérez",
      "calificacion": 5,
      "comentario": "Excelente cancha...",
      "fechaCreacion": "2025-01-15T10:30:00",
      "verificada": true,
      "respuestaPropietario": "Gracias por tu comentario"
    }
  ],
  "currentPage": 0,
  "totalItems": 25,
  "totalPages": 3
}
```

##### **Estadísticas de Calificación**
```http
GET /api/resenas/estadisticas/cancha/{idCancha}
```

**Respuesta:**
```json
{
  "promedioCalificacion": 4.6,
  "totalResenas": 48,
  "distribucionCalificaciones": {
    "5": 30,
    "4": 12,
    "3": 4,
    "2": 1,
    "1": 1
  }
}
```

##### **Top Canchas Mejor Calificadas**
```http
GET /api/resenas/top-canchas?limite=5
```

##### **Aprobar Reseña (ADMIN)**
```http
PUT /api/resenas/{id}/aprobar
Authorization: Bearer {token}
```

##### **Reportar Reseña Inapropiada**
```http
POST /api/resenas/{id}/reportar
Content-Type: application/json

{
  "motivo": "Contenido ofensivo o spam"
}
```

##### **Responder a Reseña (ADMIN)**
```http
POST /api/resenas/{id}/responder
Content-Type: application/json

{
  "respuesta": "Agradecemos tu comentario. Estamos trabajando en mejorar..."
}
```

---

### 2. 🎁 SISTEMA DE PROMOCIONES Y DESCUENTOS

#### **Características**
- ✅ Tipos de promociones: Porcentaje, Monto fijo, 2x1, Horas gratis
- ✅ Códigos promocionales únicos
- ✅ Promociones automáticas (sin código)
- ✅ Filtros por: cancha, tipo de cancha, fecha, hora, día de semana
- ✅ Límites de uso: total y por usuario
- ✅ Prioridad de aplicación
- ✅ Validación de monto mínimo
- ✅ Cálculo automático del mejor descuento

#### **Modelo de Datos**
```sql
CREATE TABLE promocion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(200),
    tipo VARCHAR(20), -- DESCUENTO_PORCENTAJE, DESCUENTO_FIJO, 2X1, HORAS_GRATIS
    descuento_porcentaje DOUBLE,
    descuento_fijo DOUBLE,
    fecha_inicio DATE,
    fecha_fin DATE,
    hora_inicio VARCHAR(5),
    hora_fin VARCHAR(5),
    dias_semana VARCHAR(50), -- '1,2,3,4,5'
    id_cancha INT,
    tipo_cancha VARCHAR(50),
    codigo_promocional VARCHAR(50) UNIQUE,
    requiere_codigo BOOLEAN,
    usos_maximos INT,
    usos_por_usuario INT,
    prioridad INT DEFAULT 1,
    ...
);

CREATE TABLE promocion_uso (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_promocion INT,
    id_usuario INT,
    id_reserva INT,
    monto_descuento DOUBLE,
    fecha_uso DATETIME
);
```

#### **API Endpoints - Promociones**

##### **Crear Promoción (ADMIN)**
```http
POST /api/promociones
Authorization: Bearer {token}
Content-Type: application/json

{
  "nombre": "Happy Hour",
  "descripcion": "20% de descuento de 14:00 a 17:00",
  "tipo": "DESCUENTO_PORCENTAJE",
  "descuentoPorcentaje": 20.0,
  "fechaInicio": "2025-01-20",
  "fechaFin": "2025-03-31",
  "horaInicio": "14:00",
  "horaFin": "17:00",
  "diasSemana": "1,2,3,4,5",
  "requiereCodigo": false,
  "prioridad": 3
}
```

##### **Crear Promoción con Código**
```http
POST /api/promociones
Content-Type: application/json

{
  "nombre": "Verano 2025",
  "tipo": "DESCUENTO_FIJO",
  "descuentoFijo": 20.0,
  "fechaInicio": "2025-01-15",
  "fechaFin": "2025-03-15",
  "codigoPromocional": "VERANO2025",
  "requiereCodigo": true,
  "usosMaximos": 100,
  "usosPorUsuario": 1,
  "prioridad": 5
}
```

##### **Obtener Promociones Activas**
```http
GET /api/promociones?page=0&size=10
```

##### **Validar Código Promocional**
```http
GET /api/promociones/validar-codigo/VERANO2025
```

**Respuesta:**
```json
{
  "id": 3,
  "nombre": "Verano 2025",
  "tipo": "DESCUENTO_FIJO",
  "descuentoFijo": 20.0,
  "vigente": true,
  "usosRestantes": 87
}
```

##### **Obtener Promociones Aplicables**
```http
GET /api/promociones/aplicables?idCancha=2&fecha=2025-01-20&horaReserva=15:00&monto=100.00
```

**Respuesta:**
```json
[
  {
    "id": 1,
    "nombre": "Happy Hour",
    "tipo": "DESCUENTO_PORCENTAJE",
    "descuentoPorcentaje": 20.0,
    "vigente": true
  },
  {
    "id": 2,
    "nombre": "Promoción de Bienvenida",
    "tipo": "DESCUENTO_PORCENTAJE",
    "descuentoPorcentaje": 15.0,
    "vigente": true
  }
]
```

##### **Calcular Mejor Descuento**
```http
POST /api/promociones/calcular-descuento
Content-Type: application/json

{
  "idCancha": 2,
  "fecha": "2025-01-20",
  "horaReserva": "15:00",
  "monto": 100.00,
  "codigoPromocional": "VERANO2025"
}
```

**Respuesta:**
```json
{
  "montoOriginal": 100.00,
  "descuento": 20.00,
  "montoFinal": 80.00,
  "porcentajeAhorro": 20.0,
  "promocionAplicada": {
    "id": 3,
    "nombre": "Verano 2025",
    "tipo": "DESCUENTO_FIJO"
  }
}
```

##### **Registrar Uso de Promoción**
```http
POST /api/promociones/{id}/registrar-uso
```

---

## 🔧 CONFIGURACIÓN Y DESPLIEGUE

### **1. Ejecutar Scripts de Base de Datos**

```sql
-- Ejecutar desde MySQL Workbench o consola MySQL
mysql -u root -p campovilla < database/resenas_promociones.sql
```

### **2. Configuración de Application Properties**

El sistema ya está configurado con las propiedades existentes. No se requieren cambios adicionales.

### **3. Verificar Dependencias en pom.xml**

Todas las dependencias necesarias ya están incluidas:
- Spring Data JPA
- Bean Validation (Jakarta)
- Spring Security
- Springdoc OpenAPI

---

## 📊 CASOS DE USO

### **Caso 1: Usuario Deja una Reseña**

1. Usuario completa una reserva
2. Sistema marca la reserva como "COMPLETADA"
3. Usuario accede a la opción "Dejar reseña"
4. Selecciona calificación (1-5 estrellas) y escribe comentario
5. Sistema crea reseña con estado `aprobada=false` y `verificada=true`
6. Admin revisa y aprueba la reseña
7. Reseña se muestra públicamente

### **Caso 2: Aplicar Promoción Automática**

1. Usuario selecciona cancha, fecha y hora
2. Sistema busca promociones aplicables:
   - Verifica fecha de vigencia
   - Verifica día de semana
   - Verifica hora de reserva
   - Verifica monto mínimo
3. Sistema calcula descuento y muestra precio final
4. Usuario confirma reserva
5. Sistema registra uso de la promoción

### **Caso 3: Usar Código Promocional**

1. Usuario tiene código "VERANO2025"
2. Al hacer reserva, ingresa el código
3. Sistema valida:
   - Código existe y está activo
   - Está dentro del periodo de vigencia
   - No ha alcanzado el límite de usos
   - Usuario no ha usado el código antes
4. Sistema aplica descuento
5. Incrementa contador de usos

---

## 🎯 MÉTRICAS Y ESTADÍSTICAS

### **Reseñas**
- Promedio de calificación por cancha
- Distribución de calificaciones (1-5 estrellas)
- Total de reseñas por cancha
- Top canchas mejor calificadas (mínimo 3 reseñas)
- Porcentaje de reseñas verificadas

### **Promociones**
- Total de promociones activas
- Usos totales por promoción
- Ahorro total generado
- Promociones más utilizadas
- Descuentos otorgados en un periodo

---

## 🔐 SEGURIDAD Y VALIDACIONES

### **Reseñas**
- ✅ Solo usuarios con reservas completadas pueden reseñar
- ✅ Una reseña por reserva
- ✅ Sistema de moderación obligatorio
- ✅ Reportar contenido inapropiado
- ✅ Validación de calificación (1-5)
- ✅ Longitud máxima de comentario (1000 caracteres)

### **Promociones**
- ✅ Códigos únicos y no duplicados
- ✅ Validación de fechas (inicio < fin)
- ✅ Límites de uso por usuario y total
- ✅ Validación de tipo de descuento
- ✅ Solo ADMIN puede crear/modificar
- ✅ Cálculo automático del mejor descuento

---

## 🧪 TESTING

### **Probar Reseñas**

```bash
# Crear reseña
curl -X POST http://localhost:8080/api/resenas \
  -H "Content-Type: application/json" \
  -d '{
    "idUsuario": 1,
    "idCancha": 2,
    "calificacion": 5,
    "comentario": "Excelente cancha"
  }'

# Obtener estadísticas
curl http://localhost:8080/api/resenas/estadisticas/cancha/2

# Top canchas
curl http://localhost:8080/api/resenas/top-canchas?limite=5
```

### **Probar Promociones**

```bash
# Validar código
curl http://localhost:8080/api/promociones/validar-codigo/VERANO2025

# Calcular descuento
curl -X POST http://localhost:8080/api/promociones/calcular-descuento \
  -H "Content-Type: application/json" \
  -d '{
    "idCancha": 2,
    "fecha": "2025-01-20",
    "horaReserva": "15:00",
    "monto": 100.00,
    "codigoPromocional": "VERANO2025"
  }'
```

---

## 📱 INTEGRACIÓN CON FRONTEND

### **Mostrar Reseñas en Página de Cancha**

```javascript
// Obtener reseñas y estadísticas
async function cargarResenasCancha(idCancha) {
  const [resenas, stats] = await Promise.all([
    fetch(`/api/resenas/cancha/${idCancha}?page=0&size=5`),
    fetch(`/api/resenas/estadisticas/cancha/${idCancha}`)
  ]);
  
  const resenasData = await resenas.json();
  const statsData = await stats.json();
  
  // Mostrar promedio
  document.getElementById('promedio').textContent = statsData.promedioCalificacion;
  
  // Mostrar distribución de estrellas
  renderStarDistribution(statsData.distribucionCalificaciones);
  
  // Listar reseñas
  renderResenas(resenasData.resenas);
}
```

### **Aplicar Promoción en Formulario de Reserva**

```javascript
// Calcular precio con descuento
async function calcularPrecioFinal() {
  const idCancha = document.getElementById('cancha').value;
  const fecha = document.getElementById('fecha').value;
  const hora = document.getElementById('hora').value;
  const monto = parseFloat(document.getElementById('precio').value);
  const codigo = document.getElementById('codigo-promo').value;
  
  const response = await fetch('/api/promociones/calcular-descuento', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ idCancha, fecha, horaReserva: hora, monto, codigoPromocional: codigo })
  });
  
  const resultado = await response.json();
  
  // Mostrar resultados
  document.getElementById('precio-original').textContent = `S/ ${resultado.montoOriginal}`;
  document.getElementById('descuento').textContent = `- S/ ${resultado.descuento}`;
  document.getElementById('precio-final').textContent = `S/ ${resultado.montoFinal}`;
  
  if (resultado.promocionAplicada) {
    mostrarMensajePromocion(resultado.promocionAplicada.nombre);
  }
}
```

---

## ✅ CHECKLIST DE IMPLEMENTACIÓN FASE 4

- [x] **Modelo `Resena`** - Entidad JPA con validaciones
- [x] **Modelo `Promocion`** - Entidad JPA con lógica de negocio
- [x] **Modelo `PromocionUso`** - Auditoría de usos
- [x] **ResenaRepository** - Consultas JPA personalizadas
- [x] **PromocionRepository** - Consultas de filtrado avanzado
- [x] **ResenaService** - Lógica de negocio de reseñas
- [x] **PromocionService** - Cálculo de descuentos
- [x] **ResenaController** - 10 endpoints REST
- [x] **PromocionController** - 9 endpoints REST
- [x] **DTOs con validaciones** - ResenaDTO, PromocionDTO
- [x] **Scripts SQL** - Creación de tablas y datos de prueba
- [x] **Documentación API** - Esta guía completa

---

## 🚀 PRÓXIMOS PASOS SUGERIDOS

1. **Frontend:**
   - Componente de calificación con estrellas
   - Modal para dejar reseñas
   - Widget de código promocional en checkout
   - Página de promociones activas

2. **Notificaciones:**
   - Email cuando se recibe una reseña nueva
   - Alerta para reseñas reportadas
   - Notificación de promoción aplicada

3. **Analytics:**
   - Dashboard de reseñas (tendencia de calificaciones)
   - Dashboard de promociones (ROI, conversión)
   - Reporte de uso de códigos promocionales

4. **Tests:**
   - Unit tests para ResenaService
   - Unit tests para PromocionService
   - Integration tests de endpoints

---

**Sistema de Reseñas y Promociones implementado exitosamente ✅**

Para probar el sistema, accede a Swagger UI:
👉 http://localhost:8080/swagger-ui.html
