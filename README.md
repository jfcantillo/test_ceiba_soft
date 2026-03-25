# Franchise Backend - Prueba técnica

Solución de la prueba técnica de Backend Developer construida con **Spring Boot + WebFlux + MongoDB** siguiendo una estructura inspirada en **Clean Architecture**, con **programación reactiva**, **pruebas unitarias**, **Docker** e **Infrastructure as Code** usando **Terraform**.

## 1. Alcance cubierto

### Criterios obligatorios
- Crear una franquicia
- Agregar una sucursal a una franquicia
- Agregar un producto a una sucursal
- Eliminar un producto de una sucursal
- Actualizar stock de un producto
- Consultar el producto con mayor stock por sucursal para una franquicia
- Persistencia con MongoDB

### Puntos extra cubiertos
- Programación reactiva con Spring WebFlux
- Dockerfile y docker-compose
- Endpoint para actualizar nombre de franquicia
- Endpoint para actualizar nombre de sucursal
- Endpoint para actualizar nombre de producto
- Terraform para aprovisionar la persistencia local con Docker Provider

---

## 2. Stack tecnológico
- Java 17
- Spring Boot 3
- Spring WebFlux
- Spring Data MongoDB Reactive
- MongoDB
- JUnit 5
- Mockito
- Reactor Test
- Docker / Docker Compose
- Terraform

---

## 3. Arquitectura

El proyecto está organizado por capas:

```text
src/main/java/com/accenture/franchise
├── domain
│   ├── model
│   ├── exception
│   └── repository
├── application
│   ├── dto
│   ├── mapper
│   └── usecase
└── infrastructure
    ├── controller
    ├── exception
    └── persistence
```

### Principios aplicados
- **Domain**: contiene las entidades del negocio y contratos.
- **Application**: contiene los casos de uso.
- **Infrastructure**: expone la API REST, persistencia y manejo de errores.
- **Reactive programming**: los endpoints retornan `Mono` y `Flux`.
- **Código mantenible**: separación de responsabilidades y nombres explícitos.

---

## 4. Modelo de dominio

### Franchise
- `id`
- `name`
- `branches`

### Branch
- `id`
- `name`
- `products`

### Product
- `id`
- `name`
- `stock`

Para esta prueba se modeló la franquicia como agregado principal, con sucursales y productos embebidos en MongoDB. Esto reduce complejidad y hace más simple la operación de consulta pedida.

---

## 5. Endpoints

## Crear franquicia
```http
POST /api/franchises
```

Body:
```json
{
  "name": "Franquicia Centro"
}
```

## Agregar sucursal
```http
POST /api/franchises/{franchiseId}/branches
```

Body:
```json
{
  "name": "Sucursal Bogotá"
}
```

## Agregar producto
```http
POST /api/franchises/{franchiseId}/branches/{branchId}/products
```

Body:
```json
{
  "name": "Laptop Lenovo",
  "stock": 15
}
```

## Eliminar producto
```http
DELETE /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}
```

## Actualizar stock
```http
PATCH /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock
```

Body:
```json
{
  "stock": 25
}
```

## Consultar producto con mayor stock por sucursal
```http
GET /api/franchises/{franchiseId}/top-stock-products-by-branch
```

Ejemplo de respuesta:
```json
[
  {
    "branchId": "b1",
    "branchName": "Sucursal Bogotá",
    "productId": "p1",
    "productName": "Laptop Lenovo",
    "stock": 25
  }
]
```

## Extras: actualizar nombres
```http
PATCH /api/franchises/{franchiseId}/name
PATCH /api/franchises/{franchiseId}/branches/{branchId}/name
PATCH /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name
```

Body:
```json
{
  "name": "Nuevo nombre"
}
```

---

## 6. Ejecutar localmente

### Opción A - usando Maven

#### Requisitos
- Java 17
- Maven 3.9+
- MongoDB en local o Docker

#### Levantar MongoDB con Docker
```bash
docker run -d \
  --name franchise-mongodb \
  -p 27017:27017 \
  -e MONGO_INITDB_ROOT_USERNAME=root \
  -e MONGO_INITDB_ROOT_PASSWORD=root \
  -e MONGO_INITDB_DATABASE=franchise_db \
  mongo:7.0
```

#### Ejecutar aplicación
```bash
mvn spring-boot:run
```

La API quedará disponible en:
- `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

---

## 7. Ejecutar con Docker Compose

```bash
docker compose up --build
```

Servicios:
- API: `http://localhost:8080`
- MongoDB: `mongodb://localhost:27017`

---

## 8. Ejecutar pruebas

```bash
mvn test
```

Se incluyen ejemplos de:
- unit tests de casos de uso
- pruebas reactivas con `StepVerifier`
- pruebas del controlador con `WebTestClient`

---

## 9. Infrastructure as Code

Se incluye una carpeta `iac/terraform` que aprovisiona MongoDB localmente mediante **Terraform + Docker Provider**.

```bash
cd iac/terraform
terraform init
terraform apply -auto-approve
```

Esto crea:
- un volumen persistente
- un contenedor MongoDB

Destruir recursos:
```bash
terraform destroy -auto-approve
```

---

## 10. Decisiones técnicas

### ¿Por qué WebFlux?
La prueba valora programación reactiva. WebFlux permite una solución no bloqueante y consistente con repositorios reactivos.

### ¿Por qué MongoDB?
El modelo franquicia → sucursal → productos encaja muy bien con documentos embebidos para esta prueba. Reduce joins y simplifica la consulta pedida.

### ¿Por qué Clean Architecture?
Separa la lógica del negocio de la infraestructura y facilita mantenimiento, pruebas y evolución del sistema.

---

## 11. Mejoras futuras
- Agregar integración continua con GitHub Actions
- Agregar pruebas de integración con Testcontainers
- Despliegue cloud real de API + MongoDB
- Observabilidad con Actuator y métricas
- Manejo más robusto de concurrencia y versionado del agregado

---

## 12. Supuestos
- Los identificadores se generan con UUID.
- Una franquicia puede tener múltiples sucursales.
- Una sucursal puede tener múltiples productos.
- El stock no puede ser negativo.
- Si una sucursal no tiene productos, no aparece en la consulta de top stock.

---

## 13. Entrega sugerida
Para entregar la prueba se recomienda subir este proyecto a un repositorio público y mantener commits claros, por ejemplo:
- `feat: create franchise endpoint`
- `feat: add top stock query by branch`
- `test: add use case tests`
- `chore: add docker and terraform`
