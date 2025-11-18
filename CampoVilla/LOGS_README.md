# 📋 Sistema de Logs - CampoVilla

## Archivos de Log Generados

La aplicación genera automáticamente varios archivos de log en el directorio `logs/`:

### 1. **campovilla.log**

- **Contenido:** Todos los logs de la aplicación (INFO, DEBUG, ERROR)
- **Rotación:** Diaria, mantiene 30 días de historial
- **Tamaño máximo:** 10MB por archivo
- **Uso:** Logs generales de la aplicación

### 2. **campovilla-error.log**

- **Contenido:** Solo errores (ERROR level)
- **Rotación:** Diaria, mantiene 30 días
- **Uso:** Revisar problemas y excepciones

### 3. **campovilla-security.log**

- **Contenido:** Logs de autenticación y seguridad
- **Rotación:** Diaria, mantiene 90 días (por seguridad)
- **Uso:** Auditoría de intentos de login, autenticaciones exitosas/fallidas

## Logs de Autenticación

Cuando un usuario intenta hacer login, verás logs como:

```

18:05:32.145 INFO  c.c.service.CustomUserDetailsService - 🔍 Intento de autenticación para usuario: juan@example.com
18:05:32.156 INFO  c.c.service.CustomUserDetailsService - ✅ Usuario encontrado - ID: 1, Nombre: Juan, Rol: Admin
18:05:32.157 DEBUG c.c.service.CustomUserDetailsService - 🔐 Hash BCrypt en BD: $2a$10$N9qo8uLOickgx2ZMRZoMye
18:05:32.158 DEBUG c.c.service.CustomUserDetailsService - 👤 Roles asignados: ADMIN, USER
```

## Niveles de Logging Configurados

| Componente | Nivel | Descripción |
|------------|-------|-------------|
| `com.campovilla` | DEBUG | Toda nuestra aplicación |
| `org.springframework.security` | DEBUG | Sistema de seguridad |
| `org.hibernate.SQL` | DEBUG | Queries SQL ejecutadas |
| `root` | INFO | Resto de componentes |

## Ver Logs en Tiempo Real

### En Windows PowerShell

```powershell
# Ver logs generales
Get-Content logs\campovilla.log -Wait -Tail 50

# Ver solo errores
Get-Content logs\campovilla-error.log -Wait -Tail 50

# Ver logs de seguridad
Get-Content logs\campovilla-security.log -Wait -Tail 50
```

### En CMD
```cmd
type logs\campovilla.log
```

## Buscar en Logs

### Buscar intentos de login:
```powershell
Select-String -Path logs\campovilla-security.log -Pattern "Intento de autenticación"
```

### Buscar errores específicos:
```powershell
Select-String -Path logs\campovilla-error.log -Pattern "juan@example.com"
```

### Ver últimos errores:
```powershell
Get-Content logs\campovilla-error.log | Select-Object -Last 20
```

## Troubleshooting Login

Si el login falla, revisa estos archivos en orden:

1. **campovilla-security.log** - ¿Se encontró el usuario?
2. **campovilla.log** - ¿Hay algún error en la consulta?
3. **campovilla-error.log** - ¿Se lanzó alguna excepción?

### Ejemplo de login exitoso:
```
🔍 Intento de autenticación para usuario: juan@example.com
✅ Usuario encontrado - ID: 1, Nombre: Juan, Rol: Admin
👤 Roles asignados: ADMIN, USER
```

### Ejemplo de login fallido:
```
🔍 Intento de autenticación para usuario: juan@example.com
❌ Usuario no encontrado en base de datos: juan@example.com
```

## Configuración

Los logs están configurados en:
- `src/main/resources/logback-spring.xml` - Configuración de Logback
- `src/main/resources/application.properties` - Niveles de logging

## Limpieza de Logs

Los logs antiguos se eliminan automáticamente:
- **Logs generales:** después de 30 días
- **Logs de seguridad:** después de 90 días

Para limpiar manualmente:
```powershell
Remove-Item logs\*.log -Force
```

## Notas Importantes

⚠️ Los logs pueden contener información sensible (correos, IPs, etc.)  
⚠️ NO subir archivos de log al repositorio Git (.gitignore ya configurado)  
⚠️ Revisar logs regularmente para detectar problemas
