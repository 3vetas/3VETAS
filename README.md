# 3VETAS

Aplicación web para configurar y gestionar pedidos de piezas de madera a medida. 3VETAS conecta el catálogo, el planificador visual de corte y el seguimiento de pedidos en una misma experiencia para clientes y personal del taller.

## 1. Presentación de 3VETAS

3VETAS permite diseñar proyectos de corte a medida, calcular alternativas de aprovechamiento del tablero y gestionar el pedido hasta su entrega. El backend valida las solicitudes y mantiene las reglas de cálculo y de existencias que se aplican al pedido.

## 2. Funcionalidades principales

- Consulta del catálogo de tableros y sus características.
- Creación de proyectos con grupos de material y piezas configurables.
- Cálculo de alternativas de optimización en el backend y visualización de los planos de corte.
- Selección de una alternativa, preparación del carrito y envío del pedido.
- Validación del pedido y de las existencias, con aceptación automática cuando se cumplen las comprobaciones o revisión por Producción cuando la solicitud queda pendiente.
- Consulta del historial y del estado de los pedidos, con gestión de sus transiciones por el taller.
- Gestión de usuarios y catálogo desde el área administrativa.
- Gestión de datos de perfil y direcciones.

El carrito se guarda en el almacenamiento de sesión del navegador. La API recibe la solicitud al tramitar el pedido.

## 3. Roles y permisos

| Rol | Acceso principal |
| --- | --- |
| `USUARIO` | Consultar el catálogo, gestionar sus proyectos y datos personales, tramitar pedidos y consultar los propios pedidos. |
| `PRODUCCION` | Consultar y revisar pedidos, aceptar o rechazar solicitudes pendientes y gestionar los estados del proceso productivo. Puede consultar recursos vinculados a los pedidos según las autorizaciones de la API. |
| `ADMIN` | Gestionar usuarios y catálogo y acceder a las operaciones administrativas autorizadas. |

La API comprueba tanto el rol como la titularidad cuando la operación depende de quién creó el recurso.

## 4. Arquitectura

La aplicación utiliza una arquitectura cliente-servidor. Angular presenta la interfaz; Spring Boot expone la API REST y aplica las reglas de negocio; MySQL conserva los datos. El frontend envía las peticiones bajo `/api`.

```mermaid
flowchart LR
    Navegador --> Nginx
    Nginx -->|Aplicación Angular| Navegador
    Nginx -->|/api| API[Backend Spring Boot]
    API --> MySQL[(MySQL)]
    API --> Gmail[Gmail OAuth 2.0]
```

En desarrollo, Angular usa un proxy hacia el backend. En producción, Nginx sirve los recursos compilados y hace de proxy inverso de la API.

## 5. Tecnologías utilizadas

| Área | Tecnología |
| --- | --- |
| Interfaz web | Angular 22.2.3, TypeScript 6.0.3 y RxJS 7.8.2 |
| Entorno del frontend | Node.js 22.22.3 para la imagen de compilación y npm 11.19.1 |
| API | Java 25 y Spring Boot 4.1.2 |
| Persistencia | Spring Data JPA, Hibernate y MySQL 8.4 |
| Migraciones | Flyway |
| Seguridad | Spring Security, JWT en cookie, Jakarta Validation y BCrypt |
| Mapeo | MapStruct 1.6.3 |
| Documentación de API | Springdoc OpenAPI 3.1.1 y Swagger UI |
| Construcción y pruebas | Maven Wrapper, npm, JUnit, Mockito, MockMvc y Vitest |
| Contenedores | Docker Engine, Docker Compose y Nginx |

## 6. Estructura del repositorio

```text
.
├── backend/       API Spring Boot, migraciones y pruebas Java
├── frontend/      Aplicación Angular, rutas, componentes y servicios HTTP
├── docker/        Recursos auxiliares del entorno local
├── docker-compose.yml
└── docker-compose.prod.yml
```

El backend se organiza por dominios: catálogo, proyectos, optimizaciones, pedidos, usuarios, seguridad y componentes comunes. El frontend separa páginas, componentes, servicios, modelos, guards e interceptores.

## 7. Seguridad

- La autenticación combina contraseña y código de verificación enviado por correo. Tras verificarlo, el backend emite un JWT en una cookie `HttpOnly`.
- Las solicitudes de modificación están protegidas mediante CSRF. El navegador obtiene la cookie `XSRF-TOKEN` y envía el valor en `X-XSRF-TOKEN`.
- Las contraseñas se codifican con BCrypt.
- Spring Security requiere autenticación para las operaciones protegidas; la autorización por rol y titularidad se aplica además en los controladores y servicios.
- CORS se configura mediante la lista de orígenes permitidos.
- El flujo de acceso incluye recuperación y restablecimiento de contraseña mediante correo.
- Las credenciales de Gmail OAuth 2.0 y otros valores sensibles se proporcionan mediante configuración externa; no deben incluirse en el repositorio.

## 8. API REST

El contexto de la API es `/api`. Los controladores cubren autenticación, información y estado de la API, catálogo, usuarios, personas, direcciones, proyectos, optimizaciones y pedidos. Las respuestas siguen la estructura común `metadata`, `message` y `data`, y los errores se gestionan de forma centralizada.

Con el backend local en el puerto 8080:

- Swagger UI: `http://localhost:8080/api/swagger-ui/index.html`
- Documento OpenAPI: `http://localhost:8080/api/v3/api-docs`
- Estado de la API: `http://localhost:8080/api/system/health`
- Información de la API: `http://localhost:8080/api/system/info`

Las operaciones que modifican datos requieren autenticación, autorización y el token CSRF correspondiente, salvo que el contrato de la operación indique que es pública.

## 9. Base de datos y migraciones

MySQL almacena usuarios, personas y direcciones; productos del catálogo y sus existencias; proyectos, grupos de material, piezas y optimizaciones; y pedidos, líneas, estados y movimientos de stock.

Flyway crea y actualiza el esquema al iniciar el backend. También carga los datos iniciales requeridos por la aplicación, incluidos los roles, los usuarios iniciales y el catálogo. El volumen de MySQL conserva los datos entre reinicios de los contenedores.

## 10. Requisitos previos

Para el desarrollo local se necesita:

- Docker Engine y Docker Compose para MySQL, el backend y los servicios auxiliares.
- Node.js 22.22.3 y npm 11.19.1 para ejecutar Angular localmente.
- Java 25 para ejecutar el backend fuera de Docker.
- Acceso a Gmail OAuth 2.0 cuando se utilice el servicio real de correo. El Compose de desarrollo incluye un simulador de correo.

## 11. Configuración y ejecución local

Desde la raíz, inicia el backend, MySQL y los servicios auxiliares de desarrollo:

```bash
docker compose up --build -d
```

Después, inicia el frontend:

```bash
cd frontend
npm ci
npm start
```

Abre `http://localhost:4200`. El proxy de Angular reenvía `/api` al backend local. El Compose de desarrollo también expone MySQL en el puerto 3306 y phpMyAdmin en `http://localhost:8081`.

Para ejecutar el backend directamente, crea `backend/src/main/resources/application.properties` a partir de `application.properties.example` y configura las variables de entorno que requiere la plantilla. No añadas el archivo generado ni sus credenciales al control de versiones. Desde `backend`, ejecuta:

```bash
# Comando para Windows
.\mvnw.cmd spring-boot:run

# Comando para Linux o macOS
./mvnw spring-boot:run
```

## 12. Pruebas

En el backend, desde `backend`:

```bash
# Comando para Windows
.\mvnw.cmd test

# Comando para Linux o macOS
./mvnw test
```

El backend contiene pruebas de servicios, controlador, autenticación, autorización de recursos y arranque de la aplicación.

En el frontend, desde `frontend`:

```bash
npm test
```

El script está configurado con el ejecutor de pruebas de Angular y Vitest. El frontend contiene pruebas de servicios, guards, interceptor, componentes y páginas. Estos comandos describen cómo solicitar las pruebas; no implican que se hayan ejecutado o superado.

## 13. Despliegue en producción

La arquitectura de producción utiliza Ubuntu 26.04.1 LTS en IsardVDI. El acceso externo al servidor se realiza mediante Bastion. Docker Compose ejecuta tres servicios: Nginx, el backend Spring Boot con Java 25 y MySQL 8.4.

Nginx publica los puertos 80 y 443, sirve Angular y reenvía `/api` al backend. El backend y MySQL se comunican por la red interna de Docker y no publican puertos al exterior. MySQL usa almacenamiento persistente.

El dominio de la aplicación es `https://app.3vetas.dev`. HTTPS utiliza certificados de Let's Encrypt obtenidos mediante validación DNS-01. Certbot se ejecuta en un contenedor temporal y los certificados se guardan de forma persistente fuera del repositorio. La configuración de los servicios se inyecta mediante variables de entorno; las credenciales y los certificados permanecen fuera del control de versiones y de las imágenes.

## 14. Integración y despliegue continuos (CI/CD)

La estrategia de CI/CD utiliza GitHub Actions:

1. Las pull requests dirigidas a `main` ejecutan la compilación y las pruebas antes de integrar los cambios.
2. Tras integrar cambios en `main`, el flujo de despliegue se conecta al servidor mediante SSH.
3. El servidor actualiza el repositorio y reconstruye y actualiza los contenedores con Docker Compose.
4. El volumen de MySQL se conserva durante las actualizaciones.

Las credenciales necesarias para automatizar el acceso se gestionan mediante GitHub Actions Secrets. Los nombres de workflows, secretos y scripts dependen de la configuración concreta del repositorio y no se especifican aquí.

## 15. Autores

- Ion Cerezo Valero
- Jabier Zurro Aduriz
- Laura González Gómez