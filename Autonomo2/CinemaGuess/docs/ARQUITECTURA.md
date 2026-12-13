\# Arquitectura del sistema CinemaGuess



\## 1. Arquitectura general



CinemaGuess utiliza una arquitectura cliente-servidor

implementada mediante los protocolos TCP y UDP.



```mermaid

flowchart TD

&#x20;   A\[Jugador] --> B\[Interfaz Java Swing]



&#x20;   B --> C\[Cliente TCP]

&#x20;   B --> D\[Cliente UDP]



&#x20;   C <-->|JSON - Puerto 8080| E\[Servidor TCP]

&#x20;   D <-->|JSON - Puerto 8081| F\[Servidor UDP]



&#x20;   E --> G\[GameSession TCP]

&#x20;   F --> H\[GameSession UDP]



&#x20;   G --> I\[Repositorio de personajes]

&#x20;   H --> I



&#x20;   E --> J\[Leaderboard]

&#x20;   F --> J



&#x20;   J --> K\[(leaderboard.json)]



&#x20;   E --> L\[ImageUtils]

&#x20;   F --> L



&#x20;   L --> M\[Imagenes PNG]

```



\## 2. Diagrama de secuencia TCP



El protocolo TCP establece una conexion entre el

cliente y el servidor para intercambiar mensajes JSON.



```mermaid

sequenceDiagram

&#x20;   actor J as Jugador

&#x20;   participant C as Cliente TCP

&#x20;   participant S as Servidor TCP

&#x20;   participant D as Marcador JSON



&#x20;   J->>C: Ingresar nombre

&#x20;   C->>S: Establecer conexion

&#x20;   S-->>C: Bienvenida y marcador

&#x20;   C->>S: start

&#x20;   S-->>C: Imagen Base64 y pista



&#x20;   loop Durante la partida

&#x20;       J->>C: Ingresar respuesta

&#x20;       C->>S: guess

&#x20;       S-->>C: Resultado y estado

&#x20;   end



&#x20;   S->>D: Guardar puntuacion

&#x20;   S-->>C: Victoria o derrota

&#x20;   C-->>J: Mostrar resultado

&#x20;   C->>S: quit

&#x20;   S-->>C: bye

```



\## 3. Diagrama de retransmision UDP



UDP no garantiza la entrega de los mensajes.

CinemaGuess implementa mecanismos adicionales

para recuperar respuestas perdidas.



```mermaid

sequenceDiagram

&#x20;   participant C as Cliente UDP

&#x20;   participant S as Servidor UDP

&#x20;   participant R as Cache de respuestas



&#x20;   C->>S: Solicitud con requestId

&#x20;   S->>S: Procesar solicitud

&#x20;   S->>R: Almacenar respuesta



&#x20;   Note over C,S: Perdida de respuesta simulada



&#x20;   C->>C: Tiempo de espera agotado

&#x20;   C->>S: Reintento con mismo requestId

&#x20;   S->>R: Consultar respuesta existente

&#x20;   R-->>S: Recuperar respuesta

&#x20;   S-->>C: Retransmitir fragmentos UDP

&#x20;   C->>C: Reconstruir mensaje JSON

&#x20;   C->>C: Mostrar resultado

```



\## 4. Estructura del datagrama UDP



Cada datagrama utiliza una cabecera personalizada

de 16 bytes y hasta 1200 bytes de datos.



| Campo | Tamano |

|---|---|

| Magic | 4 bytes |

| Message ID | 4 bytes |

| Indice del fragmento | 4 bytes |

| Total de fragmentos | 4 bytes |

| Datos | Hasta 1200 bytes |



El receptor organiza los fragmentos mediante su

identificador e indice, descarta los duplicados

y reconstruye el mensaje original.



\## 5. Responsabilidades de las clases



| Clase | Responsabilidad |

|---|---|

| Server | Procesamiento de solicitudes |

| Client | Comunicacion mediante consola |

| GameWindow | Interfaz grafica Java Swing |

| GameSession | Estado y reglas de la partida |

| MovieCharacter | Modelo de personajes |

| CharacterRepository | Repositorio de personajes |

| ImageUtils | Codificacion de imagenes Base64 |

| Leaderboard | Persistencia de puntuaciones |

| UdpProtocol | Fragmentacion y reconstruccion UDP |



\## 6. Conclusion



La arquitectura permite comparar dos mecanismos

de comunicacion distribuida utilizando una misma

logica de videojuego.



TCP proporciona entrega confiable y ordenada,

mientras que la version UDP incorpora mecanismos

de recuperacion a nivel de aplicacion.



Las pruebas fueron realizadas en un entorno local.



Autor: Juan Carlos Zhicay Perez

Universidad Internacional del Ecuador - UIDE



