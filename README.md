# Franchise Product API

API reactiva para gestionar franquicias, sucursales y productos utilizando Spring Boot WebFlux y MongoDB.

## Características

- **Programación Reactiva**: Implementada con Spring WebFlux y Project Reactor
- **Base de Datos**: MongoDB con acceso reactivo
- **Clean Architecture**: Separación clara entre capas de dominio, aplicación e infraestructura
- **Conteneurización**: Docker y Docker Compose
- **Orquestación**: Kubernetes con YAML manifests
- **Testing**: Unit tests con JUnit 5, Mockito y Reactor Test
- **Validación**: Jakarta Validation API

## Estructura del Proyecto

```
product/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/api/product/
│   │   │       ├── ProductApplication.java
│   │   │       ├── domain/
│   │   │       │   ├── model/
│   │   │       │   │   ├── Franchise.java
│   │   │       │   │   ├── Branch.java
│   │   │       │   │   └── Product.java
│   │   │       │   └── repository/
│   │   │       │       ├── FranchiseRepository.java
│   │   │       │       ├── BranchRepository.java
│   │   │       │       └── ProductRepository.java
│   │   │       ├── application/
│   │   │       │   ├── service/
│   │   │       │   │   ├── FranchiseService.java
│   │   │       │   │   ├── BranchService.java
│   │   │       │   │   └── ProductService.java
│   │   │       │   └── dto/
│   │   │       │       ├── CreateFranchiseRequest.java
│   │   │       │       ├── UpdateFranchiseRequest.java
│   │   │       │       ├── CreateBranchRequest.java
│   │   │       │       ├── UpdateBranchRequest.java
│   │   │       │       ├── CreateProductRequest.java
│   │   │       │       ├── UpdateProductRequest.java
│   │   │       │       ├── UpdateProductStockRequest.java
│   │   │       │       └── ProductWithBranchResponse.java
│   │   │       └── infrastructure/
│   │   │           ├── web/
│   │   │           │   ├── FranchiseController.java
│   │   │           │   ├── BranchController.java
│   │   │           │   ├── ProductController.java
│   │   │           │   └── FranchiseProductController.java
│   │   │           └── config/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
│           └── com/api/product/
│               ├── application/
│               │   └── service/
│               │       ├── FranchiseServiceTest.java
│               │       ├── BranchServiceTest.java
│               │       └── ProductServiceTest.java
│               └── infrastructure/
│                   └── web/
│                       ├── FranchiseControllerTest.java
│                       └── ProductControllerTest.java
├── infrastructure/
│   ├── k8s/
│   │   └── deployment.yaml
│   └── scripts/
│       ├── start.sh
│       ├── stop.sh
│       ├── logs.sh
│       └── deploy-k8s.sh
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Requisitos

- Java 17+
- Maven 3.9+
- Docker & Docker Compose
- MongoDB 7.0+ (o usar el servicio en Docker)

## Instalación y Ejecución

### Con Docker Compose

```bash
# Construir e iniciar la aplicación
docker-compose up -d

# Verificar que los servicios están corriendo
docker-compose ps

# Ver logs de la API
docker-compose logs -f api
```

### Con Maven (desarrollo local)

```bash
# Compilar
mvn clean install

# Ejecutar tests
mvn test

# Ejecutar la aplicación (requiere MongoDB corriendo)
mvn spring-boot:run
```

### Con Kubernetes

```bash
# Aplicar configuración
kubectl apply -f infrastructure/k8s/deployment.yaml

# Verificar estado
kubectl get pods -n franchises
kubectl get services -n franchises

# Acceder al API
kubectl port-forward svc/franchises-api-service 8080:8080 -n franchises
```

## Endpoints

### Franquicias

- **POST** `/api/franchises` - Crear franquicia
- **GET** `/api/franchises` - Obtener todas las franquicias
- **GET** `/api/franchises/{id}` - Obtener franquicia por ID
- **PUT** `/api/franchises/{id}` - Actualizar nombre de franquicia
- **DELETE** `/api/franchises/{id}` - Eliminar franquicia

### Sucursales

- **POST** `/api/franchises/{franchiseId}/branches` - Crear sucursal
- **GET** `/api/franchises/{franchiseId}/branches` - Obtener sucursales de franquicia
- **GET** `/api/franchises/{franchiseId}/branches/{branchId}` - Obtener sucursal por ID
- **PUT** `/api/franchises/{franchiseId}/branches/{branchId}` - Actualizar sucursal
- **DELETE** `/api/franchises/{franchiseId}/branches/{branchId}` - Eliminar sucursal

### Productos

- **POST** `/api/franchises/{franchiseId}/branches/{branchId}/products` - Crear producto
- **GET** `/api/franchises/{franchiseId}/branches/{branchId}/products` - Obtener productos de sucursal
- **GET** `/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}` - Obtener producto
- **PATCH** `/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock` - Actualizar stock
- **PUT** `/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}` - Actualizar nombre de producto
- **DELETE** `/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}` - Eliminar producto

### Reportes

- **GET** `/api/franchises/{franchiseId}/top-stock-products` - Obtener producto con mayor stock por sucursal

## Ejemplos de Uso

### Crear una Franquicia

```bash
curl -X POST http://localhost:8080/api/franchises \
  -H "Content-Type: application/json" \
  -d '{"name": "McDonald's"}'
```

### Crear una Sucursal

```bash
curl -X POST http://localhost:8080/api/franchises/{{franchiseId}}/branches \
  -H "Content-Type: application/json" \
  -d '{"name": "Centro Comercial"}'
```

### Crear un Producto

```bash
curl -X POST http://localhost:8080/api/franchises/{{franchiseId}}/branches/{{branchId}}/products \  -H "Content-Type: application/json" \  -d '{"name": "Hamburguesa", "stock": 50}'
```

### Actualizar Stock

```bash
curl -X PATCH http://localhost:8080/api/franchises/{{franchiseId}}/branches/{{branchId}}/products/{{productId}}/stock \
  -H "Content-Type: application/json" \
  -d '{"stock": 100}'
```

### Obtener Producto con Mayor Stock

```bash
curl -X GET http://localhost:8080/api/franchises/{{franchiseId}}/top-stock-products
```

## Testing

```bash
# Ejecutar todos los tests
mvn test

# Ejecutar un test específico
mvn test -Dtest=FranchiseServiceTest

# Con cobertura
mvn test jacoco:report
```

## Programación Reactiva

La aplicación utiliza Project Reactor para implementación reactiva:

- **Mono**: Para resultados únicos
- **Flux**: Para secuencias de múltiples elementos
- **Operadores**: map, flatMap, filter, collect, etc.

Ejemplo:

```java
public Flux<ProductWithBranchResponse> getTopProductsByStockInFranchise(String franchiseId) {
    return branchRepository.findByFranchiseId(franchiseId)
        .flatMap(branch ->
            productRepository.findByBranchId(branch.getId())
                .map(product -> ProductWithBranchResponse.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .stock(product.getStock())
                    .branchId(branch.getId())
                    .branchName(branch.getName())
                    .build())
        )
        // ... más operaciones reactivas
        .collectList()
        .flatMapIterable(products -> {
            // Lógica de negocio
        });
}
```

## Clean Architecture

El proyecto sigue Clean Architecture con capas bien definidas:

1. **Domain Layer** (`domain/`): Entidades y repositorios
2. **Application Layer** (`application/`): Lógica de negocio y DTOs
3. **Infrastructure Layer** (`infrastructure/`): Implementaciones de persistencia y controllers

## Buenas Prácticas

- ✅ Separación de responsabilidades
- ✅ Validación con Jakarta Validation
- ✅ Manejo de errores reactivo
- ✅ DTOs para solicitudes/respuestas
- ✅ Tests unitarios con Mockito
- ✅ Documentación clara
- ✅ Nombres descriptivos
- ✅ Código limpio y legible

## Configuración MongoDB

La configuración por defecto en `application.properties`:

```properties
spring.data.mongodb.uri=mongodb://mongo:27017/franchises-db
```

En Docker Compose, se incluye autenticación:

```
mongodb://root:password@mongo:27017/franchises-db
```

## Troubleshooting

### MongoDB no conecta

```bash
# Verificar que MongoDB está corriendo
docker-compose ps

# Reiniciar servicios
docker-compose restart
```

### Tests fallan

```bash
# Limpiar cache de Maven
mvn clean

# Ejecutar tests nuevamente
mvn test
```

### Puerto 8080 en uso

```bash
# Cambiar puerto en docker-compose.yml o application.properties
```

## Próximas Mejoras

- [ ] Autenticación y autorización (JWT)
- [ ] Rate limiting
- [ ] Caché distribuida (Redis)
- [ ] GraphQL endpoint
- [ ] Métricas y monitoreo (Prometheus/Grafana)
- [ ] Documentación OpenAPI/Swagger
- [ ] Transacciones distribuidas
- [ ] Event sourcing

## Licencia

MIT

## Contacto

Para más información, contactar al ingeniero Stiven Torres - stivenpow@gmail.com - 3148954925.
