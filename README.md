# Clientes Microservice — Audifarma

Microservicio para la **gestión de clientes y sus direcciones**, desarrollado con Spring Boot 3 y Java 21 siguiendo **Arquitectura Hexagonal (Ports & Adapters)**.

---

## Descripción General

El microservicio expone una API REST que permite:

- **Crear** un cliente con sus datos básicos.
- **Modificar** los datos de un cliente existente.
- **Consultar** un cliente por ID o número de documento.
- **Listar** todos los clientes.
- **Agregar** o **eliminar** direcciones de un cliente.

Un cliente puede tener múltiples direcciones de distintos tipos (`CASA`, `TRABAJO`, `OTRO`).

---

## Arquitectura

El proyecto implementa **Arquitectura Hexagonal** dividida en tres capas:

```
com.audifarma.clientes
├── domain/                      # Lógica de negocio pura (sin dependencias de frameworks)
│   ├── model/                   # Entidades y enumeraciones del dominio
│   │   ├── Cliente.java
│   │   ├── Direccion.java
│   │   ├── TipoDocumento.java
│   │   └── TipoDireccion.java
│   ├── port/
│   │   ├── in/                  # Puertos de entrada (casos de uso)
│   │   │   └── ClienteUseCase.java
│   │   └── out/                 # Puertos de salida (repositorios)
│   │       └── ClienteRepositoryPort.java
│   └── exception/               # Excepciones de dominio
│       ├── ClienteNotFoundException.java
│       └── ClienteDuplicadoException.java
│
├── application/                 # Casos de uso / servicios de aplicación
│   └── service/
│       └── ClienteService.java
│
└── infrastructure/              # Adaptadores de entrada y salida
    ├── adapter/
    │   ├── in/rest/             # Adaptador REST (driving)
    │   │   ├── ClienteController.java
    │   │   ├── GlobalExceptionHandler.java
    │   │   └── dto/             # Records Java 21 para DTOs
    │   └── out/persistence/     # Adaptador JPA/H2 (driven)
    │       ├── entity/
    │       ├── repository/
    │       └── ClientePersistenceAdapter.java
    └── config/                  # Wiring de dependencias y OpenAPI
        ├── BeanConfig.java
        └── OpenApiConfig.java
```

### Modelo de Datos

**Cliente**

| Campo           | Tipo          | Descripción                          |
|-----------------|---------------|--------------------------------------|
| id              | Long          | Identificador único (auto-generado)  |
| tipoDocumento   | TipoDocumento | CC, CE, NIT, PASAPORTE, TI           |
| numeroDocumento | String        | Número único de documento            |
| nombres         | String        | Nombres del cliente                  |
| apellidos       | String        | Apellidos del cliente                |
| email           | String        | Correo electrónico (único)           |
| telefono        | String        | Teléfono de contacto                 |
| fechaNacimiento | LocalDate     | Fecha de nacimiento                  |
| direcciones     | List          | Lista de direcciones asociadas       |

**Dirección**

| Campo       | Tipo          | Descripción                       |
|-------------|---------------|-----------------------------------|
| id          | Long          | Identificador único               |
| tipo        | TipoDireccion | CASA, TRABAJO, OTRO               |
| direccion   | String        | Dirección completa                |
| ciudad      | String        | Ciudad                            |
| departamento| String        | Departamento/Estado               |
| codigoPostal| String        | Código postal (opcional)          |

---

## Requisitos Previos

| Herramienta | Versión mínima |
|-------------|----------------|
| JDK         | 21             |
| Maven       | 3.9+           |
| Docker      | 24+            |
| Docker Compose | 2.x         |
| kubectl     | 1.28+          |

---

## Ejecución Local con Maven

```bash
# Clonar/descomprimir el proyecto
cd clientes-microservice

# Compilar y ejecutar tests
./mvnw verify

# Ejecutar la aplicación
./mvnw spring-boot:run
```

La aplicación estará disponible en: **http://localhost:8080**

**Swagger UI:** http://localhost:8080/swagger-ui.html  
**H2 Console:** http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:clientesdb`)  
**Health Check:** http://localhost:8080/actuator/health

### Generar Reporte de Cobertura JaCoCo

```bash
./mvnw verify
# El reporte se genera en: target/site/jacoco/index.html
```

---

## Construcción y Ejecución con Docker

```bash
# Construir la imagen
docker build -t audifarma/clientes-microservice:1.0.0 .

# Ejecutar el contenedor
docker run -d \
  --name clientes-microservice \
  -p 8080:8080 \
  audifarma/clientes-microservice:1.0.0

# Ver logs
docker logs -f clientes-microservice
```

### Con Docker Compose

```bash
# Levantar el entorno de desarrollo
docker-compose up -d

# Ver estado
docker-compose ps

# Ver logs
docker-compose logs -f

# Detener
docker-compose down
```

---

## Despliegue en Kubernetes

```bash
# 1. Crear el namespace
kubectl apply -f k8s/namespace.yml

# 2. Aplicar ConfigMap
kubectl apply -f k8s/configmap.yml

# 3. Desplegar la aplicación
kubectl apply -f k8s/deployment.yml

# 4. Exponer el servicio
kubectl apply -f k8s/service.yml

# 5. Configurar auto-escalado (opcional)
kubectl apply -f k8s/hpa.yml

# Verificar el despliegue
kubectl get pods -n audifarma
kubectl get services -n audifarma

# Port-forward para pruebas locales
kubectl port-forward svc/clientes-microservice 8080:80 -n audifarma
```

### Probes de Kubernetes

El despliegue está configurado con:

- **Liveness Probe:** `GET /actuator/health/liveness` — reinicia el pod si la app no responde.
- **Readiness Probe:** `GET /actuator/health/readiness` — detiene el tráfico si la app no está lista.
- **Startup Probe:** `GET /actuator/health` — da tiempo al pod para arrancar.

---

## API REST — Endpoints

| Método | Endpoint                                           | Descripción                    |
|--------|----------------------------------------------------|--------------------------------|
| POST   | `/api/v1/clientes`                                 | Crear un cliente               |
| PUT    | `/api/v1/clientes/{id}`                            | Actualizar un cliente          |
| GET    | `/api/v1/clientes/{id}`                            | Obtener cliente por ID         |
| GET    | `/api/v1/clientes/documento/{numeroDocumento}`     | Obtener cliente por documento  |
| GET    | `/api/v1/clientes`                                 | Listar todos los clientes      |
| POST   | `/api/v1/clientes/{clienteId}/direcciones`         | Agregar dirección              |
| DELETE | `/api/v1/clientes/{clienteId}/direcciones/{id}`    | Eliminar dirección             |

---

## Ejemplos cURL

### Crear un cliente

```bash
curl -X POST http://localhost:8080/api/v1/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "tipoDocumento": "CC",
    "numeroDocumento": "10234567",
    "nombres": "Juan Pablo",
    "apellidos": "García López",
    "email": "juan.garcia@email.com",
    "telefono": "3101234567",
    "fechaNacimiento": "1990-05-15"
  }'
```

### Listar todos los clientes

```bash
curl http://localhost:8080/api/v1/clientes
```

### Obtener cliente por ID

```bash
curl http://localhost:8080/api/v1/clientes/1
```

### Obtener cliente por número de documento

```bash
curl http://localhost:8080/api/v1/clientes/documento/10234567
```

### Actualizar un cliente

```bash
curl -X PUT http://localhost:8080/api/v1/clientes/1 \
  -H "Content-Type: application/json" \
  -d '{
    "tipoDocumento": "CC",
    "numeroDocumento": "10234567",
    "nombres": "Juan Pablo",
    "apellidos": "García Rodríguez",
    "email": "juanp@email.com",
    "telefono": "3209876543",
    "fechaNacimiento": "1990-05-15"
  }'
```

### Agregar una dirección

```bash
curl -X POST http://localhost:8080/api/v1/clientes/1/direcciones \
  -H "Content-Type: application/json" \
  -d '{
    "tipo": "CASA",
    "direccion": "Calle 50 # 30-10",
    "ciudad": "Medellín",
    "departamento": "Antioquia",
    "codigoPostal": "050001"
  }'
```

### Eliminar una dirección

```bash
curl -X DELETE http://localhost:8080/api/v1/clientes/1/direcciones/1
```

### Verificar estado de salud

```bash
curl http://localhost:8080/actuator/health
```

---

## Tecnologías Utilizadas

| Tecnología              | Versión   | Uso                                    |
|-------------------------|-----------|----------------------------------------|
| Java                    | 21        | Lenguaje principal                     |
| Spring Boot             | 3.3.0     | Framework principal                    |
| Spring Data JPA         | 3.3.0     | Persistencia                           |
| H2 Database             | 2.x       | Base de datos en memoria               |
| Spring Boot Actuator    | 3.3.0     | Health checks y métricas               |
| Springdoc OpenAPI       | 2.5.0     | Documentación Swagger UI               |
| JUnit 5                 | 5.10+     | Pruebas unitarias                      |
| Mockito                 | 5.x       | Mocking en pruebas                     |
| JaCoCo                  | 0.8.12    | Cobertura de código (>80%)             |
| Docker                  | 24+       | Containerización                       |
| Kubernetes              | 1.28+     | Orquestación                           |

---

## Principios Aplicados

- **Arquitectura Hexagonal** (Ports & Adapters)
- **SOLID** — Responsabilidad única, Open/Closed, Inversión de dependencias
- **Clean Code** — Nombres descriptivos, funciones pequeñas, sin comentarios redundantes
- **Java Records** para DTOs inmutables
- **Immutability** en las entidades de dominio
- **Domain-Driven Design** — Agregados, entidades de dominio, excepciones de dominio

---

## Contacto

Proyecto desarrollado como prueba técnica para **Audifarma S.A.**
