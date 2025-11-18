# 🔧 Corrección del Calendario - Campo Villa

## ❌ Problema Identificado

El calendario mostraba "Cargando calendario..." pero no mostraba datos porque:

1. **Spring Security bloqueaba las peticiones AJAX** a `/cancha/api`, `/reserva/api` y `/usuario/api`
2. **No había manejo de errores** en la carga de datos
3. **Serialización de fechas incorrecta** (Java SQL types vs JSON)

## ✅ Soluciones Implementadas

### 1. SecurityConfig.java
**Permitir acceso sin autenticación a las APIs del calendario:**

```java
.requestMatchers("/cancha/api/**", "/reserva/api/**", "/usuario/api/**").permitAll()
```

Ahora las peticiones AJAX funcionan sin necesidad de autenticación JWT.

### 2. ReservaController.java
**Soporte para obtener todas las reservas:**

```java
// Si size >= 1000, devolver todas las reservas sin paginación
if (size >= 1000 || size == -1) {
    return ResponseEntity.ok(reservaService.findAll());
}
```

El calendario ahora puede pedir todas las reservas con `?size=1000`.

### 3. calendario.html - JavaScript Mejorado

#### a) Carga de datos con manejo de errores:
```javascript
async function cargarDatos() {
    try {
        // Verificar respuestas OK
        if (!canchasRes.ok || !reservasRes.ok || !usuariosRes.ok) {
            throw new Error('Error al cargar datos del servidor');
        }
        
        // Manejar respuesta paginada o lista directa
        const reservasData = await reservasRes.json();
        reservas = Array.isArray(reservasData) ? reservasData : reservasData.reservas;
        
        console.log('Datos cargados:', {
            canchas: canchas.length,
            reservas: reservas.length,
            usuarios: usuarios.length
        });
    } catch (error) {
        alert('⚠️ Error al cargar datos del servidor');
    }
}
```

#### b) Manejo robusto de formatos de fecha/hora:
```javascript
function obtenerReserva(canchaId, fecha, horaInicio) {
    // Soporta múltiples formatos:
    // - String: "2025-11-18"
    // - Array: [2025, 11, 18]
    // - Object: {year: 2025, month: 11, day: 18}
}
```

## 🚀 Cómo Probar

### Paso 1: Reiniciar la aplicación
```bash
# Detener la aplicación actual
# Ejecutar nuevamente
mvn spring-boot:run
```

### Paso 2: Verificar endpoints en consola del navegador
Abre http://localhost:8080/calendario y presiona F12:

```javascript
// Debe mostrar arrays con datos
fetch('/cancha/api').then(r => r.json()).then(console.log)
fetch('/reserva/api?size=1000').then(r => r.json()).then(console.log)
fetch('/usuario/api').then(r => r.json()).then(console.log)
```

### Paso 3: Verificar en Network Tab
- Abrir DevTools (F12)
- Ir a Network → XHR
- Recargar página
- Ver 3 peticiones exitosas (Status 200):
  - `/cancha/api`
  - `/reserva/api?size=1000`
  - `/usuario/api`

## 📊 Datos de Prueba Necesarios

Para que el calendario muestre información, necesitas tener datos en la BD:

### Verificar canchas:
```sql
SELECT * FROM cancha WHERE estado = 'Disponible';
```

### Verificar usuarios:
```sql
SELECT id_usuario, nombre, apellido, correo FROM usuario;
```

### Verificar reservas:
```sql
SELECT r.*, c.nombre AS cancha, u.nombre AS usuario 
FROM reserva r 
JOIN cancha c ON r.id_cancha = c.id_cancha
JOIN usuario u ON r.id_usuario = u.id_usuario;
```

## 🎯 Resultado Esperado

✅ El calendario debe:
1. Cargar sin mostrar "Cargando..." indefinidamente
2. Mostrar la tabla con columnas de tiempo y canchas
3. Mostrar slots "Disponible" en verde
4. Mostrar reservas existentes en rojo/amarillo
5. Permitir hacer clic en slots disponibles
6. Abrir modal de reserva rápida

## 🐛 Troubleshooting

### Si sigue sin cargar:

1. **Verificar consola del navegador (F12):**
   - ¿Hay errores 401 (No autorizado)?
   - ¿Hay errores 500 (Error del servidor)?
   - ¿Las respuestas contienen datos?

2. **Verificar logs del servidor:**
   - ¿Hay errores de serialización JSON?
   - ¿Hay errores de base de datos?

3. **Verificar que tienes datos:**
   ```sql
   SELECT COUNT(*) FROM cancha;
   SELECT COUNT(*) FROM usuario;
   SELECT COUNT(*) FROM reserva;
   ```

### Si hay errores de CORS:

El calendario está en el mismo dominio (localhost:8080), no debería haber problemas de CORS.

### Si las fechas no coinciden:

Verifica el formato en la consola:
```javascript
console.log('Reservas:', reservas);
console.log('Primera reserva:', reservas[0]);
```

## 📝 Notas Importantes

- **CSRF está deshabilitado para `/api/**`**: Solo para APIs REST públicas
- **Lazy loading funciona**: `@JsonIgnoreProperties` evita ciclos infinitos
- **Paginación opcional**: El calendario pide todas con `?size=1000`
- **Formato de hora**: Soporta `"HH:mm:ss"`, `[H,m,s]` y `{hour,minute,second}`

## ✨ Próximos Pasos

Una vez que el calendario funcione:

1. ✅ Probar crear reservas desde el modal
2. ✅ Verificar que se actualice automáticamente
3. ✅ Probar vista semanal
4. ✅ Validar horarios disponibles
5. 🔜 Implementar Fase 4 - Tareas 5 y 6
