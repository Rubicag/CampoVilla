# 🎯 Endpoints API - Campo Villa v2.0

## 🔐 Autenticación

### Login
```http
POST /login
Content-Type: application/x-www-form-urlencoded

username=usuario@example.com&password=contraseña
```

### Logout
```http
POST /logout
```

---

## 📅 Reservas

### Listar reservas (con paginación)
```http
GET /reserva/api?page=0&size=10&sortBy=id&sortDir=DESC
```

### Obtener reserva por ID
```http
GET /reserva/api/{id}
```

### Crear reserva
```http
POST /reserva/api
Content-Type: application/json

{
  "idUsuario": 1,
  "idCancha": 1,
  "fechaReserva": "2025-12-01T10:00:00",
  "horaInicio": "10:00:00",
  "horaFin": "11:00:00",
  "estado": "Pendiente",
  "montoTotal": 50.0
}
```

### Actualizar reserva
```http
PUT /reserva/api/{id}
Content-Type: application/json

{
  "estado": "Confirmada"
}
```

### Cancelar reserva
```http
POST /reserva/api/{id}/cancelar?motivo=Cliente%20canceló
```

### Eliminar reserva
```http
DELETE /reserva/api/{id}
```

### Reservas por usuario
```http
GET /reserva/api/usuario/{idUsuario}?page=0&size=10
```

### Reservas por cancha
```http
GET /reserva/api/cancha/{idCancha}?page=0&size=10
```

---

## 💰 Pagos Online

### Procesar pago con MercadoPago
```http
POST /api/pagos-online/mercadopago
Content-Type: application/json

{
  "idReserva": 1,
  "monto": 50.0,
  "metodoPago": "MercadoPago",
  "email": "cliente@example.com",
  "descripcion": "Reserva Cancha 1",
  "nombrePagador": "Juan",
  "apellidoPagador": "Pérez",
  "documentoPagador": "12345678",
  "tipoDocumento": "DNI"
}
```

### Registrar pago en efectivo
```http
POST /api/pagos-online/efectivo
Content-Type: application/json

{
  "idReserva": 1,
  "monto": 50.0,
  "metodoPago": "Efectivo",
  "email": "cliente@example.com",
  "descripcion": "Reserva Cancha 1"
}
```

### Confirmar pago en efectivo
```http
POST /api/pagos-online/efectivo/{idPago}/confirmar
```

### Obtener clave pública de MercadoPago
```http
GET /api/pagos-online/mercadopago/public-key
```

---

## 📊 Dashboard y Métricas

### Obtener todas las métricas
```http
GET /dashboard/api/metrics
```

**Respuesta:**
```json
{
  "totalReservas": 150,
  "reservasActivas": 45,
  "reservasPendientes": 30,
  "reservasCanceladas": 10,
  "totalUsuarios": 200,
  "usuariosActivos": 180,
  "totalCanchas": 10,
  "canchasDisponibles": 8,
  "ingresosTotales": 75000.0,
  "ingresosMesActual": 15000.0,
  "ingresosDiaActual": 500.0,
  "tasaOcupacion": 75.5,
  "promedioReservasPorDia": 5.2,
  "canchasMasReservadas": {
    "Cancha 1": 50,
    "Cancha 2": 45,
    "Cancha 3": 30
  },
  "horariosPico": {
    "18:00": 30,
    "19:00": 25,
    "20:00": 20
  }
}
```

### Métricas por rango de fechas
```http
GET /dashboard/api/metrics/rango?inicio=2025-01-01&fin=2025-01-31
```

---

## 🔔 WebSocket - Notificaciones

### Conectar a WebSocket
```javascript
const socket = new SockJS('/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    // Suscribirse a notificaciones globales
    stompClient.subscribe('/topic/notificaciones', function(message) {
        const notificacion = JSON.parse(message.body);
        console.log(notificacion);
    });
    
    // Suscribirse a notificaciones privadas
    stompClient.subscribe('/user/queue/notificaciones', function(message) {
        const notificacion = JSON.parse(message.body);
        console.log(notificacion);
    });
});
```

### Enviar notificación
```javascript
stompClient.send("/app/notificacion", {}, JSON.stringify({
    tipo: 'NUEVA_RESERVA',
    titulo: 'Nueva Reserva',
    mensaje: 'Se ha creado una nueva reserva',
    prioridad: 'ALTA'
}));
```

### Enviar notificación vía REST
```http
POST /websocket/api/enviar-notificacion
Content-Type: application/json

{
  "tipo": "NUEVA_RESERVA",
  "titulo": "Nueva Reserva",
  "mensaje": "Se ha creado una reserva para la Cancha 1",
  "idReserva": 1,
  "idUsuario": 5,
  "prioridad": "ALTA"
}
```

---

## 👤 Usuarios

### Crear usuario
```http
POST /usuario/api
Content-Type: application/json

{
  "nombre": "Juan Pérez",
  "email": "juan@example.com",
  "telefono": "987654321",
  "password": "password123",
  "rol": "USUARIO"
}
```

### Actualizar usuario
```http
PUT /usuario/api/{id}
Content-Type: application/json

{
  "nombre": "Juan Pérez Actualizado",
  "activo": true
}
```

---

## 🏟️ Canchas

### Listar canchas
```http
GET /cancha/api
```

### Crear cancha
```http
POST /cancha/api
Content-Type: application/json

{
  "nombre": "Cancha de Fútbol 1",
  "tipo": "Fútbol",
  "tamano": "11 vs 11",
  "precioPorHora": 80.0,
  "estado": "Disponible",
  "descripcion": "Cancha de césped sintético",
  "iluminacion": true,
  "techada": false
}
```

### Actualizar cancha
```http
PUT /cancha/api/{id}
Content-Type: application/json

{
  "estado": "Mantenimiento"
}
```

---

## 📈 Actuator (Monitoreo)

### Health Check
```http
GET /actuator/health
```

### Información del sistema
```http
GET /actuator/info
```

### Métricas del sistema
```http
GET /actuator/metrics
```

---

## 📖 Documentación

### Swagger UI (Interfaz interactiva)
```
http://localhost:8080/swagger-ui.html
```

### OpenAPI Spec (JSON)
```
http://localhost:8080/api-docs
```

---

## 🧪 Página de Pruebas

### WebSocket Test
```
http://localhost:8080/websocket-test.html
```

---

## 🔒 Endpoints Protegidos por Rol

### Solo Admin
- `POST /usuario/api/{id}/cambiar-rol`
- `DELETE /cancha/api/{id}`
- `GET /actuator/**`
- `POST /api/pagos-online/efectivo/{id}/confirmar`

### Usuario Autenticado
- Todos los endpoints de reservas
- Todos los endpoints de perfil de usuario
- Dashboard de usuario

### Público
- `POST /login`
- `POST /registro`
- `GET /cancha/api` (listar canchas)

---

## 📝 Códigos de Estado HTTP

| Código | Significado |
|--------|-------------|
| 200 | OK - Solicitud exitosa |
| 201 | Created - Recurso creado |
| 204 | No Content - Eliminación exitosa |
| 400 | Bad Request - Datos inválidos |
| 401 | Unauthorized - No autenticado |
| 403 | Forbidden - Sin permisos |
| 404 | Not Found - Recurso no encontrado |
| 409 | Conflict - Conflicto de datos |
| 500 | Internal Server Error - Error del servidor |

---

## 🛠️ Ejemplos de Uso con cURL

### Crear reserva
```bash
curl -X POST http://localhost:8080/reserva/api \
  -H "Content-Type: application/json" \
  -H "Cookie: JSESSIONID=..." \
  -d '{
    "idUsuario": 1,
    "idCancha": 1,
    "fechaReserva": "2025-12-01T10:00:00",
    "horaInicio": "10:00:00",
    "horaFin": "11:00:00",
    "montoTotal": 50.0
  }'
```

### Obtener métricas
```bash
curl -X GET http://localhost:8080/dashboard/api/metrics \
  -H "Cookie: JSESSIONID=..."
```

### Procesar pago
```bash
curl -X POST http://localhost:8080/api/pagos-online/mercadopago \
  -H "Content-Type: application/json" \
  -H "Cookie: JSESSIONID=..." \
  -d '{
    "idReserva": 1,
    "monto": 50.0,
    "metodoPago": "MercadoPago",
    "email": "cliente@example.com"
  }'
```

---

## 🌐 CORS y Seguridad

Los siguientes orígenes están permitidos:
- `http://localhost:8080`
- `http://localhost:3000`

Para producción, actualizar en `SecurityConfig.java`:
```java
configuration.setAllowedOrigins(List.of(
    "https://campovilla.com",
    "https://www.campovilla.com"
));
```

---

**Última actualización:** Noviembre 2025  
**Versión API:** 2.0.0
