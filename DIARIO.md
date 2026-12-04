# Diario de trabajo

Registro de lo que se hace cada día, los problemas que aparecen y cómo se resuelven. Servirá de base para el apartado 2 de la memoria (temporalización y retos).

## Sábado 24 de octubre de 2026

**Hecho**
- Elección del proyecto: web de consulta de Fórmula 1 ("Paddock").
- Decisión de tecnologías: Java + Spring Boot + Thymeleaf, HTML y CSS, sin JavaScript.
- Instalación de JDK 21 (Eclipse Temurin), Git y Visual Studio Code.
- Creación del proyecto base con Spring Initializr y primer commit en GitHub.
- Comprobación de que la aplicación arranca (Tomcat en el puerto 8080).
- Elección de la temporada 2025 como fuente de datos (temporada cerrada, datos estables).

**Problemas y soluciones**
1. `java -version` no funcionaba tras instalar el JDK. Causa: el PATH no se había actualizado. Solución: reiniciar VS Code y comprobar las opciones "Add to PATH" y "Set JAVA_HOME" del instalador.
2. El zip de Spring Initializr se descomprimió dentro de una carpeta `paddock` anidada, de modo que Git se inició en la carpeta equivocada. Solución: borrar el `.git` exterior y repetir `git init` dentro de la carpeta que contiene `pom.xml`.
3. `git push` falló con "Repository not found" porque el repositorio no existía todavía en GitHub. Solución: crear `paddock-f1` en GitHub y repetir el push.

**Aprendido**
- Diferencia entre Git (herramienta local) y GitHub (servicio web).
- Los comandos de `git config` no muestran salida cuando funcionan.

## Domingo 25 de octubre de 2026

N/A

## Lunes 26 de octubre de 2026

**Hecho**
- Revisé el archivo application.properties y entendí qué hace cada línea: la base de datos H2 se guarda en un archivo para que los datos no se pierdan al apagar la aplicación, y Hibernate crea las tablas a partir de las entidades.
- Creé las entidades Circuito y Escuderia. Cada una representa una tabla de la base de datos, y cada objeto, una fila.
- Hice un commit por cada entidad y los subí a la rama feature/modelo-datos.

**Lo que aprendí**
- Qué hacen las anotaciones @Entity y @Id, y por qué el id de Circuito y Escuderia es un texto que viene de la API.
- Por qué los campos son privados y se leen con getters.

**Problemas y soluciones**
- Por el momento aparente nada, fase muy inicial del proyecto.

## Martes 27 de octubre de 2026

**Hecho**
- Creé las entidades Piloto, Carrera y Resultado, cada una con su commit.

**Aprendido**
- @ManyToOne: muchos pilotos pertenecen a una escudería, y en la tabla se guarda como clave foránea.
- Diferencia entre un identificador de texto (Circuito, Escuderia, Piloto) y uno generado por la base de datos (Carrera, Resultado).
- Uso de Integer en vez de int cuando el valor puede ser null, como la posición final de un piloto que no termina.
- Resultado une Carrera, Piloto y Escuderia, y de ahí saldrán las estadísticas.

**Problemas y soluciones**
1. En la consola H2 no aparecen las tablas.
   - Causa: la consola trae por defecto la URL jdbc:h2:mem:testdb, que es una base en memoria distinta de la nuestra.
   - Solución: escribir la URL de application.properties (jdbc:h2:file:./data/paddock).

2. Cambié una entidad y la tabla no se actualiza bien.
   - Causa: ddl-auto=update añade columnas, pero no borra ni modifica las existentes.
   - Solución: en desarrollo, borrar la carpeta data/ para regenerar la base de datos.

## Miércoles 28 de octubre de 2026

**Hecho**
- Revisé los cinco repositorios Spring Data (Circuito, Escuderia, Piloto, Carrera y Resultado) y los subí en dos commits.
- Creé la clase SecurityConfig, en un paquete nuevo llamado config, para que las páginas sean públicas y para poder usar la consola H2.
- Comprobé en la consola H2 que existen las cinco tablas y que PILOTO tiene la columna ESCUDERIA_ID.
- Abrí el Pull Request "Modelo de datos" y lo fusioné en main.

**Aprendido**
- Qué es un repositorio: una interfaz que, al extender JpaRepository, ya trae guardar, buscar y borrar sin escribir SQL.
- Que Spring construye consultas a partir del nombre del método, por ejemplo findByTemporadaOrderByRonda.
- Por qué findByTemporadaAndRonda devuelve un Optional: la carrera puede no existir.
- Que Spring Security bloquea todo por defecto, y que la consola H2 necesita una configuración propia para poder mostrarse.

**Problemas y soluciones**
- No entendía qué debía poner en el campo JDBC URL de la consola H2.
   - Causa: no sabía que había que copiar el valor de spring.datasource.url del archivo application.properties.
   - Solución: copiar solo lo que va después del signo igual y pegarlo en lugar de la URL que trae por defecto.
   - Aprendido: la consola H2 se conecta a la base de datos que indique esa URL, y si no coincide con la de la aplicación no se ven las tablas.

**Dudas pendientes**
- Cómo se va a convertir el JSON de la API en objetos Piloto, Carrera y Resultado.
- Qué pasará con un piloto que cambie de equipo durante la temporada, ya que Piloto guarda una sola escudería.
- Cuándo hace falta realmente la carga LAZY y qué error da si se usa mal.
- Por qué la clave de Carrera se genera sola y la de Piloto no.

## Jueves 29 – Domingo 1 de noviembre de 2026

**Hecho**
- Creé la rama feature/importador-f1 y añadí la configuración de la API Jolpica-F1 y de la temporada (2025) en application.properties.
- Incorporé las clases del importador, cada una en su commit: JolpicaDto, JolpicaClient, ImportadorService (con ColoresEscuderia) e ImportadorRunner.
- Arranqué la aplicación y comprobé en la consola H2 que se habían importado los datos.

**Aprendido**
- La aplicación guarda una copia de los datos de la API en su propia base de datos, en lugar de llamar a la API en cada visita. Así las páginas cargan rápido, no dependemos de que la API esté disponible y no superamos sus límites.
- La API devuelve JSON, y los record de JolpicaDto son las estructuras a las que Jackson convierte ese JSON. Sus nombres están en inglés porque tienen que coincidir con los de la API.
- JolpicaClient usa RestClient para hacer las peticiones y respeta los límites de la API (4 por segundo y 500 por hora) con una pausa entre peticiones. También envía un User-Agent propio, que la API exige.
- Los números llegan como texto en el JSON ("25", "1"), y el importador los convierte. Si un dato no existe (como el número de un piloto) se guarda como null.
- La API no dice en qué equipo está cada piloto, solo con qué equipo corrió cada carrera, así que los pilotos se crean a partir de los resultados y se les asigna el último equipo.
- ImportadorService va en una sola transacción (@Transactional): si algo falla a mitad, no se guarda nada y la base de datos queda como estaba.
- ImportadorRunner se ejecuta al arrancar y solo importa si la temporada aún no está en la base de datos, para no duplicar datos.

**Problemas y soluciones**
1. Error 429 "Too Many Requests".
   Causa: superar el límite de la API (4 peticiones por segundo o 500 por hora).
   Solución: el cliente espera 0,3 segundos entre peticiones y reintenta hasta tres veces si le dicen que espere.

2. La API rechaza las peticiones.
   Causa: la API pide un User-Agent propio que identifique la aplicación.
   Solución: JolpicaClient lo envía en todas las peticiones.

3. La aplicación arranca pero sin datos.
   Causa: la API no responde o no hay conexión a internet.
   Solución: el runner captura el error y lo escribe en el log. Se reinicia cuando la API vuelva.

4. "Database may be already in use".
   Causa: dos copias de la aplicación usando el mismo archivo de base de datos.
   Solución: cerrar la que sobra antes de arrancar de nuevo.

## Lunes 2 - Miércoles 11 de noviembre de 2026

**Hecho**

- Actualización de main y creación de la rama feature/feed-principal para la portada.
- Incorporación al proyecto de los archivos de la portada: entidad Noticia y su repositorio, carga de noticias de ejemplo, servicio del horario del fin de semana, controlador de la portada, plantillas Thymeleaf (index y fragmentos) y hoja de estilos.
- Nuevas propiedades en application.properties para el modo demostración (paddock.demo.ronda y paddock.demo.hoy).
- Comprobación con git status de que los 9 archivos (8 nuevos y 1 modificado) aparecen en la rama correcta.

**Decisiones**

- La portada muestra una carrera fija (ronda 1 de 2025, Gran Premio de Australia) con una fecha "de hoy" simulada, porque la temporada importada está cerrada y no hay un "próximo fin de semana" real.
- El horario de las sesiones es de ejemplo y las noticias son guías escritas para el proyecto, para no copiar contenido con derechos de autor ni inventar hechos.
- Sin JavaScript: la cuenta atrás se calcula en el servidor.

**Problemas y soluciones**

1. La página sale sin estilos si el navegador no carga estilos.css o las fuentes de Google (sin internet).

2. Error de Thymeleaf al leer los datos del servicio si hay un fallo de sintaxis en la plantilla.

## Lunes 16 - Martes 24 de noviembre de 2026

**Hecho**
- Cerré el feed principal en la rama feature/podio-portada: añadí a la portada el podio del último Gran Premio y el top 5 del campeonato de pilotos (PR #5).
- Hice la sección de pilotos en la rama feature/pilotos: un listado con una tarjeta por piloto, ordenado por la clasificación, y una ficha de cada uno con sus cifras de la temporada, sus datos y sus resultados carrera a carrera (PR #6).
- Hice la sección de escuderías en la rama feature/escuderias: un listado ordenado por el campeonato de constructores y una página de detalle con sus pilotos y sus puntos en cada carrera (PR #7).
- Hice la página de clasificación en la rama feature/clasificaciones, con dos pestañas: pilotos y constructores (PR #8).
- Activé en el menú los enlaces de Pilotos, Escuderías y Clasificación, que antes salían como "próximamente".
- Probé cada parte en el navegador antes de hacer los commits y marqué cada módulo como hecho en el README.

**Aprendido**
- Las clasificaciones no se guardan en la base de datos: ClasificacionService las calcula sumando los resultados guardados cada vez que se piden. Así no hay datos repetidos que puedan quedar desactualizados.
- Spring Data crea consultas a partir del nombre del método. Por ejemplo, findByCarreraTemporada busca los resultados cuya carrera es de una temporada concreta, sin escribir SQL.
- Los servicios devuelven record con los datos ya preparados para mostrar (textos, colores, puntos sin decimales), así las plantillas no tienen que acceder a la base de datos ni hacer cálculos.
- Con @PathVariable el controlador recoge una parte de la URL (/pilotos/max_verstappen) y con @RequestParam un parámetro (/clasificacion?tipo=constructores).
- Si el piloto o la escudería no existe, el controlador lanza ResponseStatusException con NOT_FOUND y el navegador recibe un error 404 en lugar de una página rota.
- Las pestañas de la clasificación son enlaces normales a la misma página con distinto parámetro, así que funcionan sin JavaScript.
- El color de cada escudería se pasa a la plantilla con th:style como una variable CSS (--equipo), y el CSS la usa para el borde de las tarjetas y las tablas.

**Decisiones**
- Los pilotos de una escudería se sacan de los resultados y no del campo escudería del piloto. Así aparecen todos los que corrieron con ella durante la temporada, también los que cambiaron de equipo a mitad de año. Esto resuelve una de las dudas que me quedaron del modelo de datos.
- En pantallas estrechas se ocultan las columnas menos importantes de las tablas para que la página no se desborde en el móvil.
- El podio de la portada es el de la última carrera de la temporada importada, y el top 5 es la clasificación final de 2025.

**Problemas y soluciones**
1. No aparecía el botón "Compare & pull request" en GitHub después de subir la rama feature/podio-portada.
   Causa: ese aviso solo sale durante un rato después del push y en la página principal del repositorio.
   Solución: crear el Pull Request a mano desde la pestaña Pull requests > New pull request, con base main y compare feature/podio-portada.
   
2. Extraer un zip sin quitar su nombre del destino crea una carpeta intermedia y los archivos no se fusionan con src.

3. Empezar una parte sin haber hecho git pull en main deja fuera los cambios de la parte anterior y da conflictos.

**Dudas pendientes**
- Las nacionalidades salen en inglés ("British", "Dutch") porque así llegan de la API. Queda pendiente traducirlas.
- Cada página de pilotos y escuderías recalcula la clasificación entera. Con una temporada es rápido, pero con muchas habría que guardarla o cachearla.

## Miércoles 25 de noviembre - Miércoles 2 de diciembre de 2026

**Hecho**
- Hice la sección de calendario y circuitos en la rama feature/circuitos (PR #10):
  - Una página /calendario con todas las carreras de la temporada en orden, su fecha, su circuito y su ganador. La carrera de la portada aparece marcada como "Este fin de semana".
  - Una página por circuito (/circuitos/{id}) con su localidad, su país, sus coordenadas y un enlace al mapa, más el podio, la pole y la vuelta rápida de la carrera que se corrió en él.
- Cambié en el menú "Circuitos" por "Calendario", porque a los circuitos se llega desde el calendario. Si alguien entra en /circuitos, se le redirige al calendario.
- Probé las páginas en el navegador antes de hacer los commits y marqué el módulo como hecho en el README. Con esto, todas las secciones del menú funcionan.
- Revisé la guía de Alura que el centro da como referencia para el README y la comparé con el README actual. Le faltan sobre todo la imagen de portada, las insignias, el índice, la lista de funcionalidades con capturas y la licencia.
- Revisé el enunciado de la entrega parcial del 6 de diciembre: el esqueleto de la aplicación en el repositorio y los apartados 1 y 2 de la memoria.
- Empecé la memoria: portada, índice con los 8 apartados y los apartados 1 (descripción y ámbito) y 2 (temporalización, diagrama de Gantt, retos y aprendizajes).

**Aprendido**
- Spring Data también crea consultas que combinan varias condiciones a partir del nombre del método: findByCircuitoIdAndTemporadaOrderByRonda busca las carreras de un circuito en una temporada, ordenadas por ronda.
- Un controlador puede devolver "redirect:/calendario" en lugar del nombre de una plantilla para mandar al navegador a otra dirección.
- Los tiempos de vuelta llegan como texto ("1:22.167"). Para saber cuál es la vuelta más rápida hay que pasarlos a milisegundos y compararlos como números.
- Con Locale.ROOT los decimales se escriben con punto, que es lo que necesita la dirección del mapa. Con el idioma español saldrían con coma y el enlace no funcionaría.
- Con th:href y una expresión se puede generar un enlace externo completo, y con target="_blank" y rel="noopener" se abre en una pestaña nueva de forma segura.
- Una memoria de proyecto, además de los apartados que pide el centro, suele llevar portada, índice, conclusiones, bibliografía y anexos.

**Decisiones**
- No hay un listado aparte de circuitos: el calendario hace esa función, porque cada carrera se corre en un circuito.
- El ganador de cada carrera se obtiene de los resultados guardados (el que tiene posición final 1), sin guardar nada nuevo en la base de datos.
- Si un tiempo de vuelta falta o no tiene el formato esperado, no se tiene en cuenta para la vuelta rápida en lugar de provocar un error.
- La memoria lleva los 5 apartados obligatorios del centro y, además, portada, índice, conclusiones, bibliografía y anexos. Para la entrega parcial, los apartados 3 a 8 van solo con su título y lo que incluirán.

**Problemas y soluciones**
- Si la propiedad paddock.demo.ronda no existe en application.properties, ninguna carrera se marca como "Este fin de semana", pero la página funciona igual porque tiene un valor por defecto.

## Miércoles 2 - Viernes 4 de diciembre de 2026

**Hecho**
- Rehice el README siguiendo la guía de Alura que da el centro: título centrado, insignias, imagen de portada, índice, funcionalidades, galería de capturas, instrucciones de ejecución, tecnologías, estructura del código, flujo de trabajo, autor y licencia (PR #12).
- Añadí la licencia MIT en el archivo LICENSE.
- Guardé las capturas de las páginas en docs/capturas, con nombres sin espacios ni tildes para que GitHub las muestre bien.
- Completé el apartado 3 de la memoria (recursos de hardware y software) y revisé los apartados 1 y 2.
- Preparé la memoria y el enlace al repositorio para la entrega parcial.

**Aprendido**
- Un README se puede escribir con HTML dentro del Markdown para centrar el título y las imágenes.
- Las insignias (badges) son imágenes generadas por shields.io a partir de la dirección.
- Las imágenes del README se enlazan con rutas relativas al repositorio (docs/capturas/portada.png), así se ven en GitHub sin subirlas a otro sitio.
- La licencia MIT permite que otros reutilicen el código siempre que citen al autor.

**Problemas y soluciones**
1. Las capturas no se veían en GitHub después de subir la rama docs/readme.
   Causa: los tres commits se hicieron en main en lugar de en docs/readme, así que la rama se subió vacía.
   Solución: cambiar a la rama (git checkout docs/readme), traer los commits con git merge main, subirlos con git push y fusionar el Pull Request. Después, git pull en main.
   Aprendido: después de git checkout -b, comprobar con git branch que el asterisco está en la rama nueva antes de hacer commits.
