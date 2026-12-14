# Arquitectura técnica — SDGT

**Sistema Distribuido de Gestión de Tareas**  
Universidad Internacional del Ecuador (UIDE) — Principios de Software Distribuido  
Autor: Juan Carlos Zhicay Pérez

## 1. Objetivo y alcance

Implementar un sistema cliente-servidor con servicios remotos, descubrimiento dinámico de nodos y selección de servidores disponibles. El servicio principal permite crear, consultar, completar y eliminar tareas. Los servicios complementarios permiten intercambiar mensajes, gestionar chistes, jugar piedra, papel o tijera y administrar temporizadores.

## 2. Tecnologías y justificación

| Tecnología | Versión | Finalidad |
|---|---|---|
| Java | 17.0.21 | Implementación de clientes, nodos y lógica de negocio. |
| Gradle | 8.14.3 | Compilación, dependencias y ejecución reproducible. |
| gRPC | 1.33.1 | Invocación remota mediante contratos tipados. |
| Protocol Buffers | 3.13.0 | Serialización binaria y generación de mensajes y stubs. |
| Plugin Protobuf | 0.9.4 | Integración de generación de código con Gradle. |
| Registry.jar | Biblioteca base modificada | Registro, descubrimiento y eliminación de nodos inactivos. |

Se utiliza gRPC para separar la lógica del cliente de la implementación de los servicios remotos. Los contratos `.proto` establecen los mensajes y operaciones que ambos extremos deben respetar. Gradle automatiza la generación y compilación del código.

## 3. Arquitectura lógica

```mermaid
flowchart TD
    C[Cliente EchoClient] <-->|findServers| R[Registry central 9002]
    N1[Nodo 1 - 8000] -->|register| R
    N2[Nodo 2 - 8001] -->|register| R
    R -->|GetServices| N1
    R -->|GetServices| N2
    C -->|RPC directa si seleccionado| N1
    C -->|RPC directa alternativa| N2
    N1 --> M1[Servicios y memoria local]
    N2 --> M2[Servicios y memoria local]
```

El Registry participa en el descubrimiento, no actúa como intermediario de todas las operaciones de negocio. El cliente se comunica directamente con el nodo seleccionado. Los dos nodos son procesos independientes ejecutados en localhost durante las pruebas.

## 4. Arquitectura física y puertos

| Componente | Dirección | Función |
|---|---|---|
| Registry gRPC | localhost:9002 | Registro y descubrimiento |
| Registry Protobuf | localhost:9000 | Interfaz heredada |
| Registry JSON | localhost:9001 | Interfaz heredada |
| SDGT-Nodo1 | localhost:8000 | Servicios de aplicación |
| SDGT-Nodo2 | localhost:8001 | Servicios de aplicación |
| Cliente | Puerto local dinámico | Consumo de servicios |

Las pruebas del proyecto se centran en gRPC. La distribución en equipos físicos distintos es una posibilidad de despliegue, no un resultado demostrado por las pruebas locales.

## 5. Componentes y responsabilidades

| Clase | Responsabilidad |
|---|---|
| EchoClient | Menú, validación de entradas, descubrimiento, comprobación Echo y consumo de RPC. |
| Node | Inicializa el servidor y publica las implementaciones de servicios. |
| Register | Registra nombre, protocolo, dirección y puerto del nodo mediante gRPC. |
| Registry | Mantiene conexiones y servicios registrados; comprueba disponibilidad antes de las consultas. |
| RegistryAnswerImpl | Devuelve los nombres completos de métodos publicados mediante getServices. |
| EchoImpl | Devuelve el mensaje recibido; también sirve para comprobar disponibilidad. |
| JokeImpl | Almacena chistes en una pila local; permite agregarlos y consumirlos. |
| RockPaperScissorsImpl | Ejecuta partidas y mantiene estadísticas locales. |
| TimerImpl | Gestiona temporizadores en memoria. |
| TaskManagerImpl | Gestiona tareas identificadas por UUID en un LinkedHashMap. |

## 6. Servicios publicados

| Servicio | Operaciones RPC |
|---|---|
| Echo | parrot |
| Joke | getJoke, setJoke |
| RockPaperScissors | play, leaderboard |
| Timer | start, check, close, list |
| TaskManager | createTask, listTasks, completeTask, deleteTask |
| Registry | getServices, findServer, findServers, register (contrato); en los nodos RegistryAnswerImpl implementa getServices. |

Los archivos weather.proto y hometowns.proto forman parte del material de base, pero no se presentan como servicios funcionales del SDGT porque Node no registra sus implementaciones.

## 7. Registro y descubrimiento automático

```mermaid
sequenceDiagram
    participant N as Nodo
    participant R as Registry
    participant C as Cliente
    N->>R: register(Connection)
    R->>N: getServices
    N-->>R: Lista de servicios
    R-->>N: Resultado de registro
    C->>R: findServers(services.TaskManager/createTask)
    R->>N: getServices (checkAlive)
    N-->>R: Respuesta
    R-->>C: Conexiones disponibles
    Note over C: Orden aleatorio de candidatos
    C->>N: parrot(SDGT-HealthCheck)
    N-->>C: Echo
    C->>N: RPC de negocio
    N-->>C: Resultado
```

El hilo Register espera inicialmente un segundo y envía los datos de conexión al Registry. El Registry consulta los servicios del nodo y los almacena. Al iniciar en modo automático, EchoClient busca el método createTask, mezcla aleatoriamente los candidatos y verifica cada uno mediante Echo hasta encontrar uno operativo. La consulta al Registry tiene un plazo de cinco segundos y cada prueba Echo un plazo de tres segundos. Las RPC del menú tienen un plazo de cinco segundos.

En modo directo el cliente utiliza el host y puerto indicados, sin descubrimiento automático.

## 8. Gestión de tareas

Cada tarea contiene identificador UUID, título, descripción, responsable, prioridad, estado y fecha de creación. Las prioridades son LOW, MEDIUM y HIGH; los estados son PENDING y COMPLETED. La creación valida título, responsable y prioridad. La finalización verifica que la tarea exista y que no esté completada. La eliminación retira el registro del mapa local. Los métodos del servicio están sincronizados para proteger el acceso concurrente dentro de una instancia.

```mermaid
stateDiagram-v2
    [*] --> PENDIENTE: createTask
    PENDIENTE --> COMPLETADA: completeTask
    PENDIENTE --> [*]: deleteTask
    COMPLETADA --> [*]: deleteTask
```

## 9. Tolerancia a fallos y recuperación

```mermaid
sequenceDiagram
    participant C as Cliente nuevo
    participant R as Registry
    participant A as Nodo 1
    participant B as Nodo 2
    Note over A: Nodo detenido
    C->>R: findServers
    R-xA: getServices sin respuesta
    Note over R: Eliminar conexión inactiva
    R->>B: getServices
    B-->>R: Servicios
    R-->>C: Nodo 2 disponible
    C->>B: SDGT-HealthCheck
    B-->>C: Echo
    C->>B: Solicitud de negocio
    B-->>C: Respuesta
    Note over A: Reinicio del nodo
    A->>R: register
    R->>A: getServices
    A-->>R: Servicios
```

Durante las pruebas se detuvo el nodo 1, se verificó que el puerto 8000 no aceptaba conexiones y que el puerto 8001 permanecía disponible. El Registry eliminó el nodo inactivo y un cliente en modo automático utilizó el nodo 2. Posteriormente el nodo 1 se reinició y volvió a registrarse. Se observó una solicitud Echo posterior atendida por el nodo 2.

El alcance demostrado es la continuidad de acceso mediante un nuevo descubrimiento, no la migración transparente de sesiones activas ni la recuperación de datos perdidos.

## 10. Corrección del Registry

Durante la prueba de caída se produjo ConcurrentModificationException en Registry.checkAlive, con error UNKNOWN en el cliente. Se corrigió la eliminación durante la iteración del HashMap mediante Iterator.remove(), manteniendo los métodos públicos y sus descriptores. La clase corregida se compiló e incorporó a Registry.jar, conservando una copia original Registry.jar.bak. La compilación limpia posterior fue exitosa y la prueba de eliminación y reincorporación de nodos mostró el comportamiento esperado.

El código de la corrección se conserva en registry_patch/src/registry/Registry.java. El control de disponibilidad se ejecuta al consultar get o getServices; no se afirma que exista un monitor periódico autónomo.

## 11. Limitaciones y mejoras futuras

- Los datos de tareas, chistes, estadísticas y temporizadores son locales a cada nodo y se mantienen en memoria; no existe persistencia ni replicación.
- La selección aleatoria distribuye conexiones iniciales, pero no garantiza equilibrio de carga ni considera métricas de utilización.
- El cliente conserva el canal elegido durante el menú; los errores de RPC se informan, sin reconexión automática en una sesión activa.
- El Registry central constituye un punto único de fallo.
- Los canales usan plaintext, sin TLS ni autenticación implementada.
- Las pruebas observadas son locales y manuales. La compilación indicó test NO-SOURCE, por lo que no se acredita una suite automatizada.
- La advertencia de Gradle sobre funciones obsoletas requiere revisión antes de migrar a Gradle 9.

Como evolución se propone persistencia compartida o replicada, reconexión controlada con operaciones idempotentes, alta disponibilidad del Registry, TLS, autenticación y pruebas automatizadas de integración y concurrencia.

## 12. Conclusión

El SDGT demuestra separación de responsabilidades, comunicación remota tipada, descubrimiento dinámico y recuperación de disponibilidad de servicios mediante selección de nodos operativos. La corrección del Registry permitió completar el escenario de caída y reincorporación observado. La disponibilidad del servicio debe distinguirse de la disponibilidad de sus datos, que siguen siendo independientes y volátiles.

Fuente técnica: código fuente SDGT_Codigo_Fuente.txt y registros de las pruebas locales del proyecto.

## Diagramas gráficos del sistema

### Arquitectura general

![Arquitectura SDGT](diagramas/arquitectura_sdgt.png)

### Diagrama de clases UML

![Diagrama UML SDGT](diagramas/uml_sdgt.png)
