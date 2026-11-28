# SIGETUR Backend — PERÚ TOURS (Caso 12)

Backend REST desarrollado en **Spring Boot** para la gestión de solicitudes, cotizaciones a medida, pagos y emisión de constancias de viaje de la agencia **PERÚ TOURS**.

- **Curso:** CC341A — Ingeniería de Software
- **Entregable:** Quinta Práctica Calificada
- **Integrantes:** Marco Antonio Huamani Bonifacio y Sebastián Ángel Berrú Ninahuanca

---

## Alcance Funcional (PC5)

### CUN-02: Cotizar Paquete Turístico a Medida

Permite al cliente registrar una solicitud de viaje y al agente receptivo armar y versionar propuestas económicas:

- Registro de solicitudes de paquete turístico (`/api/v1/solicitudes`).
- Consulta y gestión del catálogo de servicios turísticos (`/api/v1/servicios`).
- Emisión de cotizaciones con margen comercial del 15%, observaciones del socio, reajuste de versiones, aprobación o cancelación (`/api/v1/cotizaciones`).

### CUN-03: Gestionar Venta y Pago de Paquete

Permite concretar la venta únicamente sobre cotizaciones aprobadas y emitir el comprobante de viaje:

- Registro y validación de pagos (`/api/v1/pagos`).
- Emisión de constancia de viaje con código de voucher y QR (`/api/v1/constancias`).

---

## Tecnologías y Estructura

- **Lenguaje y Framework:** Java 25, Spring Boot 4.2.0, Spring Data JPA
- **Base de Datos:** PostgreSQL (`sigetur_db`, esquema `sigetur`)
- **Documentación API:** SpringDoc OpenAPI / Swagger UI
- **Organización por capas** en `pe.edu.uni.sigetur.backend`:
    - `model` y `repository`: entidades JPA y acceso a datos.
    - `dto`: contratos de entrada y salida de la API.
    - `service`: reglas de negocio y control de estados.
    - `controller`: endpoints REST y manejo de errores.

---

## Arranque Local y Pruebas

### 1. Comandos

```powershell
# Ejecutar pruebas
.\mvnw.cmd test

# Iniciar el servidor
.\mvnw.cmd spring-boot:run
```

### 2. Documentación y pruebas rápidas

- **Swagger UI:** `http://localhost:8080/docs`
- **Colección de prueba:** [demo.http](demo.http) incluye ejemplos JSON listos para probar los flujos de **CUN-02** y **CUN-03**.
