# Reto4 AD - API Vuelos y Transporte

API REST implementada con Spring Boot, Spring Security y MongoDB Atlas para gestionar vuelos, aeropuertos y reservas.

## Tecnologias

- Java 17
- Spring Boot
- Spring Data MongoDB
- Spring Security (HTTP Basic)
- Lombok

## Configuracion

Configura la conexion a MongoDB Atlas en `src/main/resources/application.properties`:

```properties
spring.data.mongodb.uri=<TU_URI_DE_MONGODB_ATLAS>
spring.data.mongodb.database=Vuelos_Transporte
```

Tambien puedes usar variable de entorno `MONGODB_URI`.

## Volcado de datos

Los datos de la base de datos **Vuelos_Transporte** están incluidos en la carpeta **`dump/`** en la raíz del proyecto. Es un volcado realizado con `mongodump` y contiene las colecciones: `aeropuertos`, `vuelos`, `reservas` y `users`.

**Estructura:**
```
dump/
└── Vuelos_Transporte/
    ├── aeropuertos.bson (+ .metadata.json)
    ├── vuelos.bson (+ .metadata.json)
    ├── reservas.bson (+ .metadata.json)
    └── users.bson (+ .metadata.json)
```

**Restaurar en MongoDB (local o Atlas):**
```bash
mongorestore --uri="<TU_URI_MONGODB>" --db=Vuelos_Transporte dump/Vuelos_Transporte
```

## Colecciones MongoDB

- `aeropuertos`
- `vuelos`
- `reservas`
- `users`

## Prefijo de API

Todos los endpoints usan el prefijo: `/apiv1`

## Endpoints

### 1) Listar vuelos

- Metodo: `GET`
- URL: `/apiv1/vuelos`
- Autenticacion: No

Ejemplo de respuesta:

```json
[
  {
    "_id": "6977545302c1789475a830fc",
    "codigo_vuelo": "IB3001",
    "aerolinea": "Iberia",
    "origen_id": "MAD",
    "destino_id": "AGP",
    "fecha_salida": "2026-03-15T08:30:00",
    "fecha_llegada": "2026-03-15T09:45:00",
    "precio": 45.5,
    "asientos_disponibles": 120,
    "estado": "PROGRAMADO"
  }
]
```

### 2) Obtener vuelo por id

- Metodo: `GET`
- URL: `/apiv1/vuelos/{id}`
- Autenticacion: No

Ejemplo de respuesta:

```json
{
  "_id": "6977545302c1789475a830fc",
  "codigo_vuelo": "IB3001",
  "aerolinea": "Iberia",
  "origen_id": "MAD",
  "destino_id": "AGP",
  "fecha_salida": "2026-03-15T08:30:00",
  "fecha_llegada": "2026-03-15T09:45:00",
  "precio": 45.5,
  "asientos_disponibles": 120,
  "estado": "PROGRAMADO"
}
```

### 3) Crear vuelo

- Metodo: `POST`
- URL: `/apiv1/vuelos`
- Autenticacion: Si (HTTP Basic)

Ejemplo de body:

```json
{
  "codigo_vuelo": "IB4001",
  "aerolinea": "Iberia",
  "origen_id": "MAD",
  "destino_id": "SVQ",
  "fecha_salida": "2026-04-01T10:15:00",
  "fecha_llegada": "2026-04-01T11:25:00",
  "precio": 59.99,
  "asientos_disponibles": 90,
  "estado": "PROGRAMADO"
}
```

### 4) Listar aeropuertos

- Metodo: `GET`
- URL: `/apiv1/aeropuertos`
- Autenticacion: No

Ejemplo de respuesta:

```json
[
  {
    "_id": "MAD",
    "nombre": "Adolfo Suarez Madrid-Barajas",
    "ciudad": "Madrid",
    "pais": "Espana",
    "latitud": 40.4839,
    "longitud": -3.5679,
    "zonas_horaria": "Europe/Madrid"
  }
]
```

### 5) Crear reserva de vuelo

- Metodo: `POST`
- URL: `/apiv1/reservas-vuelos`
- Autenticacion: Si (HTTP Basic)

Ejemplo de body:

```json
{
  "vuelo_codigo": "IB3001",
  "nombre_pasajero": "Ana Garcia",
  "email": "ana.g@example.com",
  "asientos_reservados": 2
}
```

Ejemplo de respuesta:

```json
{
  "_id": "6977557e02c1789475a83119",
  "vuelo_codigo": "IB3001",
  "nombre_pasajero": "Ana Garcia",
  "email": "ana.g@example.com",
  "fecha_reserva": "2026-03-22T08:00:00",
  "asientos_reservados": 2,
  "precio_total": 91.0
}
```

## Errores y validaciones

La API usa `@RestControllerAdvice` y devuelve errores con este formato:

```json
{
  "error": "Peticion invalida",
  "message": "El campo vuelo_codigo es obligatorio",
  "errorCode": 400
}
```

Codigos implementados:

- `400`: validaciones de entrada o negocio invalido.
- `401`: usuario no autenticado en endpoints protegidos.
- `404`: vuelo no encontrado.
- `500`: error interno no controlado.
