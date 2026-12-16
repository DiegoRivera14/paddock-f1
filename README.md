<h1 align="center">Paddock</h1>

<p align="center">Web de consulta de la Fórmula 1: carrera del fin de semana, pilotos, escuderías, clasificaciones y calendario de circuitos de la temporada 2025.</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-25-orange" alt="Java 25">
  <img src="https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F" alt="Spring Boot 4.1">
  <img src="https://img.shields.io/badge/Thymeleaf-HTML%20y%20CSS-005F0F" alt="Thymeleaf con HTML y CSS">
  <img src="https://img.shields.io/badge/Base%20de%20datos-H2-1E4D8C" alt="Base de datos H2">
  <img src="https://img.shields.io/badge/Estado-entrega%20final-brightgreen" alt="Estado: entrega final">
  <img src="https://img.shields.io/badge/Licencia-MIT-blue" alt="Licencia MIT">
</p>

<p align="center">
  <img src="docs/capturas/portada.png" alt="Portada de Paddock con la carrera del fin de semana, la cuenta atrás en una placa amarilla y el horario de las sesiones" width="800">
</p>

Proyecto de Fin de Ciclo (PFC) del Ciclo de Grado Superior en Desarrollo de Aplicaciones Web, CPR A Coruña Afundación, curso 2026/2027.

> Proyecto educativo no oficial. No está afiliado a la Fórmula 1 ni a ninguna escudería. No usa logotipos ni fotografías con derechos de autor.

## Índice

- [Descripción](#descripción)
- [Estado del proyecto](#estado-del-proyecto)
- [Funcionalidades](#funcionalidades)
- [Capturas](#capturas)
- [Acceso al proyecto](#acceso-al-proyecto)
- [Tecnologías utilizadas](#tecnologías-utilizadas)
- [Fuente de datos](#fuente-de-datos)
- [Estructura del código](#estructura-del-código)
- [Flujo de trabajo](#flujo-de-trabajo)
- [Agradecimientos](#agradecimientos)
- [Autor](#autor)
- [Licencia](#licencia)

## Descripción

Los aficionados a la F1 suelen consultar varias webs para saber cuándo es la próxima sesión, cómo va el campeonato o qué ha hecho un piloto durante el año. Paddock reúne esa información en un único sitio, con un diseño propio y sin JavaScript en el navegador: todas las páginas se generan en el servidor.

La aplicación descarga los datos de la temporada 2025 desde una API pública, los guarda en su propia base de datos y calcula a partir de ellos las clasificaciones, los podios y las estadísticas de cada piloto y escudería.

## Estado del proyecto

Entrega final: 16 de diciembre de 2026. Entrega parcial: 6 de diciembre de 2026.

| Módulo | Rama | Estado |
|---|---|---|
| Proyecto base Spring Boot | `main` | Hecho |
| Modelo de datos | `feature/modelo-datos` | Hecho |
| Importador de datos de F1 | `feature/importador-f1` | Hecho |
| Feed principal | `feature/feed-principal` | Hecho |
| Pilotos | `feature/pilotos` | Hecho |
| Escuderías | `feature/escuderias` | Hecho |
| Clasificaciones | `feature/clasificaciones` | Hecho |
| Calendario y circuitos | `feature/circuitos` | Hecho |
| API REST | `feature/api-rest` | Hecho |
| Circuito interactivo (simulación) | `feature/circuito-interactivo` | Extra |
| Login y favoritos | `feature/login-favoritos` | Extra |

## Funcionalidades

- **Portada:** la carrera del fin de semana con la cuenta atrás, el horario de las sesiones, el podio del último Gran Premio, los cinco primeros del campeonato y una lista de noticias.
- **Pilotos:** listado de todos los pilotos ordenado por el campeonato y una ficha de cada uno con sus puntos, victorias, podios, poles y resultados carrera a carrera.
- **Escuderías:** listado ordenado por el campeonato de constructores y el detalle de cada equipo, con todos los pilotos que corrieron con él y sus puntos en cada carrera.
- **Clasificación:** clasificaciones completas de pilotos y de constructores, en dos pestañas.
- **Calendario:** todas las carreras de la temporada con su ganador y una página por circuito con su ubicación, enlace al mapa, el podio, la pole y la vuelta rápida.
- **API REST:** los mismos datos en JSON bajo `/api`: `/api/pilotos`, `/api/escuderias` y `/api/clasificacion` (con `?tipo=constructores` para la de constructores).
- **Importación automática:** al arrancar por primera vez, la aplicación descarga la temporada completa y la guarda en la base de datos.
- **Diseño adaptable:** las páginas se ajustan a móviles y ordenadores solo con CSS.

## Capturas

| Portada: podio y top 5 | Calendario |
|---|---|
| <img src="docs/capturas/podio-top5.png" alt="Portada con el podio del último Gran Premio y los cinco primeros del campeonato" width="400"> | <img src="docs/capturas/calendario.png" alt="Calendario de la temporada con la fecha, el circuito y el ganador de cada carrera" width="400"> |

| Pilotos | Ficha de piloto |
|---|---|
| <img src="docs/capturas/pilotos.png" alt="Listado de pilotos en tarjetas con su número, nombre, escudería y puntos" width="400"> | <img src="docs/capturas/piloto.png" alt="Ficha de un piloto con sus cifras de la temporada y la tabla de resultados" width="400"> |

| Escuderías | Detalle de escudería |
|---|---|
| <img src="docs/capturas/escuderias.png" alt="Listado de escuderías ordenado por el campeonato de constructores" width="400"> | <img src="docs/capturas/escuderia.png" alt="Detalle de una escudería con su posición, sus cifras, sus pilotos y los puntos carrera a carrera" width="400"> |

| Clasificación de pilotos | Clasificación de constructores |
|---|---|
| <img src="docs/capturas/clasificacion-pilotos.png" alt="Tabla de la clasificación de pilotos con su escudería, victorias, podios y puntos" width="400"> | <img src="docs/capturas/clasificacion-constructores.png" alt="Tabla de la clasificación de constructores con sus victorias, podios y puntos" width="400"> |

## Acceso al proyecto

### Requisitos

- JDK 25 (el proyecto compila con `java.version` 25, definido en `pom.xml`)
- Git
- Conexión a internet la primera vez que se arranca, para importar los datos
- No hace falta instalar Maven: el proyecto incluye el wrapper `mvnw`.

### Cómo ejecutarlo

```
git clone https://github.com/DiegoRivera14/paddock-f1.git
cd paddock-f1
.\mvnw.cmd spring-boot:run      # Windows
./mvnw spring-boot:run          # Linux / macOS
```

La aplicación queda disponible en `http://localhost:8080`. La primera vez tarda un poco más, mientras importa la temporada.

## Tecnologías utilizadas

- Java 25
- Spring Boot 4.1 (Spring Web MVC, Spring Data JPA, Thymeleaf, Validation y Spring Security)
- H2 (base de datos en archivo)
- HTML y CSS, sin JavaScript
- Maven
- Git y GitHub

## Fuente de datos

Los datos deportivos proceden de la API pública [Jolpica-F1](https://github.com/jolpica/jolpica-f1), sucesora de Ergast. La aplicación los descarga una vez, los guarda en su propia base de datos y trabaja con esa copia, para que las páginas carguen rápido y no dependan de la API en cada visita.

## Estructura del código

```
src/main/java/com/diegorivera/paddock/
  config/       Seguridad y datos iniciales
  controller/   Controladores web y de la API REST
  importador/   Cliente de la API e importación de la temporada
  model/        Entidades JPA
  repository/   Acceso a datos (Spring Data)
  service/      Lógica de negocio
src/main/resources/
  templates/    Plantillas Thymeleaf (HTML)
  static/css/   Hoja de estilos
```

## Flujo de trabajo

Cada funcionalidad se desarrolla en una rama propia que sale de `main`, con commits pequeños y mensajes siguiendo esta convención:

- `feat:` nueva funcionalidad
- `fix:` corrección de errores
- `docs:` documentación
- `style:` estilos CSS
- `chore:` configuración y tareas de mantenimiento

Las ramas se integran en `main` mediante Pull Request. El día a día del desarrollo está en [DIARIO.md](DIARIO.md).

## Agradecimientos

- [Jolpica-F1](https://github.com/jolpica/jolpica-f1), por mantener la API pública de datos de la Fórmula 1.

## Autor

**Diego Rivera** · [GitHub](https://github.com/DiegoRivera14)

## Licencia

Este proyecto se distribuye bajo la licencia MIT. Consulta el archivo [LICENSE](LICENSE).
