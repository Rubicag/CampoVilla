# BACKEND PARA SPA - AUTENTICACIÓN JWT

## 📋 IMPLEMENTACIÓN COMPLETA

He implementado un sistema de autenticación **stateless con JWT** para soportar aplicaciones **Single Page Application (SPA)** como React, Vue.js o Angular.

---

## 🚀 CARACTERÍSTICAS

### **1. Autenticación JWT Stateless**
- ✅ Access tokens (24 horas de validez)
- ✅ Refresh tokens (7 días de validez)
- ✅ Sin sesiones en servidor
- ✅ Seguridad con firma HMAC SHA-256
- ✅ Tokens en header `Authorization: Bearer {token}`

### **2. Endpoints de Autenticación**
- `POST /api/auth/register` - Registrar nuevo usuario
- `POST /api/auth/login` - Iniciar sesión
- `POST /api/auth/refresh` - Refrescar token
- `POST /api/auth/logout` - Cerrar sesión

### **3. Seguridad**
- Filtro JWT intercepta todas las peticiones
- Validación automática de tokens
- CORS configurado para localhost:3000 (React/Vue)
- Endpoints públicos permitidos (`/api/auth/**`, `/swagger-ui/**`)

---

## 📦 DEPENDENCIAS AGREGADAS

```xml
<!-- JWT para autenticación stateless (SPA) -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
```

---

## 🔧 CONFIGURACIÓN

### **application.properties**
```properties
# JWT Configuration
jwt.secret=${JWT_SECRET:404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970}
jwt.expiration=86400000
jwt.refresh-expiration=604800000
```

### **.env (Producción)**
```bash
JWT_SECRET=TU_SECRETO_SUPER_SEGURO_MINIMO_256_BITS
JWT_EXPIRATION=86400000
JWT_REFRESH_EXPIRATION=604800000
```

⚠️ **IMPORTANTE**: En producción, genera un secreto seguro:
```bash
# Generar secreto aleatorio (Linux/Mac)
openssl rand -base64 64

# O usar una herramienta online: https://www.allkeysgenerator.com
```

---

## 📡 API ENDPOINTS

### **1. Registrar Usuario**
```http
POST /api/auth/register
Content-Type: application/json

{
  "nombre": "Juan Pérez",
  "email": "juan@example.com",
  "password": "password123",
  "telefono": "999888777",
  "rol": "USER"
}
```

**Respuesta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "expiresIn": 86400000,
  "email": "juan@example.com",
  "nombre": "Juan Pérez",
  "rol": "USER"
}
```

### **2. Iniciar Sesión (Login)**
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "juan@example.com",
  "password": "password123"
}
```

**Respuesta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "expiresIn": 86400000,
  "email": "juan@example.com",
  "nombre": "Juan Pérez",
  "rol": "USER"
}
```

### **3. Refrescar Token**
```http
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Respuesta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "expiresIn": 86400000,
  "email": "juan@example.com",
  "nombre": "Juan Pérez",
  "rol": "USER"
}
```

### **4. Logout**
```http
POST /api/auth/logout
Authorization: Bearer {token}
```

**Respuesta:** `200 OK`

---

## 🔐 USAR TOKENS EN PETICIONES

### **Con Fetch API (JavaScript)**
```javascript
// Guardar token después del login
const response = await fetch('http://localhost:8080/api/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ email: 'juan@example.com', password: 'password123' })
});

const data = await response.json();
localStorage.setItem('accessToken', data.token);
localStorage.setItem('refreshToken', data.refreshToken);

// Usar token en peticiones protegidas
const token = localStorage.getItem('accessToken');
const reservas = await fetch('http://localhost:8080/api/reservas', {
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
});
```

### **Con Axios (React/Vue)**
```javascript
import axios from 'axios';

// Configurar interceptor
axios.interceptors.request.use(config => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Usar
const { data } = await axios.get('http://localhost:8080/api/reservas');
```

### **Manejar Token Expirado**
```javascript
axios.interceptors.response.use(
  response => response,
  async error => {
    if (error.response?.status === 401) {
      // Token expirado, refrescar
      try {
        const refreshToken = localStorage.getItem('refreshToken');
        const { data } = await axios.post('/api/auth/refresh', { refreshToken });
        
        localStorage.setItem('accessToken', data.token);
        
        // Reintentar petición original
        error.config.headers.Authorization = `Bearer ${data.token}`;
        return axios(error.config);
      } catch (refreshError) {
        // Refresh token también expiró, redirigir a login
        localStorage.clear();
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);
```

---

## 🧪 PROBAR CON CURL

### **1. Registrar Usuario**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Test User",
    "email": "test@example.com",
    "password": "password123",
    "telefono": "999888777"
  }'
```

### **2. Login**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123"
  }'
```

### **3. Acceder a Endpoint Protegido**
```bash
TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

curl -X GET http://localhost:8080/api/reservas \
  -H "Authorization: Bearer $TOKEN"
```

### **4. Refrescar Token**
```bash
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }'
```

---

## 🌐 CONFIGURACIÓN CORS

El backend está configurado para aceptar peticiones desde:
- `http://localhost:8080` (desarrollo local)
- `http://localhost:3000` (React/Vue)

Para agregar otros orígenes en `SecurityConfig.java`:
```java
configuration.setAllowedOrigins(List.of(
    "http://localhost:8080",
    "http://localhost:3000",
    "https://tudominio.com"
));
```

---

## 📱 EJEMPLO: INTEGRACIÓN CON REACT

### **1. Crear Servicio de Autenticación**
```javascript
// src/services/authService.js
import axios from 'axios';

const API_URL = 'http://localhost:8080/api/auth';

export const authService = {
  async register(userData) {
    const { data } = await axios.post(`${API_URL}/register`, userData);
    localStorage.setItem('accessToken', data.token);
    localStorage.setItem('refreshToken', data.refreshToken);
    localStorage.setItem('user', JSON.stringify({ email: data.email, nombre: data.nombre, rol: data.rol }));
    return data;
  },

  async login(email, password) {
    const { data } = await axios.post(`${API_URL}/login`, { email, password });
    localStorage.setItem('accessToken', data.token);
    localStorage.setItem('refreshToken', data.refreshToken);
    localStorage.setItem('user', JSON.stringify({ email: data.email, nombre: data.nombre, rol: data.rol }));
    return data;
  },

  logout() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('user');
  },

  getCurrentUser() {
    return JSON.parse(localStorage.getItem('user'));
  },

  getToken() {
    return localStorage.getItem('accessToken');
  }
};
```

### **2. Componente de Login**
```jsx
// src/components/Login.jsx
import React, { useState } from 'react';
import { authService } from '../services/authService';

function Login() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await authService.login(email, password);
      window.location.href = '/dashboard';
    } catch (error) {
      alert('Error al iniciar sesión');
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <input type="email" value={email} onChange={e => setEmail(e.target.value)} placeholder="Email" />
      <input type="password" value={password} onChange={e => setPassword(e.target.value)} placeholder="Password" />
      <button type="submit">Login</button>
    </form>
  );
}

export default Login;
```

### **3. Axios Interceptor**
```javascript
// src/config/axiosConfig.js
import axios from 'axios';
import { authService } from '../services/authService';

axios.defaults.baseURL = 'http://localhost:8080';

axios.interceptors.request.use(config => {
  const token = authService.getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

axios.interceptors.response.use(
  response => response,
  async error => {
    if (error.response?.status === 401) {
      try {
        const refreshToken = localStorage.getItem('refreshToken');
        const { data } = await axios.post('/api/auth/refresh', { refreshToken });
        localStorage.setItem('accessToken', data.token);
        error.config.headers.Authorization = `Bearer ${data.token}`;
        return axios(error.config);
      } catch {
        authService.logout();
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);
```

---

## 🔒 SEGURIDAD

### **Buenas Prácticas Implementadas**
✅ Tokens firmados con HMAC SHA-256  
✅ Expiración automática de tokens  
✅ Refresh tokens para renovación  
✅ Contraseñas hasheadas con BCrypt  
✅ CORS configurado explícitamente  
✅ Validación de entrada con Bean Validation  

### **Para Producción**
⚠️ Cambiar `JWT_SECRET` a un valor aleatorio de 256+ bits  
⚠️ Usar HTTPS en producción  
⚠️ Implementar rate limiting  
⚠️ Implementar blacklist de tokens revocados (Redis)  
⚠️ Configurar CORS solo para dominios permitidos  

---

## ✅ ARCHIVOS CREADOS

### **Backend**
- `JwtService.java` - Generación y validación de tokens
- `JwtAuthenticationFilter.java` - Filtro de seguridad
- `AuthService.java` - Lógica de autenticación
- `AuthController.java` - Endpoints REST
- `AuthRequestDTO.java` - DTO de login
- `AuthResponseDTO.java` - DTO de respuesta
- `RefreshTokenRequestDTO.java` - DTO de refresh

### **Configuración**
- `SecurityConfig.java` - Actualizado con JWT
- `application.properties` - Configuración JWT
- `.env.example` - Variables de entorno

---

## 🚀 INICIAR SERVIDOR

```bash
# 1. Instalar dependencias
mvn clean install

# 2. Configurar .env (copiar .env.example)
cp .env.example .env

# 3. Ejecutar aplicación
mvn spring-boot:run
```

---

## 📚 DOCUMENTACIÓN SWAGGER

Accede a la documentación interactiva:
👉 http://localhost:8080/swagger-ui.html

Busca la sección **"Autenticación"** para probar los endpoints desde el navegador.

---

**Backend SPA con JWT implementado exitosamente ✅**
