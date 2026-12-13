\# CinemaGuess - ¿Cuánto sabes de cine?



\## Información académica



\- \*\*Universidad:\*\* Universidad Internacional del Ecuador (UIDE).

\- \*\*Carrera:\*\* Ingeniería de Software.

\- \*\*Estudiante:\*\* Juan Carlos Zhicay Pérez.

\- \*\*Asignatura:\*\* Principios de Software Distribuido.

\- \*\*Actividad:\*\* Trabajo Autónomo 2.

\- \*\*Año:\*\* 2026.



\---



\## 1. Descripción del proyecto



CinemaGuess es un videojuego distribuido desarrollado en Java bajo una arquitectura cliente-servidor, utilizando los protocolos de comunicación TCP y UDP.



El objetivo del juego consiste en identificar personajes cinematográficos mediante imágenes y pistas dentro de un tiempo determinado.



El jugador dispone de 60 segundos para identificar correctamente tres personajes cinematográficos. Cada respuesta correcta proporciona 100 puntos, permitiendo alcanzar una puntuación de 300 puntos para obtener la victoria.



El proyecto permite analizar las diferencias entre TCP y UDP mediante la implementación de una misma aplicación distribuida, incorporando mecanismos de comunicación, serialización de información, transferencia de imágenes, manejo de sesiones y persistencia de puntuaciones.



\## 2. Objetivos



\### 2.1. Objetivo general



Desarrollar una aplicación distribuida que permita implementar, evaluar y comparar los protocolos TCP y UDP mediante un videojuego interactivo con comunicación cliente-servidor.



\### 2.2. Objetivos específicos



\- Implementar una arquitectura cliente-servidor mediante Java Sockets.

\- Desarrollar una interfaz gráfica utilizando Java Swing.

\- Implementar la comunicación mediante mensajes JSON.

\- Transferir imágenes utilizando codificación Base64.

\- Implementar mecanismos de fragmentación y reconstrucción UDP.

\- Incorporar mecanismos de retransmisión ante pérdidas de respuestas.

\- Almacenar las puntuaciones mediante archivos JSON.

\- Realizar pruebas funcionales de ambos protocolos.

\- Documentar y publicar el proyecto mediante GitHub.



\## 3. Tecnologías utilizadas



| Tecnología | Aplicación |

|---|---|

| Java JDK 17 | Lenguaje de programación |

| Gradle 8.14.3 | Compilación y gestión de dependencias |

| Java Swing | Interfaz gráfica |

| Java Sockets | Comunicación cliente-servidor |

| TCP/IP | Comunicación orientada a conexión |

| UDP/IP | Comunicación mediante datagramas |

| JSON | Intercambio y almacenamiento de información |

| Base64 | Codificación de imágenes |

| Git | Control de versiones |

| GitHub | Repositorio de código fuente |

| Visual Studio Code | Entorno de desarrollo |

| Windows 11 | Sistema operativo de desarrollo |



\## 4. Características del videojuego



\- Registro del nombre del jugador.

\- Interfaz gráfica interactiva.

\- Temporizador de 60 segundos.

\- Selección de personajes cinematográficos.

\- Visualización de imágenes.

\- Sistema de cuatro pistas por personaje.

\- Validación de respuestas.

\- Sistema de puntuaciones.

\- Asignación de 100 puntos por respuesta correcta.

\- Objetivo de tres respuestas correctas.

\- Pantallas de victoria y derrota.

\- Reinicio de partidas.

\- Marcador persistente mediante JSON.

\- Comunicación mediante TCP y UDP.

\- Fragmentación y reconstrucción de mensajes UDP.

\- Retransmisión ante tiempos de espera agotados.

\- Control de solicitudes duplicadas.



\## 5. Checklist de requisitos cumplidos



\### Arquitectura y desarrollo



\- \[x] Desarrollo de una aplicación distribuida.

\- \[x] Implementación de arquitectura cliente-servidor.

\- \[x] Implementación del servidor TCP.

\- \[x] Implementación del cliente TCP.

\- \[x] Implementación del servidor UDP.

\- \[x] Implementación del cliente UDP.

\- \[x] Compilación mediante Gradle.

\- \[x] Separación del proyecto en módulos.



\### Funcionalidades del videojuego



\- \[x] Interfaz gráfica mediante Java Swing.

\- \[x] Registro del jugador.

\- \[x] Temporizador de 60 segundos.

\- \[x] Visualización de personajes cinematográficos.

\- \[x] Sistema de pistas.

\- \[x] Validación de respuestas.

\- \[x] Sistema de puntuaciones.

\- \[x] Pantalla de victoria.

\- \[x] Pantalla de derrota.

\- \[x] Reinicio de partidas.

\- \[x] Marcador de puntuaciones persistente.



\### Comunicación y confiabilidad



\- \[x] Intercambio de mensajes JSON.

\- \[x] Transferencia de imágenes mediante Base64.

\- \[x] Fragmentación de mensajes UDP.

\- \[x] Reconstrucción ordenada de fragmentos.

\- \[x] Control de fragmentos duplicados.

\- \[x] Identificación de solicitudes.

\- \[x] Retransmisión ante tiempos de espera agotados.

\- \[x] Control de solicitudes repetidas.

\- \[x] Simulación de pérdida de respuesta UDP.



\### Pruebas y documentación



\- \[x] Pruebas funcionales TCP.

\- \[x] Pruebas funcionales UDP.

\- \[x] Pruebas de victoria y derrota.

\- \[x] Pruebas de persistencia de puntuaciones.

\- \[x] Pruebas de recuperación de respuestas UDP.

\- \[x] Documentación README.md.

\- \[x] Instrucciones de compilación y ejecución.

\- \[x] Documentación de arquitectura.

\- \[x] Publicación del código fuente en GitHub.

\- \[ ] Incorporación y verificación final de la imagen UML.

\- \[ ] Validación de los ejemplos JSON contra el código fuente.

\- \[ ] Video demostrativo.



\## 6. Arquitectura del sistema



CinemaGuess utiliza una arquitectura cliente-servidor que permite separar la presentación gráfica, la comunicación de red, la lógica del videojuego y la persistencia de información.



\### 6.1. Cliente



El cliente proporciona la interfaz de usuario y permite:



\- Registrar el nombre del jugador.

\- Visualizar imágenes y pistas.

\- Enviar respuestas al servidor.

\- Solicitar pistas adicionales.

\- Solicitar nuevos personajes.

\- Visualizar el temporizador.

\- Consultar puntuaciones.

\- Reiniciar partidas.



\### 6.2. Servidor



El servidor administra:



\- Las solicitudes recibidas.

\- Las sesiones de juego.

\- La selección de personajes.

\- La validación de respuestas.

\- El estado de las partidas.

\- Las puntuaciones.

\- La preparación de imágenes.

\- La persistencia de resultados.



\### 6.3. Comunicación TCP



&#x20;   Cliente Java Swing

&#x20;           |

&#x20;      JSON / TCP

&#x20;           |

&#x20;     Servidor TCP

&#x20;      Puerto 8080



TCP proporciona una comunicación orientada a conexión, con mecanismos nativos de entrega confiable y ordenada de datos.



\### 6.4. Comunicación UDP



&#x20;   Cliente Java Swing

&#x20;           |

&#x20;      JSON / UDP

&#x20;           |

&#x20;     Servidor UDP

&#x20;      Puerto 8081



UDP permite la comunicación mediante datagramas sin establecer una conexión permanente.



Para mejorar la confiabilidad, la aplicación implementa mecanismos adicionales de fragmentación, reconstrucción, identificación de solicitudes y retransmisión.



\## 7. Diagrama UML de clases



El siguiente diagrama representa la arquitectura general del proyecto CinemaGuess, identificando los componentes principales del cliente, servidor, lógica del videojuego, comunicación TCP y UDP, gestión de personajes y persistencia de puntuaciones.



!\[Diagrama UML de CinemaGuess](docs/uml\_cinemaguess.png)



\*Figura 1. Diagrama UML principal de la solución CinemaGuess.\*



El diagrama constituye una representación conceptual de la solución. Las implementaciones TCP y UDP se encuentran separadas en sus respectivos paquetes Java.



\### 7.1. Descripción de las clases principales



| Clase | Responsabilidad |

|---|---|

| GameWindow | Administración de la interfaz gráfica Java Swing |

| Client | Comunicación e interacción mediante consola |

| Server | Recepción y procesamiento de solicitudes |

| GameSession | Administración del estado de la partida |

| MovieCharacter | Representación de personajes cinematográficos |

| CharacterRepository | Administración del conjunto de personajes |

| ImageUtils | Procesamiento y codificación de imágenes |

| Leaderboard | Administración y persistencia de puntuaciones |

| UdpProtocol | Fragmentación y reconstrucción de mensajes UDP |



Las clases se encuentran organizadas en los módulos TCP y UDP. La clase UdpProtocol pertenece específicamente a la implementación UDP.



\## 8. Estructura del proyecto



&#x20;   CinemaGuess/

&#x20;   |

&#x20;   |-- data/

&#x20;   |   |-- leaderboard.json

&#x20;   |

&#x20;   |-- docs/

&#x20;   |   |-- ARQUITECTURA.md

&#x20;   |   |-- uml\_cinemaguess.png

&#x20;   |

&#x20;   |-- img/

&#x20;   |   |-- personajes/

&#x20;   |   |   |-- harry.png

&#x20;   |   |   |-- ironman.png

&#x20;   |   |   |-- jack.png

&#x20;   |   |   |-- shrek.png

&#x20;   |   |   |-- vader.png

&#x20;   |   |-- victoria.png

&#x20;   |   |-- derrota.png

&#x20;   |

&#x20;   |-- tcp/

&#x20;   |   |-- src/main/java/cinemaguess/tcp/

&#x20;   |   |   |-- CharacterRepository.java

&#x20;   |   |   |-- Client.java

&#x20;   |   |   |-- GameSession.java

&#x20;   |   |   |-- GameWindow.java

&#x20;   |   |   |-- ImageUtils.java

&#x20;   |   |   |-- Leaderboard.java

&#x20;   |   |   |-- MovieCharacter.java

&#x20;   |   |   |-- Server.java

&#x20;   |   |-- build.gradle

&#x20;   |

&#x20;   |-- udp/

&#x20;   |   |-- src/main/java/cinemaguess/udp/

&#x20;   |   |   |-- CharacterRepository.java

&#x20;   |   |   |-- Client.java

&#x20;   |   |   |-- GameSession.java

&#x20;   |   |   |-- GameWindow.java

&#x20;   |   |   |-- ImageUtils.java

&#x20;   |   |   |-- Leaderboard.java

&#x20;   |   |   |-- MovieCharacter.java

&#x20;   |   |   |-- Server.java

&#x20;   |   |   |-- UdpProtocol.java

&#x20;   |   |-- build.gradle

&#x20;   |

&#x20;   |-- build.gradle

&#x20;   |-- settings.gradle

&#x20;   |-- .gitignore

&#x20;   |-- README.md



\## 9. Requisitos de ejecución



\- Java JDK 17.

\- Gradle 8.14.3.

\- Sistema operativo compatible con Java.

\- Entorno gráfico compatible con Java Swing.

\- Puerto TCP 8080 disponible.

\- Puerto UDP 8081 disponible.

\- Conexión a Internet para descargar las dependencias iniciales.



\### 9.1. Verificación de Java



```powershell

java -version

```



\### 9.2. Verificación de Gradle



```powershell

gradle -v

```



\## 10. Obtención del código fuente



El proyecto se encuentra disponible en el repositorio académico de GitHub.



Repositorio:



https://github.com/juzhicaype/uide\_principios\_sw\_distribuido\_0107140287



Para clonar el repositorio, utilizando una cuenta con acceso:



```powershell

git clone https://github.com/juzhicaype/uide\_principios\_sw\_distribuido\_0107140287.git

```



Ingresar a la carpeta del proyecto:



```powershell

cd uide\_principios\_sw\_distribuido\_0107140287

cd Autonomo2/CinemaGuess

```



\## 11. Compilación del proyecto



Desde la carpeta principal de CinemaGuess ejecutar:



```powershell

gradle clean build

```



Este comando elimina los archivos de compilaciones anteriores, descarga las dependencias necesarias y compila los módulos TCP y UDP.



El resultado esperado es:



```text

BUILD SUCCESSFUL

```



\## 12. Ejecución del módulo TCP



Abrir dos terminales en la carpeta principal del proyecto.



\### 12.1. Servidor TCP



En la primera terminal ejecutar:



```powershell

gradle :tcp:runServer -q --console=plain

```



El servidor utiliza el puerto TCP 8080.



\### 12.2. Cliente TCP con interfaz gráfica



En la segunda terminal ejecutar:



```powershell

gradle :tcp:runGUI -q --console=plain

```



Se abrirá la interfaz gráfica del videojuego CinemaGuess.



\### 12.3. Cliente TCP por consola



Como alternativa a la interfaz gráfica, ejecutar:



```powershell

gradle :tcp:runClient -q --console=plain

```



\## 13. Ejecución del módulo UDP



Abrir dos terminales en la carpeta principal del proyecto.



\### 13.1. Servidor UDP



En la primera terminal ejecutar:



```powershell

gradle :udp:runServer -q --console=plain

```



El servidor utiliza el puerto UDP 8081.



\### 13.2. Cliente UDP con interfaz gráfica



En la segunda terminal ejecutar:



```powershell

gradle :udp:runGUI -q --console=plain

```



\### 13.3. Cliente UDP por consola



Como alternativa a la interfaz gráfica, ejecutar:



```powershell

gradle :udp:runClient -q --console=plain

```



\## 14. Funcionamiento del videojuego



El funcionamiento general de CinemaGuess comprende las siguientes etapas:



1\. El jugador inicia la aplicación.

2\. Registra su nombre.

3\. El cliente envía una solicitud al servidor.

4\. El servidor inicializa la sesión de juego.

5\. Se selecciona un personaje cinematográfico.

6\. Se envía la imagen codificada mediante Base64.

7\. El cliente presenta la imagen y la pista inicial.

8\. El jugador ingresa una respuesta.

9\. El servidor valida la respuesta.

10\. Se actualiza el estado de la partida.

11\. El jugador puede solicitar pistas adicionales.

12\. Cada respuesta correcta proporciona 100 puntos.

13\. Al alcanzar tres aciertos se obtiene la victoria.

14\. Si se agota el tiempo sin alcanzar el objetivo, se produce la derrota.

15\. El resultado se almacena en el marcador.

16\. El jugador puede iniciar una nueva partida.



\## 15. Protocolo de comunicación JSON



CinemaGuess utiliza JSON (JavaScript Object Notation) como formato de intercambio de información entre el cliente y el servidor.



JSON permite representar solicitudes, respuestas, estados del videojuego, imágenes codificadas y puntuaciones mediante una estructura independiente del protocolo de transporte utilizado.



Tanto TCP como UDP utilizan mensajes JSON para representar la información intercambiada.



\### 15.1. Tipos de mensajes



| Tipo | Dirección | Descripción |

|---|---|---|

| hello | Cliente a servidor | Comunicación inicial |

| start | Cliente a servidor | Inicio de una partida |

| guess | Cliente a servidor | Envío de una respuesta |

| more | Cliente a servidor | Solicitud de una pista adicional |

| next | Cliente a servidor | Solicitud de otro personaje |

| restart | Cliente a servidor | Reinicio de la partida |

| leaderboard | Cliente a servidor | Consulta de puntuaciones |

| quit | Cliente a servidor | Finalización de la interacción |



El servidor devuelve información asociada al resultado de cada solicitud y al estado correspondiente del videojuego.



\### 15.2. Información incluida en los mensajes



La siguiente tabla describe los campos conceptuales del protocolo.



Los nombres de campos y estructuras de los ejemplos de esta sección son ilustrativos y deben contrastarse con la implementación de las clases Server, Client y GameSession.



| Campo ilustrativo | Tipo | Descripción |

|---|---|---|

| type | String | Identifica el tipo de solicitud |

| requestId | String | Identificador único de una solicitud UDP |

| player | String | Nombre del jugador |

| answer | String | Respuesta ingresada |

| success | Boolean | Resultado de una operación |

| correct | Boolean | Indica si la respuesta es correcta |

| score | Integer | Puntuación acumulada |

| correctCount | Integer | Cantidad de respuestas correctas |

| timeLeft | Integer | Tiempo restante |

| hint | String | Pista del personaje |

| hintIndex | Integer | Número de pista presentada |

| image | String | Imagen codificada mediante Base64 |

| finished | Boolean | Indica si la partida ha finalizado |

| won | Boolean | Indica si el jugador obtuvo la victoria |

| message | String | Mensaje informativo o de error |

| leaderboard | Array | Colección de puntuaciones |



\### 15.3. Ejemplo ilustrativo: comunicación inicial



Solicitud:



```json

{

&#x20; "type": "hello"

}

```



Respuesta conceptual:



```json

{

&#x20; "success": true,

&#x20; "message": "Bienvenido a CinemaGuess"

}

```



\### 15.4. Ejemplo ilustrativo: inicio de partida



Solicitud:



```json

{

&#x20; "type": "start",

&#x20; "player": "Juan Carlos"

}

```



Respuesta conceptual:



```json

{

&#x20; "success": true,

&#x20; "player": "Juan Carlos",

&#x20; "score": 0,

&#x20; "correctCount": 0,

&#x20; "timeLeft": 60,

&#x20; "hintIndex": 1,

&#x20; "hint": "Personaje de una saga cinematografica",

&#x20; "image": "BASE64\_IMAGE\_DATA",

&#x20; "finished": false,

&#x20; "won": false

}

```



El valor BASE64\_IMAGE\_DATA representa de forma abreviada el contenido de una imagen codificada.



\### 15.5. Ejemplo ilustrativo: respuesta correcta



Solicitud:



```json

{

&#x20; "type": "guess",

&#x20; "answer": "Harry Potter"

}

```



Respuesta conceptual:



```json

{

&#x20; "success": true,

&#x20; "correct": true,

&#x20; "score": 100,

&#x20; "correctCount": 1,

&#x20; "finished": false,

&#x20; "message": "Respuesta correcta"

}

```



\### 15.6. Ejemplo ilustrativo: respuesta incorrecta



Solicitud:



```json

{

&#x20; "type": "guess",

&#x20; "answer": "Batman"

}

```



Respuesta conceptual:



```json

{

&#x20; "success": true,

&#x20; "correct": false,

&#x20; "score": 0,

&#x20; "message": "Respuesta incorrecta"

}

```



Una respuesta incorrecta corresponde a una situación normal del videojuego y no necesariamente a un error de comunicación.



\### 15.7. Ejemplo ilustrativo: solicitud de pista adicional



Solicitud:



```json

{

&#x20; "type": "more"

}

```



Respuesta conceptual:



```json

{

&#x20; "success": true,

&#x20; "hintIndex": 2,

&#x20; "hint": "Estudia en una escuela de magia"

}

```



\### 15.8. Ejemplo ilustrativo: siguiente personaje



Solicitud:



```json

{

&#x20; "type": "next"

}

```



Respuesta conceptual:



```json

{

&#x20; "success": true,

&#x20; "hintIndex": 1,

&#x20; "hint": "Es un superheroe",

&#x20; "image": "BASE64\_IMAGE\_DATA"

}

```



\### 15.9. Ejemplo ilustrativo: victoria



Estado de la partida:



```json

{

&#x20; "score": 300,

&#x20; "correctCount": 3,

&#x20; "timeLeft": 29,

&#x20; "finished": true,

&#x20; "won": true,

&#x20; "message": "Felicitaciones, has ganado"

}

```



\### 15.10. Ejemplo ilustrativo: derrota



Estado de la partida:



```json

{

&#x20; "score": 200,

&#x20; "correctCount": 2,

&#x20; "timeLeft": 0,

&#x20; "finished": true,

&#x20; "won": false,

&#x20; "message": "Tiempo agotado"

}

```



\### 15.11. Ejemplo ilustrativo: consulta de puntuaciones



Solicitud:



```json

{

&#x20; "type": "leaderboard"

}

```



Respuesta conceptual:



```json

{

&#x20; "success": true,

&#x20; "leaderboard": \[

&#x20;   {

&#x20;     "player": "Juan Carlos",

&#x20;     "score": 300,

&#x20;     "won": true,

&#x20;     "date": "2026-12-13"

&#x20;   }

&#x20; ]

}

```



\### 15.12. Ejemplo ilustrativo: reinicio



Solicitud:



```json

{

&#x20; "type": "restart"

}

```



Respuesta conceptual:



```json

{

&#x20; "success": true,

&#x20; "score": 0,

&#x20; "correctCount": 0,

&#x20; "timeLeft": 60,

&#x20; "finished": false,

&#x20; "won": false

}

```



\### 15.13. Ejemplo ilustrativo: finalización



Solicitud:



```json

{

&#x20; "type": "quit"

}

```



La solicitud permite finalizar la interacción del cliente con el servidor.



\### 15.14. Ejemplos de mensajes de error



Los siguientes ejemplos representan posibles errores del protocolo. No constituyen una transcripción literal de las respuestas del servidor.



\#### Solicitud desconocida



Solicitud:



```json

{

&#x20; "type": "unknown"

}

```



Respuesta conceptual:



```json

{

&#x20; "success": false,

&#x20; "message": "Tipo de solicitud no reconocido"

}

```



\#### Solicitud sin información necesaria



Solicitud:



```json

{

&#x20; "type": "guess"

}

```



Respuesta conceptual:



```json

{

&#x20; "success": false,

&#x20; "message": "No se ha proporcionado una respuesta"

}

```



\#### Partida no inicializada



Respuesta conceptual:



```json

{

&#x20; "success": false,

&#x20; "message": "No existe una partida activa"

}

```



\#### Tiempo de espera agotado en UDP



Representación conceptual del error detectado por el cliente:



```json

{

&#x20; "success": false,

&#x20; "message": "Tiempo de espera agotado"

}

```



En UDP, la ausencia de una respuesta puede activar el mecanismo de retransmisión del cliente. No implica necesariamente la recepción de un mensaje JSON de error desde el servidor.



\## 16. Transferencia de imágenes mediante Base64



Las imágenes de los personajes cinematográficos se encuentran almacenadas en la carpeta img/personajes.



Para permitir su transmisión mediante mensajes JSON, las imágenes se convierten a una representación textual mediante Base64.



El proceso general comprende:



1\. Lectura de la imagen.

2\. Conversión de los datos binarios a Base64.

3\. Incorporación de la cadena al mensaje JSON.

4\. Transmisión mediante TCP o UDP.

5\. Recepción del mensaje.

6\. Decodificación de la cadena Base64.

7\. Reconstrucción de la imagen.

8\. Presentación mediante Java Swing.



Base64 facilita el transporte de datos binarios dentro de estructuras JSON, aunque incrementa aproximadamente un 33 % el tamaño de los datos originales.



\## 17. Implementación de confiabilidad UDP



Debido a que UDP no garantiza la entrega ni el orden de los datagramas, CinemaGuess incorpora mecanismos adicionales de confiabilidad en la capa de aplicación.



\### 17.1. Fragmentación de mensajes



Los mensajes JSON que contienen imágenes Base64 pueden alcanzar tamaños superiores a los adecuados para un único datagrama.



Para resolver esta situación se implementa:



\- Fragmentos de datos de hasta 1200 bytes.

\- Cabecera personalizada de 16 bytes.

\- Identificadores de mensajes.

\- Numeración de fragmentos.

\- Cantidad total de fragmentos.

\- Reconstrucción ordenada del mensaje.

\- Control de fragmentos duplicados.



\### 17.2. Estructura general de la cabecera UDP



| Campo | Tamaño |

|---|---|

| Identificador del protocolo | 4 bytes |

| Identificador del mensaje | 4 bytes |

| Índice del fragmento | 4 bytes |

| Cantidad total de fragmentos | 4 bytes |

| Total de cabecera | 16 bytes |



La cabecera permite identificar los fragmentos pertenecientes a un mismo mensaje y reconstruirlos en el orden correspondiente.



\### 17.3. Identificación de solicitudes



La implementación UDP incorpora identificadores únicos mediante UUID para reconocer las solicitudes del cliente.



Ejemplo conceptual:



```json

{

&#x20; "type": "more",

&#x20; "requestId": "550e8400-e29b-41d4-a716-446655440000"

}

```



El identificador permite reconocer solicitudes repetidas y recuperar respuestas previamente almacenadas.



\### 17.4. Retransmisión



La aplicación incorpora:



\- Tiempo de espera de 5000 milisegundos.

\- Hasta tres intentos de comunicación.

\- Reenvío de solicitudes ante ausencia de respuesta.

\- Caché de respuestas para solicitudes repetidas.

\- Control de operaciones duplicadas.



Cuando el cliente no recibe una respuesta dentro del tiempo establecido, puede realizar un nuevo intento.



El servidor puede reconocer la solicitud repetida y recuperar la respuesta almacenada, evitando ejecutar nuevamente una operación que ya fue procesada.



Estos mecanismos mejoran la confiabilidad de la aplicación, aunque no garantizan la entrega en todas las condiciones de red.



\## 18. Persistencia de puntuaciones



CinemaGuess utiliza un archivo JSON para almacenar los resultados de las partidas.



Ubicación:



&#x20;   data/leaderboard.json



La información almacenada permite conservar las puntuaciones después de finalizar la aplicación.



Ejemplo representativo:



```json

\[

&#x20; {

&#x20;   "player": "Juan Carlos",

&#x20;   "score": 300,

&#x20;   "won": true,

&#x20;   "date": "2026-12-13"

&#x20; }

]

```



La clase Leaderboard administra el almacenamiento y la consulta de los resultados.



\## 19. Comparación entre TCP y UDP



| Característica | TCP | UDP |

|---|---|---|

| Orientado a conexión | Sí | No |

| Entrega confiable nativa | Sí, mientras funciona la conexión | No |

| Orden de entrega | Garantizado | No garantizado |

| Unidad de comunicación | Flujo de bytes | Datagramas |

| Retransmisión nativa | Sí | No |

| Puerto utilizado | 8080 | 8081 |

| Control adicional | Delimitación de mensajes | Fragmentación y retransmisión |

| Transferencia de imágenes | Flujo de datos | Datagramas fragmentados |

| Complejidad de confiabilidad | Menor en la aplicación | Mayor en la aplicación |

| Manejo de solicitudes repetidas | Según la aplicación | Caché de respuestas implementada |



TCP simplifica la entrega confiable y ordenada de información.



UDP proporciona un mecanismo de comunicación mediante datagramas que requiere controles adicionales cuando la aplicación necesita garantizar la integridad y recuperación de sus mensajes.



La comparación realizada es funcional y conceptual. No se realizaron mediciones estadísticas de rendimiento que permitan determinar cuál implementación es más rápida.



\## 20. Pruebas realizadas



| Prueba | Resultado |

|---|---|

| Compilación del módulo TCP | Satisfactorio |

| Compilación del módulo UDP | Satisfactorio |

| Comunicación cliente-servidor TCP | Satisfactorio |

| Comunicación cliente-servidor UDP | Satisfactorio |

| Transferencia de imágenes Base64 | Satisfactorio |

| Reconstrucción de mensajes UDP | Satisfactorio |

| Validación de respuestas correctas | Satisfactorio |

| Validación de respuestas incorrectas | Satisfactorio |

| Solicitud de pistas adicionales | Satisfactorio |

| Cambio de personajes | Satisfactorio |

| Finalización por victoria | Satisfactorio |

| Finalización por tiempo agotado | Satisfactorio |

| Persistencia de puntuaciones | Satisfactorio |

| Reinicio de partidas | Satisfactorio |

| Simulación de pérdida de respuesta UDP | Satisfactorio |

| Recuperación mediante retransmisión | Satisfactorio |

| Publicación en GitHub | Satisfactorio |



Las pruebas funcionales se realizaron en un entorno local mediante localhost.



\### 20.1. Prueba de pérdida de respuesta UDP



Se realizó una simulación controlada de pérdida de respuesta para comprobar el funcionamiento del mecanismo de retransmisión.



El procedimiento consistió en:



1\. Iniciar el servidor UDP.

2\. Iniciar el cliente UDP.

3\. Establecer una partida.

4\. Solicitar una pista adicional.

5\. Simular la pérdida de la respuesta.

6\. Esperar la detección del tiempo de espera agotado.

7\. Verificar el nuevo intento del cliente.

8\. Recuperar la respuesta almacenada.

9\. Reconstruir el mensaje recibido.

10\. Comprobar que la pista se presentó correctamente.



Esta prueba permitió verificar que la recuperación de la respuesta no produjo un avance duplicado de las pistas.



Una vez finalizada la prueba, se restauró el código del servidor a su funcionamiento normal.



\## 21. Resultados obtenidos



Se implementaron dos versiones funcionales del videojuego CinemaGuess utilizando TCP y UDP.



Ambas versiones permiten:



\- Establecer comunicación cliente-servidor.

\- Visualizar personajes cinematográficos.

\- Solicitar pistas.

\- Validar respuestas.

\- Administrar el temporizador.

\- Actualizar puntuaciones.

\- Finalizar partidas.

\- Almacenar resultados.



Durante la prueba controlada de pérdida de respuesta UDP, el cliente detectó el tiempo de espera agotado y realizó un nuevo intento.



El servidor recuperó la respuesta almacenada y retransmitió un mensaje de 149939 bytes dividido en 125 fragmentos.



El cliente reconstruyó correctamente la respuesta y presentó la segunda pista sin duplicar el avance del juego.



Los resultados demuestran el funcionamiento de los mecanismos de comunicación y recuperación implementados dentro del entorno local de pruebas.



\## 22. Documentación complementaria



La documentación técnica de arquitectura se encuentra disponible en:



\[Documentación de arquitectura](docs/ARQUITECTURA.md)



El diagrama UML se encuentra ubicado en:



&#x20;   docs/uml\_cinemaguess.png



El proyecto incluye documentación técnica, código fuente, recursos gráficos y archivos de configuración necesarios para su compilación y ejecución.



\## 23. Video demostrativo



El video demostrativo presentará:



\- Descripción general del proyecto.

\- Estructura del código fuente.

\- Compilación mediante Gradle.

\- Ejecución del servidor y cliente TCP.

\- Ejecución del servidor y cliente UDP.

\- Funcionamiento del videojuego.

\- Transferencia de imágenes.

\- Fragmentación y reconstrucción UDP.

\- Mecanismos de retransmisión.

\- Persistencia de puntuaciones.

\- Documentación y repositorio GitHub.



\*\*Enlace del video:\*\* pendiente de publicación.



\## 24. Conclusiones



El desarrollo de CinemaGuess permitió aplicar los fundamentos de los sistemas distribuidos mediante una arquitectura cliente-servidor.



La implementación de una misma aplicación utilizando TCP y UDP permitió identificar las diferencias existentes entre ambos protocolos de comunicación.



TCP proporciona mecanismos nativos de entrega confiable y ordenada, mientras que UDP requiere controles adicionales cuando la aplicación necesita recuperar mensajes perdidos.



La incorporación de mecanismos de fragmentación, reconstrucción y retransmisión permitió mejorar la confiabilidad de la comunicación UDP.



El uso de JSON facilitó el intercambio de información entre el cliente y el servidor, mientras que Base64 permitió representar imágenes dentro de los mensajes.



La persistencia de puntuaciones permitió conservar los resultados de las partidas mediante archivos JSON.



Finalmente, la utilización de Gradle, Git y GitHub permitió organizar el desarrollo, gestionar las dependencias, controlar las versiones y documentar adecuadamente la solución.



\## 25. Referencias



\- Oracle. Java Platform, Standard Edition 17 API Specification.

&#x20; https://docs.oracle.com/en/java/javase/17/docs/api/



\- Oracle. Java Networking.

&#x20; https://docs.oracle.com/javase/tutorial/networking/



\- Oracle. Creating a GUI With Swing.

&#x20; https://docs.oracle.com/javase/tutorial/uiswing/



\- Gradle. Gradle User Manual.

&#x20; https://docs.gradle.org/8.14.3/userguide/userguide.html



\- RFC 9293. Transmission Control Protocol (TCP).

&#x20; https://www.rfc-editor.org/rfc/rfc9293



\- RFC 768. User Datagram Protocol (UDP).

&#x20; https://www.rfc-editor.org/rfc/rfc768



\- RFC 8259. The JavaScript Object Notation (JSON) Data Interchange Format.

&#x20; https://www.rfc-editor.org/rfc/rfc8259



\- RFC 4648. Base-N Encodings.

&#x20; https://www.rfc-editor.org/rfc/rfc4648



\## 26. Autor



\*\*Juan Carlos Zhicay Pérez\*\*



Ingeniería de Software



Universidad Internacional del Ecuador (UIDE)



Trabajo Autónomo 2 - Principios de Software Distribuido



2026



\---



Proyecto desarrollado con fines académicos.



Los personajes e imágenes cinematográficas pertenecen a sus respectivos titulares de derechos.



CinemaGuess - ¿Cuánto sabes de cine?



