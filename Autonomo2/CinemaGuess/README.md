# CinemaGuess - ¿Cuánto sabes de cine?

**Universidad Internacional del Ecuador (UIDE)**  
Ingeniería de Software — Principios de Software Distribuido  
Trabajo Autónomo 2 — 2026  
**Autor:** Juan Carlos Zhicay Pérez

## 1. Descripción y objetivo

CinemaGuess es un videojuego distribuido en Java que permite identificar personajes cinematográficos mediante imágenes y pistas. Implementa dos versiones independientes de una arquitectura cliente-servidor, una sobre TCP y otra sobre UDP, para estudiar sus diferencias de transporte y confiabilidad.

El jugador dispone de 60 segundos para acertar tres personajes. Existen cinco personajes y cuatro pistas por personaje. Cada acierto otorga hasta 100 puntos; los intentos incorrectos reducen en 25 puntos la recompensa del personaje, con un mínimo de 10 puntos por acierto. La victoria depende de alcanzar tres aciertos, no necesariamente 300 puntos. Se admiten nombres y alias sin distinguir mayúsculas ni tildes.

## 2. Checklist de requisitos

- [x] Código fuente TCP y UDP en módulos independientes.
- [x] Interfaz gráfica Java Swing y clientes por consola.
- [x] Comunicación cliente-servidor mediante JSON.
- [x] Imágenes de personajes, victoria y derrota.
- [x] Temporizador, pistas, validación, puntuaciones y reinicio.
- [x] Marcador persistente y consulta de los diez mejores resultados.
- [x] Transferencia de imágenes Base64.
- [x] Fragmentación, reconstrucción y retransmisión UDP.
- [x] Control de solicitudes duplicadas UDP.
- [x] Configuración y compilación Gradle.
- [x] Pruebas funcionales locales TCP y UDP.
- [x] Diagrama UML integrado en la documentación.
- [x] Documentación del protocolo JSON y ejemplos de errores.
- [x] Publicación del código en GitHub.
- [ ] Video demostrativo y enlace de entrega.

## 3. Tecnologías

Java JDK 17, Gradle 8.14.3, Java Swing, Java Sockets, org.json, UTF-8, Base64, Git y GitHub. Entorno de desarrollo: Windows 11 y Visual Studio Code.

## 4. Arquitectura y UML

El cliente presenta la interfaz, envía solicitudes y procesa respuestas. El servidor administra sesiones, personajes, pistas, temporizador, puntuaciones y resultados. TCP utiliza el puerto 8080; UDP utiliza el puerto 8081.

![Diagrama UML de CinemaGuess](docs/uml_cinemaguess.png)

*Figura 1. Diagrama principal de clases; representación resumida de los componentes.*

Los paquetes `cinemaguess.tcp` y `cinemaguess.udp` contienen sus propias clases; no existe un paquete común ni clases independientes denominadas ClientTCP o ServerUDP. El diagrama resume la arquitectura y no pretende enumerar todos los miembros privados.

| Clase | Responsabilidad |
|---|---|
| GameWindow | Interfaz gráfica; hereda de JFrame |
| Client | Comunicación e interacción por consola; en UDP implementa AutoCloseable |
| Server | Procesamiento de solicitudes y administración de sesiones |
| GameSession | Estado, temporizador, pistas y puntuaciones |
| CharacterRepository | Catálogo de personajes |
| MovieCharacter | Nombre, película, imagen, pistas y alias; validación mediante matches |
| ImageUtils | Codificación y decodificación Base64 |
| Leaderboard | Persistencia y consulta de puntuaciones |
| UdpProtocol | Fragmentación y reconstrucción de datagramas; exclusivo de UDP |

## 5. Estructura del proyecto

```text
CinemaGuess/
├── tcp/
│   ├── src/main/java/cinemaguess/tcp/
│   └── build.gradle
├── udp/
│   ├── src/main/java/cinemaguess/udp/
│   └── build.gradle
├── img/
│   ├── personajes/
│   ├── victoria.png
│   └── derrota.png
├── data/leaderboard.json
├── docs/
│   ├── ARQUITECTURA.md
│   └── uml_cinemaguess.png
├── build.gradle
├── settings.gradle
├── .gitignore
└── README.md
```

## 6. Compilación y ejecución

Requisitos: JDK 17, Gradle 8.14.3, entorno gráfico Java Swing, puertos disponibles y acceso a Internet para descargar las dependencias iniciales. Desde la raíz de CinemaGuess:

```powershell
java -version
gradle -v
gradle clean build
```

Resultado esperado: `BUILD SUCCESSFUL`.

### TCP

Primera terminal (servidor):

```powershell
gradle :tcp:runServer -q --console=plain
```

Segunda terminal (cliente gráfico):

```powershell
gradle :tcp:runGUI -q --console=plain
```

Alternativa por consola:

```powershell
gradle :tcp:runClient -q --console=plain
```

### UDP

Primera terminal (servidor):

```powershell
gradle :udp:runServer -q --console=plain
```

Segunda terminal (cliente gráfico):

```powershell
gradle :udp:runGUI -q --console=plain
```

Alternativa por consola:

```powershell
gradle :udp:runClient -q --console=plain
```

Iniciar primero el servidor correspondiente. Las pruebas realizadas utilizaron localhost.

## 7. Protocolo JSON

TCP intercambia objetos JSON en UTF-8 delimitados por saltos de línea. UDP serializa los objetos en UTF-8 y los transporta mediante fragmentos con una cabecera binaria personalizada. El campo `type` identifica la operación. UDP añade `requestId` a las solicitudes y devuelve `requestType` y el identificador cuando corresponde.

### 7.1. Solicitudes

| type | Campos adicionales | Función |
|---|---|---|
| hello | Ninguno | Saludo inicial |
| start | player (String) | Iniciar partida |
| guess | answer (String) | Validar respuesta |
| more | Ninguno | Solicitar pista adicional |
| next | Ninguno | Cambiar personaje |
| status | Ninguno | Consultar estado y tiempo restante |
| leaderboard | Ninguno | Consultar marcador |
| restart | Ninguno | Reiniciar partida finalizada |
| quit | Ninguno | Finalizar interacción |

Ejemplos de solicitudes TCP (cada línea es un mensaje independiente):

```json
{"type":"hello"}
{"type":"start","player":"Juan Carlos"}
{"type":"guess","answer":"Harry Potter"}
{"type":"more"}
{"type":"next"}
{"type":"status"}
{"type":"leaderboard"}
{"type":"restart"}
{"type":"quit"}
```

Ejemplo UDP:

```json
{"type":"more","requestId":"550e8400-e29b-41d4-a716-446655440000"}
```

### 7.2. Tipos de respuesta

| type | Campos específicos | Descripción |
|---|---|---|
| welcome | message, leaderboard | Bienvenida y marcador |
| success | message | Confirmación del saludo TCP |
| game | Estado común, clue, clueNumber, totalClues; imageBase64 cuando corresponde | Partida activa |
| result | Estado común, won, message, continueQuestion; imagen y marcador cuando corresponde | Partida finalizada |
| leaderboard | entries | Diez mejores resultados |
| error | message | Error de aplicación |
| bye | message | Despedida |

### 7.3. Campos de respuesta

| Campo | Tipo JSON | Significado |
|---|---|---|
| type | String | Tipo de respuesta |
| player | String | Jugador |
| score | Integer | Puntuación acumulada |
| correctAnswers | Integer | Número de aciertos |
| target | Integer | Objetivo de tres aciertos |
| remainingTime | Integer | Segundos restantes |
| attempts | Integer | Intentos del personaje |
| finished | Boolean | Partida finalizada |
| clue | String | Pista actual |
| clueNumber | Integer | Número de pista |
| totalClues | Integer | Total de pistas |
| imageBase64 | String | Imagen codificada |
| correct | Boolean | Resultado de la respuesta |
| earnedPoints | Integer | Puntos obtenidos por acierto |
| won | Boolean | Victoria o derrota |
| message | String | Información o error |
| continueQuestion | String | Pregunta para volver a jugar |
| leaderboard | Array | Marcador incluido en bienvenida o resultado |
| entries | Array | Resultados de consulta leaderboard |
| requestId | String | Identificador UDP |
| requestType | String | Operación UDP procesada |

Los campos comunes de estado son player, score, correctAnswers, target, remainingTime, attempts y finished. Los demás dependen de la operación. El campo interno imagePath se elimina antes de transmitir la respuesta. Los ejemplos siguientes emplean valores de muestra y, cuando se indica, extractos de respuestas; la imagen Base64 se abrevia.

### 7.4. Ejemplos de respuestas

Bienvenida automática TCP, con marcador vacío:

```json
{"type":"welcome","message":"Bienvenido a CinemaGuess","leaderboard":[]}
```

Bienvenida UDP:

```json
{"type":"welcome","message":"Bienvenido a CinemaGuess UDP","leaderboard":[],"requestType":"hello","requestId":"550e8400-e29b-41d4-a716-446655440000"}
```

Inicio de partida (estado de ejemplo):

```json
{
  "type":"game", "player":"Juan Carlos", "score":0,
  "correctAnswers":0, "target":3, "remainingTime":60,
  "attempts":0, "finished":false, "clue":"Expecto Patronum!",
  "clueNumber":1, "totalClues":4, "imageBase64":"iVBORw0KGgo..."
}
```

Respuesta correcta (extracto):

```json
{"type":"game","correct":true,"earnedPoints":100,"score":100,"correctAnswers":1,"message":"Respuesta correcta!"}
```

Respuesta incorrecta (extracto):

```json
{"type":"game","correct":false,"attempts":1,"score":0}
```

Pista adicional (extracto):

```json
{"type":"game","clueNumber":2,"totalClues":4,"message":"Nueva pista"}
```

Cambio de personaje (extracto):

```json
{"type":"game","clueNumber":1,"message":"Nuevo personaje"}
```

La consulta status devuelve el estado actual; restart devuelve el estado de la nueva partida si la anterior finalizó. En UDP las consultas de estado activo evitan retransmitir innecesariamente la imagen.

Victoria y derrota (extractos):

```json
{"type":"result","score":300,"correctAnswers":3,"target":3,"remainingTime":29,"finished":true,"won":true}
```

```json
{"type":"result","score":200,"correctAnswers":2,"target":3,"remainingTime":0,"finished":true,"won":false}
```

Consulta de marcador:

```json
{"type":"leaderboard","entries":[{"player":"Juan Carlos","score":300,"won":true,"date":"2026-12-13 10:00:00","position":1}]}
```

Despedida:

```json
{"type":"bye","message":"Hasta pronto"}
```

### 7.5. Mensajes de error

| Situación | message |
|---|---|
| Nombre vacío | Debes ingresar un nombre |
| Partida activa | Ya existe una partida activa |
| Operación sin partida iniciada | Primero inicia una partida |
| Consulta de estado sin partida | No existe una partida |
| Reinicio durante partida activa | La partida sigue activa |
| Operación desconocida | Comando no reconocido: unknown |
| JSON inválido o incompleto (TCP) | Mensaje JSON invalido o incompleto |
| Error de almacenamiento TCP | No se pudo guardar la puntuacion |
| Error de procesamiento UDP | Error al procesar datos |
| Error interno UDP | Error interno del servidor |

Solicitud TCP sin partida:

```json
{"type":"more"}
```

Respuesta:

```json
{"type":"error","message":"Primero inicia una partida"}
```

Ejemplo UDP equivalente:

```json
{"type":"error","message":"Primero inicia una partida","requestType":"more","requestId":"550e8400-e29b-41d4-a716-446655440000"}
```

Un tiempo de espera agotado UDP es una condición detectada por el cliente, no necesariamente un mensaje JSON recibido del servidor. Los datagramas inválidos pueden descartarse durante la reconstrucción.

## 8. Confiabilidad UDP

Cada fragmento contiene hasta 1200 bytes de datos y una cabecera de 16 bytes:

| Campo | Tamaño |
|---|---|
| MAGIC (0x43475544) | 4 bytes |
| Identificador de mensaje | 4 bytes |
| Índice del fragmento | 4 bytes |
| Total de fragmentos | 4 bytes |

El receptor agrupa fragmentos por dirección IP, puerto e identificador de mensaje, ignora duplicados y reconstruye en orden. El máximo es 2048 fragmentos por mensaje y 64 reconstrucciones simultáneas; las reconstrucciones incompletas expiran después de 5000 ms, comprobados durante la recepción. Se aplica una pausa de 2 ms entre envíos de fragmentos en mensajes múltiples.

El cliente realiza hasta tres intentos de comunicación ante ausencia de respuesta. El UUID requestId permite reconocer solicitudes repetidas. El servidor conserva hasta 16 respuestas por sesión UDP y administra sesiones por IP y puerto, con expiración tras 30 minutos de inactividad comprobada al recibir solicitudes. La caché reduce la duplicación de operaciones, pero no garantiza entrega en todas las condiciones de red.

## 9. Imágenes y persistencia

ImageUtils codifica las imágenes en Base64 para incorporarlas a JSON y las decodifica para mostrarlas en Swing. Base64 aumenta aproximadamente un tercio el tamaño binario original. Leaderboard guarda los resultados en `data/leaderboard.json`, ordenados por puntuación; devuelve los diez mejores con posición. El resultado se registra una sola vez por partida.

## 10. Comparación TCP y UDP

| Característica | TCP | UDP |
|---|---|---|
| Conexión | Orientado a conexión | Sin conexión permanente |
| Unidad de transporte | Flujo de bytes | Datagrama |
| Entrega y orden nativos | Sí, mientras funciona la conexión | No garantizados |
| Retransmisión nativa | Sí | No |
| Puerto | 8080 | 8081 |
| Control de aplicación | Delimitación JSON | Fragmentación, caché y retransmisión |

## 11. Pruebas y resultados

Se realizaron pruebas locales de compilación, comunicación TCP y UDP, transferencia Base64, pistas, respuestas correctas e incorrectas, cambio de personaje, victoria, derrota, reinicio y persistencia. También se simuló la pérdida de una respuesta UDP: el cliente detectó el timeout, repitió la solicitud y recuperó la segunda pista sin duplicar su avance. Se restauró el código normal tras la prueba.

La comparación es funcional y conceptual; no se realizaron mediciones estadísticas de rendimiento ni pruebas entre equipos remotos.

## 12. Documentación y video

- [Arquitectura técnica](docs/ARQUITECTURA.md)
- [Diagrama UML](docs/uml_cinemaguess.png)
- Video demostrativo: pendiente de publicación.

## 13. Conclusiones

CinemaGuess permite estudiar los fundamentos de los sistemas distribuidos mediante una misma aplicación sobre TCP y UDP. TCP simplifica la entrega ordenada y confiable; UDP requiere mecanismos adicionales de aplicación. JSON y Base64 facilitan el intercambio de información e imágenes, mientras que Gradle y Git permiten organizar la compilación y el control de versiones.

## 14. Referencias

- [Java 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/)
- [Java Networking](https://docs.oracle.com/javase/tutorial/networking/)
- [Java Swing](https://docs.oracle.com/javase/tutorial/uiswing/)
- [Gradle 8.14.3](https://docs.gradle.org/8.14.3/userguide/userguide.html)
- [RFC 9293 — TCP](https://www.rfc-editor.org/rfc/rfc9293)
- [RFC 768 — UDP](https://www.rfc-editor.org/rfc/rfc768)
- [RFC 8259 — JSON](https://www.rfc-editor.org/rfc/rfc8259)
- [RFC 4648 — Base64](https://www.rfc-editor.org/rfc/rfc4648)

---
Proyecto desarrollado con fines académicos. Los personajes e imágenes cinematográficas pertenecen a sus respectivos titulares de derechos.


## Video demostrativo

En el siguiente video se presenta la ejecucion y el funcionamiento
del videojuego CinemaGuess mediante los protocolos TCP y UDP,
utilizando la interfaz grafica Java Swing.

[Ver video demostrativo en Google Drive](https://drive.google.com/file/d/17xtTYqSfzs6yuSRfySGXXoJk8uRfd8xe/view?usp=sharing)

El video muestra el inicio de los servidores, la conexion de los
clientes y el funcionamiento del videojuego.

