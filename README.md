# PetSalud · Semana 7 · Forma B

API de Citas y Mascotas con Java 17, Spring Boot 3.3.6, Spring Security y springdoc 2.6.0. El contrato se obtiene de los controladores y los modelos de src/main/java/com/petsalud/backendpetsalud.

## Ejecución en Windows

Descomprimir el proyecto. Abrir PowerShell donde está pom.xml con JDK 17 y JAVA_HOME configurado. La primera descarga de Maven y sus dependencias requiere internet.

~~~powershell
.\mvnw.cmd "-DforkCount=0" package
java -jar target/petsalud-semana7.jar --spring.profiles.active=demo --server.port=8089
~~~

En Linux o macOS usar sh mvnw en lugar de .\mvnw.cmd. También se puede abrir pom.xml en el IDE y sincronizar Maven. El perfil demo usa H2 en memoria, solo escucha en 127.0.0.1 y reinicia los datos al cerrar con Ctrl+C. Usar exclusivamente datos ficticios. No desplegar demo en producción.

- Swagger UI en http://localhost:8089/swagger-ui.html
- Contrato en http://localhost:8089/v3/api-docs
- Para el puerto estándar 8080 omitir --server.port=8089 y ajustar baseUrl en la colección.
- En Authorize ingresar cliente@demo.test y Demo-7. El cliente tiene ID 1 y el veterinario ID 2.

## Prueba manual en Swagger UI

Pulsar Try it out y Execute. Usar los ID devueltos en cada alta. En una base recién iniciada ambas altas asignan ID 1.

1. Registrar la mascota mediante POST /api/mascotas/propietario/1 con este cuerpo.

~~~json
{"nombre":"Luna","especie":"Felina","raza":"Mestiza","fechaNacimiento":"2022-04-15","sexo":"Hembra"}
~~~

2. Consultar GET /api/mascotas/1. En PUT /api/mascotas/1 enviar los cinco campos con nombre Luna Sur. Revisar GET /api/mascotas/propietario/1.
3. En POST /api/citas usar mascotaId=1, veterinarioId=2, fechaHora=2030-05-10T10:00:00 y motivo=Control. Son parámetros de consulta. Verificar Agendada en GET /api/citas/1.
4. En PUT /api/citas/1/estado indicar estado=Completada. Consultar /api/citas/mascota/1, /api/citas/veterinario/2 y /api/citas/entre-fechas con inicio=2030-05-10T00:00:00 y fin=2030-05-11T00:00:00.
5. Hacer DELETE /api/citas/1 y DELETE /api/mascotas/1. Ambos deben devolver 204. Consultar nuevamente los ID para comprobar 404. El borrado es físico.

El navegador usa la cookie XSRF-TOKEN. Otros clientes deben solicitar GET /csrf sin autenticación antes de cada escritura, conservar la cookie y enviar el valor token en X-XSRF-TOKEN junto con Basic. La colección lo hace automáticamente.

## Exportación y validación

~~~powershell
curl.exe -fsS http://localhost:8089/v3/api-docs -o contrato-local.json
npx --yes openapi-to-postmanv2 -s contrato-local.json -o import-local.json -p
npx --yes newman run docs/PetSalud.postman_collection.json
~~~

Los dos últimos comandos requieren Node.js y npm. En Postman también se puede importar docs/api.json mediante Import y elegir una colección. Para ejecutar los casos en orden importar docs/PetSalud.postman_collection.json y usar Run collection con las cookies activadas. Ejecutar solo en la base demo. La colección toma los ID de las respuestas y elimina los registros creados.

En docs se incluyen api.json sin editar, import.json generado con el conversor de Postman, la colección con pruebas, las respuestas de Swagger UI en ui.json, las capturas PNG y newman.txt. Se esperan 22 solicitudes y 34 comprobaciones sin fallos. La conversión simple no incorpora los scripts de prueba de la colección ejecutable.

## Configuración MySQL

Sin el perfil demo se requieren DB_USER y DB_PASSWORD. DB_URL por defecto apunta a jdbc:mysql://localhost:3306/petsalud. Usar una base de desarrollo vacía con permisos para crear tablas y revisar ddl-auto antes de conectar otras bases. No incluir credenciales reales en el repositorio. Las pruebas adjuntas corresponden exclusivamente a H2.
