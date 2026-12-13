\# CinemaGuess - ¿Cuánto sabes de cine?



\## Información académica



\- Universidad: Universidad Internacional del Ecuador (UIDE)

\- Carrera: Ingeniería de Software

\- Estudiante: Juan Carlos Zhicay Pérez

\- Asignatura: Principios de Software Distribuido

\- Actividad: Trabajo Autónomo 2

\- Año: 2026



\## 1. Descripción del proyecto



CinemaGuess es un videojuego distribuido desarrollado en Java bajo una arquitectura cliente-servidor, utilizando los protocolos de comunicación TCP y UDP.



El objetivo del juego consiste en identificar personajes cinematográficos mediante imágenes y pistas, dentro de un tiempo determinado.



El proyecto permite analizar las diferencias entre TCP y UDP mediante la implementación de una misma aplicación distribuida.



\## 2. Objetivo general



Desarrollar una aplicación distribuida que permita implementar, evaluar y comparar los protocolos TCP y UDP mediante un videojuego interactivo con comunicación cliente-servidor.



\## 3. Tecnologías utilizadas



\- Java JDK 17.

\- Gradle 8.14.3.

\- Java Swing.

\- Java Sockets.

\- TCP/IP.

\- UDP/IP.

\- JSON.

\- Base64.

\- Git y GitHub.

\- Visual Studio Code.

\- Windows 11.



\## 4. Características del videojuego



\- Registro del nombre del jugador.

\- Interfaz gráfica interactiva.

\- Temporizador de 60 segundos.

\- Selección de personajes cinematográficos.

\- Visualización de imágenes.

\- Sistema de cuatro pistas por personaje.

\- Validación de respuestas.

\- Sistema de puntuaciones.

\- Objetivo de tres respuestas correctas.

\- Pantallas de victoria y derrota.

\- Reinicio de partidas.

\- Marcador persistente mediante JSON.

\- Comunicación mediante TCP y UDP.

\- Fragmentación y reconstrucción de mensajes UDP.

\- Retransmisión ante tiempos de espera agotados.

\- Control de solicitudes duplicadas.



\## 5. Arquitectura del sistema



El proyecto utiliza una arquitectura cliente-servidor.



El cliente proporciona la interfaz de usuario y envía las solicitudes al servidor.



El servidor administra la lógica del videojuego, las sesiones, las respuestas, las imágenes y el almacenamiento de puntuaciones.



\### Comunicación TCP



Cliente Java Swing <--> Servidor TCP

Puerto: 8080



\### Comunicación UDP



Cliente Java Swing <--> Servidor UDP

Puerto: 8081



\## 6. Estructura del proyecto



&#x20;   CinemaGuess/

&#x20;   |-- data/

&#x20;   |   |-- leaderboard.json

&#x20;   |-- docs/

&#x20;   |-- img/

&#x20;   |   |-- personajes/

&#x20;   |   |-- victoria.png

&#x20;   |   |-- derrota.png

&#x20;   |-- tcp/

&#x20;   |   |-- src/main/java/cinemaguess/tcp/

&#x20;   |   |-- build.gradle

&#x20;   |-- udp/

&#x20;   |   |-- src/main/java/cinemaguess/udp/

&#x20;   |   |-- build.gradle

&#x20;   |-- build.gradle

&#x20;   |-- settings.gradle

&#x20;   |-- .gitignore

&#x20;   |-- README.md



\## 7. Requisitos de ejecución



\- Java JDK 17.

\- Gradle 8.14.3.

\- Sistema operativo compatible con Java.

\- Puertos 8080 TCP y 8081 UDP disponibles.

\- Conexión a Internet para descargar las dependencias iniciales.



\## 8. Compilación del proyecto



Desde la carpeta principal ejecutar:



&#x20;   gradle clean build



El resultado esperado es:



&#x20;   BUILD SUCCESSFUL



\## 9. Ejecución del módulo TCP



Abrir dos terminales en la carpeta principal.



\### Servidor TCP



&#x20;   gradle :tcp:runServer -q --console=plain



\### Cliente TCP con interfaz gráfica



&#x20;   gradle :tcp:runGUI -q --console=plain



\### Cliente TCP por consola



&#x20;   gradle :tcp:runClient -q --console=plain



\## 10. Ejecución del módulo UDP



Abrir dos terminales en la carpeta principal.



\### Servidor UDP



&#x20;   gradle :udp:runServer -q --console=plain



\### Cliente UDP con interfaz gráfica



&#x20;   gradle :udp:runGUI -q --console=plain



\### Cliente UDP por consola



&#x20;   gradle :udp:runClient -q --console=plain



\## 11. Comparación entre TCP y UDP



| Característica | TCP | UDP |

|---|---|---|

| Orientado a conexión | Sí | No |

| Entrega confiable nativa | Sí, mientras la conexión funciona | No |

| Orden de entrega | Garantizado | No garantizado |

| Unidad de comunicación | Flujo de bytes | Datagramas |

| Retransmisión nativa | Sí | No |

| Puerto utilizado | 8080 | 8081 |

| Control adicional de la aplicación | Delimitación de mensajes | Fragmentación y retransmisión |



\## 12. Implementación de confiabilidad UDP



Debido a que UDP no garantiza la entrega ni el orden de los datagramas, CinemaGuess incorpora mecanismos adicionales:



\- Fragmentos de datos de hasta 1200 bytes.

\- Cabecera personalizada de 16 bytes.

\- Identificadores de mensajes.

\- Numeración de fragmentos.

\- Reconstrucción ordenada de mensajes.

\- Control de fragmentos duplicados.

\- Identificación de solicitudes mediante UUID.

\- Tiempo de espera de 5000 milisegundos.

\- Hasta tres intentos de comunicación.

\- Caché de respuestas para solicitudes repetidas.



Estos mecanismos mejoran la confiabilidad de la aplicación, aunque no garantizan la entrega en todas las condiciones de red.



\## 13. Pruebas realizadas



\- Compilación de ambos módulos.

\- Comunicación cliente-servidor TCP.

\- Comunicación cliente-servidor UDP.

\- Transferencia de imágenes Base64.

\- Reconstrucción de mensajes UDP fragmentados.

\- Validación de respuestas correctas e incorrectas.

\- Solicitud de pistas adicionales.

\- Cambio de personajes.

\- Finalización por victoria.

\- Finalización por tiempo agotado.

\- Persistencia de puntuaciones.

\- Reinicio de partidas.

\- Simulación controlada de pérdida de respuesta UDP.

\- Recuperación de respuestas mediante retransmisión.



Las pruebas funcionales se realizaron en un entorno local mediante localhost.



\## 14. Resultados obtenidos



Se implementaron dos versiones funcionales del videojuego CinemaGuess utilizando TCP y UDP.



Durante la prueba controlada de pérdida de respuesta UDP, el cliente detectó el tiempo de espera agotado y realizó un nuevo intento.



El servidor recuperó la respuesta almacenada y retransmitió un mensaje de 149939 bytes dividido en 125 fragmentos.



El cliente reconstruyó correctamente la respuesta y presentó la segunda pista sin duplicar el avance del juego.



\## 15. Conclusiones



El desarrollo de CinemaGuess permitió aplicar los fundamentos de los sistemas distribuidos mediante una arquitectura cliente-servidor.



TCP proporciona mecanismos nativos de entrega confiable y ordenada, mientras que UDP requiere controles adicionales cuando la aplicación necesita recuperar mensajes perdidos.



La implementación permitió comprender la importancia de la serialización JSON, la codificación Base64, la fragmentación de mensajes, el manejo de sesiones y la persistencia de información.



\## 16. Autor



Juan Carlos Zhicay Pérez



Ingeniería de Software - UIDE



Proyecto desarrollado con fines académicos.



Los personajes e imágenes cinematográficas pertenecen a sus respectivos titulares de derechos.



