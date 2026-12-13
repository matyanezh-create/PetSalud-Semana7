# PetSalud | PBY2202 · Semana 8 · Forma B

Aplicación Spring Boot 3.3.6, Java 17, Maven Wrapper 3.9.9. Ocho módulos en un único proceso. Incluye 48 operaciones, autenticación HTTP Basic, CSRF, HAL y documentación OpenAPI 3.0.1.

## Iniciar la demostración local

Con JDK 17 en JAVA_HOME, extrae el ZIP y abre PowerShell en la carpeta del pom.xml. La primera compilación descarga dependencias.

```powershell
.\mvnw.cmd clean verify
java -jar target/PetSalud-API.jar --server.port=18086
```

Para ejecutar directamente el JAR adjunto, usa el mismo comando sin el prefijo target/. Abre http://127.0.0.1:18086/swagger-ui.html y consulta http://127.0.0.1:18086/v3/api-docs. Sin el parámetro de puerto se usa 8080. Los ejemplos de Swagger ilustran ese puerto predeterminado. Los enlaces reales se calculan según la solicitud.

El perfil demo solo escucha en la interfaz local. H2 se reinicia en cada arranque. Acceso ficticio para Authorize en Swagger UI con ana@example.test y Demo-2026!. Prueba GET /api/citas/1 y sigue _links.expedientes.href. Consulta GET /api/csrf justo antes de cada escritura. Conserva la cookie XSRF-TOKEN y usa su valor en la cabecera X-XSRF-TOKEN. Swagger UI tiene habilitada la integración CSRF.

## Reproducir las pruebas de Postman

1. Importa docs/openapi.json en Postman como OpenAPI. La conversión realizada con openapi-to-postmanv2 se conserva en docs/Importacion.postman_collection.json.
2. Inicia una instancia demo limpia en 18086. Importa docs/Pruebas.postman_collection.json y ejecuta la colección completa una vez en orden con cookies habilitadas. La variable baseUrl apunta al servidor local. La colección modifica datos de prueba, por lo que solo se debe ejecutar en demo. Reinicia la aplicación antes de repetir.
3. La alternativa de línea de comandos utilizada para comprobar las solicitudes fue Newman. Con Node y npm instalados se puede repetir con el siguiente comando.

```powershell
npx newman run docs/Pruebas.postman_collection.json
```

La ejecución de referencia incluyó 67 solicitudes y 106 aserciones. El token se obtiene 20 veces. Se validan códigos y enlaces self. La colección crea recursos antes de eliminar los registros de prueba. Los ID presuponen una instancia recién iniciada.

## Mapa del código y evidencias

- src/main/java/com/petsalud/backendpetsalud/Api.java configura OpenAPI, ejemplos, token y carga de datos demo.
- Enlaces.java concentra la navegación entre recursos. Los controladores declaran las operaciones, los servicios aplican la lógica de negocio y los repositorios acceden a JPA.
- src/test/java contiene las pruebas de contexto y contrato. Se comprueban errores, autenticación, edición de perfil y navegación.
- docs contiene la exportación original, respuestas HAL, capturas, la salida de Maven, el recorrido de enlaces y la ejecución de Newman. La validación OAS usó @apidevtools/swagger-parser.
- Para MySQL, selecciona el perfil mysql y define DB_URL, DB_USER y DB_PASSWORD para un esquema ya creado. Se usa validate. Este perfil no fue probado. Revisa permisos por recurso antes de utilizar datos reales.

## Publicación

Sube el contenido de esta carpeta a tu repositorio, conservando .mvn y evitando target y archivos de configuración personales. Verifica que el docente tenga acceso. Copia la URL en el informe y en la entrega del AVA.

