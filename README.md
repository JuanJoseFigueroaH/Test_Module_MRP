# QUANTA MRP - Bill of Materials (BOM) Module

Sistema de planificación de recursos de manufactura (MRP) que gestiona la lista de materiales (BOM), cálculos de producción y administración de operadores. Desarrollado con arquitectura reactiva full-stack.

---

## 🚀 Inicio Rápido con Docker

```bash
# Clonar y ejecutar
git clone <repository-url>
cd Test_Module_MRP
docker-compose up --build
```

**Servicios disponibles:**
| Servicio | URL |
|----------|-----|
| Frontend | http://localhost:4200 |
| Backend API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| PostgreSQL | localhost:5432 |

---

## 📡 API Endpoints - cURL Examples

### Autenticación

**Requisitos de contraseña:**
- Mínimo 8 caracteres
- Al menos una letra mayúscula (A-Z)
- Al menos una letra minúscula (a-z)
- Al menos un número (0-9)

Ejemplo válido: `Password1`, `Admin123`, `Test1234`

```bash
# Registrar usuario
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name": "Admin", "email": "admin@test.com", "password": "Admin123"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@test.com", "password": "Admin123"}'
```

### Productos

```bash
# Crear producto
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{"name": "Zapato"}'

# Listar productos
curl -X GET http://localhost:8080/api/products \
  -H "Authorization: Bearer <TOKEN>"

# Obtener producto por ID
curl -X GET http://localhost:8080/api/products/1 \
  -H "Authorization: Bearer <TOKEN>"

# Eliminar producto
curl -X DELETE http://localhost:8080/api/products/1 \
  -H "Authorization: Bearer <TOKEN>"
```

### Bill of Materials (BOM)

```bash
# Agregar material a producto
curl -X POST http://localhost:8080/api/products/1/materials \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{"material": "Cuero", "quantity": 2}'

# Listar materiales de un producto
curl -X GET http://localhost:8080/api/products/1/materials \
  -H "Authorization: Bearer <TOKEN>"

# Eliminar material del BOM
curl -X DELETE http://localhost:8080/api/products/1/materials/1 \
  -H "Authorization: Bearer <TOKEN>"
```

### Cálculo de Producción

```bash
# Calcular materiales necesarios para producir 100 unidades
curl -X GET "http://localhost:8080/api/production/calculate?productId=1&quantity=100" \
  -H "Authorization: Bearer <TOKEN>"
```

### Operadores (API Externa)

```bash
# Listar operadores (desde JSONPlaceholder)
curl -X GET http://localhost:8080/api/operators \
  -H "Authorization: Bearer <TOKEN>"
```

---

## 🏗️ Decisiones Técnicas

### Backend (Java 21 + Spring Boot 3)

| Decisión | Justificación |
|----------|---------------|
| **Arquitectura Hexagonal** | Desacopla el dominio de la infraestructura, facilitando testing y mantenibilidad |
| **Spring WebFlux + R2DBC** | Stack completamente reactivo y non-blocking para alta concurrencia |
| **Records para DTOs** | Inmutabilidad garantizada, código más limpio y menos boilerplate |
| **Sealed Classes para excepciones** | Control exhaustivo de tipos de error en tiempo de compilación |
| **JWT con Spring Security** | Autenticación stateless escalable para microservicios |

### Frontend (Angular 18)

| Decisión | Justificación |
|----------|---------------|
| **Standalone Components** | Elimina NgModules, simplifica imports y mejora tree-shaking |
| **Signals** | Reactividad granular más eficiente que Zone.js para detección de cambios |
| **Reactive Forms** | Validación programática, mejor control y testing más sencillo |
| **Atomic Design** | Componentes reutilizables organizados por complejidad (atoms → pages) |
| **Ports & Adapters** | Misma arquitectura hexagonal del backend para consistencia |

### Infraestructura

| Decisión | Justificación |
|----------|---------------|
| **Docker Compose** | Orquestación simple de PostgreSQL + Backend + Frontend |
| **PostgreSQL** | Base de datos robusta con soporte R2DBC nativo |
| **Multi-stage Dockerfile** | Imágenes optimizadas y builds reproducibles |

---

## 🧪 Testing

```bash
# Backend (95%+ cobertura)
cd TestModuleMRPBackend
mvn test

# Frontend (97%+ cobertura)
cd TestModuleMRPFrontend
npm test -- --code-coverage
```

---

## 📖 Ejemplo de Negocio

**Producto:** Zapato

| Material | Cantidad/Unidad |
|----------|-----------------|
| Cuero | 2 |
| Suela | 1 |
| Cordones | 1 |

**Cálculo para 100 unidades:**
```json
{
  "product": "Zapato",
  "quantity": 100,
  "materials": [
    { "material": "Cuero", "required": 200 },
    { "material": "Suela", "required": 100 },
    { "material": "Cordones", "required": 100 }
  ]
}
```

---

## 📝 Licencia

MIT License - QUANTA Systems
