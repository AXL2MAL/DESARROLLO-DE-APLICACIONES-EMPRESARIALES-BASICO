# Almacén · Catálogo de productos
Aplicación local de un solo módulo para consultar existencias y mantener los precios de un pequeño almacén. El proyecto incluye el código fuente, el ejecutable y las bibliotecas necesarias para funcionar sin descargar dependencias.

## Abrir la aplicación
1. Extrae el ZIP completo en una carpeta donde tengas permiso de escritura.
2. Abre una terminal en la carpeta que contiene Inventario.jar. Comprueba con `java -version` que tienes Java 17 o posterior.
3. Ejecuta `java -jar Inventario.jar`. Espera el mensaje «Catálogo disponible» y abre `http://localhost:3000/productos` en tu navegador.
4. Registra un producto, búscalo, edítalo y elimínalo. La base de datos empieza vacía. Para detener el servidor, pulsa Ctrl+C en la terminal.

Si el puerto está ocupado, ejecuta `java -Dpuerto=3001 -jar Inventario.jar` y abre el puerto 3001. El servidor escucha en la máquina donde ejecutas Java.

## Base de datos
El archivo [inventario.sql](src/main/resources/catalogo/inventario.sql) crea la tabla producto en H2. BaseDatos.inicializar lee una copia del mismo recurso incluida en el JAR. La condición IF NOT EXISTS permite reiniciar la aplicación conservando los registros. H2 guarda los datos en datos/catalogo.mv.db, bajo el directorio desde el que ejecutaste Java. Usa siempre el mismo directorio.

Con el servidor detenido, ejecuta `java -jar Inventario.jar consulta` desde esa carpeta. Verás la sentencia SELECT y las filas almacenadas. Vuelve a iniciar el servidor para consultarlas desde el navegador.

## Archivos para la defensa
- src/main/resources/catalogo/productos.mustache contiene el formulario HTML y el listado.
- src/main/java/pe/inventario/ProductoServlet.java recibe las peticiones y prepara la respuesta.
- Producto.java representa un registro y ProductoDao.java ejecuta las consultas y escrituras JDBC.
- BaseDatos.java abre conexiones y aplica el esquema. Inicio.java registra el servlet y arranca Tomcat.
- [Defensa.md](Defensa.md) propone una práctica de diez minutos con el mismo producto en todas las capas.

## Recompilar después de modificar el código
Con el JDK 17 o posterior, ejecuta desde la raíz del proyecto los siguientes comandos. Crea la carpeta clases si todavía no existe.

```sh
mkdir clases
javac --release 17 -encoding UTF-8 -cp "lib/*" -d clases src/main/java/pe/inventario/*.java
jar --create --file Inventario.jar --manifest MANIFEST.MF -C clases . -C src/main/resources .
```

La recompilación incorpora también las modificaciones que hagas en la vista y el SQL. Mantén la carpeta lib junto al JAR.

## Referencias técnicas
Apache Software Foundation. (s. f.). *Apache Tomcat 10.1 documentation*. https://tomcat.apache.org/tomcat-10.1-doc/

H2 Database Engine. (s. f.). *Features*. https://h2database.com/html/features.html

Oracle. (s. f.). *Using prepared statements*. https://docs.oracle.com/javase/tutorial/jdbc/basics/prepared.html

Spullara, S. (s. f.). *Mustache.java* [Software]. GitHub. https://github.com/spullara/mustache.java
