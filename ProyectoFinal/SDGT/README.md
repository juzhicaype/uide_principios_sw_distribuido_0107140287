# SDGT - Sistema Distribuido de Gestión de Tareas

![Java](https://img.shields.io/badge/Java-17-orange)
![Gradle](https://img.shields.io/badge/Gradle-8.14.3-green)
![gRPC](https://img.shields.io/badge/gRPC-1.33.1-blue)
![Protocol Buffers](https://img.shields.io/badge/Protobuf-3.13.0-purple)

## 1. Información académica

| Información | Detalle |
|---|---|
| Universidad | Universidad Internacional del Ecuador (UIDE) |
| Carrera | Ingeniería de Software |
| Asignatura | Principios de Software Distribuido |
| Autor | Juan Carlos Zhicay Pérez |
| Proyecto | Sistema Distribuido de Gestión de Tareas |
| Año | 2026 |

## 2. Descripción del proyecto

El Sistema Distribuido de Gestión de Tareas (SDGT) es una aplicación desarrollada en Java que implementa una arquitectura cliente-servidor mediante gRPC y Protocol Buffers.

El sistema permite administrar tareas y consumir servicios remotos desde diferentes nodos, utilizando un servidor Registry para el registro, descubrimiento y selección de servidores disponibles.

El proyecto incorpora mecanismos de comprobación de disponibilidad, eliminación de nodos inactivos y recuperación del acceso a los servicios ante la caída de un servidor.

## 3. Objetivos

### Objetivo general

Desarrollar un sistema distribuido que permita gestionar tareas y consumir servicios remotos mediante una arquitectura basada en gRPC y descubrimiento dinámico de nodos.

### Objetivos específicos

- Implementar comunicación remota mediante gRPC.
- Definir contratos de servicios utilizando Protocol Buffers.
- Desarrollar operaciones de creación, consulta, actualización de estado y eliminación de tareas.
- Implementar servicios complementarios.
- Registrar y descubrir nodos mediante Registry.
- Comprobar la disponibilidad de los servidores.
- Validar la recuperación del acceso a los servicios ante la caída de un nodo.
- Documentar la arquitectura y las pruebas realizadas.

## 4. Tecnologías utilizadas

| Tecnología | Versión | Finalidad |
|---|---|---|
| Java | 17.0.21 | Desarrollo de la aplicación |
| Gradle | 8.14.3 | Compilación y gestión de dependencias |
| gRPC | 1.33.1 | Comunicación remota entre componentes |
| Protocol Buffers | 3.13.0 | Definición y serialización de mensajes |
| Registry.jar | Biblioteca modificada | Registro y descubrimiento de nodos |
| PowerShell | 5.1 | Ejecución y pruebas del sistema |
| Git y GitHub | Control de versiones | Publicación del proyecto |

## 5. Arquitectura del sistema

El sistema está compuesto por un cliente, un servidor Registry y dos nodos de servicios.

| Componente | Dirección | Puerto |
|---|---|---|
| Registry | localhost | 9002 |
| SDGT-Nodo1 | localhost | 8000 |
| SDGT-Nodo2 | localhost | 8001 |
| Cliente | Equipo local | Conexión al nodo seleccionado |

El cliente puede establecer una conexión directa con un nodo o consultar al Registry para descubrir automáticamente los servidores disponibles.

Una vez seleccionado el nodo, las operaciones se ejecutan directamente mediante gRPC.

### Diagrama de arquitectura

![Arquitectura del sistema SDGT](docs/diagramas/arquitectura_sdgt.png)

### Diagrama de clases UML

![Diagrama de clases UML](docs/diagramas/uml_sdgt.png)

## 6. Servicios implementados

| Servicio | Funcionalidad |
|---|---|
| Echo | Envío y recepción de mensajes |
| Joke | Registro y consulta de chistes |
| RockPaperScissors | Juego de piedra, papel o tijera y clasificación |
| Timer | Inicio, consulta, cierre y listado de temporizadores |
| TaskManager | Creación, consulta, finalización y eliminación de tareas |
| Registry | Registro y descubrimiento de servidores |

### Servicio principal: TaskManager

El módulo de gestión de tareas permite administrar los siguientes datos:

- Identificador único.
- Título.
- Descripción.
- Responsable.
- Prioridad.
- Estado.
- Fecha de creación.

Las operaciones disponibles son:

- Crear una tarea.
- Listar las tareas registradas.
- Marcar una tarea como completada.
- Eliminar una tarea.

## 7. Estructura del proyecto

```text
SDGT/
|-- .gitignore
|-- README.md
|-- build.gradle
|-- docs/
|   |-- ARQUITECTURA.md
|   |-- diagramas/
|       |-- arquitectura_sdgt.png
|       |-- uml_sdgt.png
|-- lib/
|   |-- Registry.jar
|   |-- Registry/
|-- registry_patch/
|   |-- src/
|       |-- registry/
|           |-- Registry.java
|-- src/
    |-- main/
        |-- java/
        |   |-- examples/
        |       |-- grpcClient/
        |           |-- EchoClient.java
        |           |-- EchoImpl.java
        |           |-- JokeImpl.java
        |           |-- Node.java
        |           |-- Register.java
        |           |-- RegistryAnswerImpl.java
        |           |-- RockPaperScissorsImpl.java
        |           |-- TaskManagerImpl.java
        |           |-- TimerImpl.java
        |-- proto/
            |-- services/
```

## 8. Requisitos de ejecución

- Java Development Kit 17.
- Gradle 8.14.3.
- Git.
- Terminal PowerShell o equivalente.
- Conexión a Internet para descargar las dependencias iniciales.
- Puertos 9002, 8000 y 8001 disponibles.

## 9. Instalación y compilación

Clonar el repositorio:

```bash
git clone https://github.com/juzhicaype/uide_principios_sw_distribuido_0107140287.git
```

Ingresar al directorio del proyecto:

```bash
cd uide_principios_sw_distribuido_0107140287/ProyectoFinal/SDGT
```

Verificar las herramientas:

```bash
java -version
gradle -v
```

Generar las clases de Protocol Buffers:

```bash
gradle generateProto
```

Compilar el proyecto:

```bash
gradle clean build --console=plain
```

## 10. Ejecución del sistema

Abrir cuatro terminales independientes desde el directorio SDGT.

### Terminal 1 - Servidor Registry

```bash
gradle runRegistryServer --console=plain
```

El Registry escucha en el puerto 9002 y permite registrar y localizar los nodos.

### Terminal 2 - Nodo 1

```bash
gradle runNode -PnodeName=SDGT-Nodo1 -PgrpcPort=9002 -PregistryHost=localhost -PserviceHost=localhost -PservicePort=8000 -PregOn=true --console=plain
```

### Terminal 3 - Nodo 2

```bash
gradle runNode -PnodeName=SDGT-Nodo2 -PgrpcPort=9002 -PregistryHost=localhost -PserviceHost=localhost -PservicePort=8001 -PregOn=true --console=plain
```

### Terminal 4 - Cliente automático

```bash
gradle runClient -PregOn=true -PregistryHost=localhost -PgrpcPort=9002 --console=plain
```

El cliente consulta al Registry, identifica los nodos registrados, comprueba su disponibilidad y selecciona un servidor operativo.

### Modo de conexión directa

También es posible conectarse directamente al Nodo 1:

```bash
gradle runClient -PregOn=false -PserviceHost=localhost -PservicePort=8000 --console=plain
```

O directamente al Nodo 2:

```bash
gradle runClient -PregOn=false -PserviceHost=localhost -PservicePort=8001 --console=plain
```

## 11. Menú principal

```text
=========================================
 SISTEMA DISTRIBUIDO DE GESTION DE TAREAS
 UIDE - Principios de Software Distribuido
 Autor: Juan Carlos Zhicay Perez
=========================================
 1. Servicio Echo
 2. Solicitar chistes
 3. Agregar un chiste
 4. Jugar piedra, papel o tijera
 5. Consultar clasificacion
 6. Iniciar temporizador
 7. Consultar temporizador
 8. Cerrar temporizador
 9. Listar temporizadores activos
10. Crear tarea
11. Listar tareas
12. Completar tarea
13. Eliminar tarea
 0. Salir
=========================================
```

## 12. Descubrimiento automático de servicios

El mecanismo de descubrimiento permite que el cliente localice servidores sin tener que especificar directamente la dirección del nodo que prestará el servicio.

El proceso comprende:

1. Inicio del servidor Registry.
2. Registro de los nodos y sus servicios.
3. Consulta de servidores mediante findServers.
4. Comprobación de disponibilidad.
5. Selección de un nodo operativo.
6. Establecimiento de la comunicación mediante gRPC.
7. Consumo de los servicios remotos.

## 13. Tolerancia a fallos

Se realizaron pruebas de disponibilidad utilizando dos nodos independientes.

El escenario de prueba consistió en:

1. Iniciar el Registry.
2. Registrar los nodos SDGT-Nodo1 y SDGT-Nodo2.
3. Ejecutar el cliente en modo automático.
4. Comprobar el funcionamiento de los servicios.
5. Detener intencionalmente el Nodo 1.
6. Verificar la eliminación del nodo inactivo.
7. Comprobar el acceso a los servicios mediante el Nodo 2.
8. Reiniciar el Nodo 1.
9. Verificar su reincorporación al Registry.

Durante la prueba se obtuvo el siguiente mensaje:

```text
[Registry] Nodo inactivo eliminado: SDGT-Nodo1 localhost:8000
```

La prueba confirmó que es posible recuperar el acceso a los servicios mediante otro nodo disponible.

## 14. Corrección de la biblioteca Registry.jar

Durante las pruebas de caída de nodos se identificó una excepción:

```text
java.util.ConcurrentModificationException
at registry.Registry.checkAlive(Registry.java:53)
```

El problema estaba relacionado con la modificación de una colección HashMap durante su recorrido.

Para solucionar este inconveniente se modificó el procedimiento de eliminación de nodos inactivos utilizando el método Iterator.remove().

La clase corregida fue compilada mediante Java 17 e incorporada a la biblioteca Registry.jar, conservando las firmas públicas de sus métodos.

El código fuente de la corrección se encuentra disponible en:

[Registry.java corregido](registry_patch/src/registry/Registry.java)

Después de aplicar la corrección se compiló nuevamente el proyecto y se repitieron las pruebas de caída y reincorporación de nodos.

## 15. Pruebas y resultados

| Prueba | Resultado |
|---|---|
| Compilación del proyecto | Exitosa |
| Inicio del Registry | Exitoso |
| Registro de dos nodos | Exitoso |
| Comunicación mediante Echo | Exitosa |
| Creación de tareas | Exitosa |
| Listado de tareas | Exitoso |
| Administración de temporizadores | Exitosa |
| Descubrimiento automático | Exitoso |
| Detección de nodo inactivo | Exitosa |
| Acceso mediante nodo alternativo | Exitoso |
| Reincorporación del nodo | Exitosa |
| Compilación desde la copia del repositorio | Exitosa |

Resultado de compilación:

```text
BUILD SUCCESSFUL
```

Las pruebas fueron realizadas manualmente en un entorno local.

## 16. Limitaciones y mejoras futuras

El proyecto constituye una implementación académica de los principios de software distribuido.

Actualmente presenta las siguientes limitaciones:

- Los datos de cada nodo son independientes y volátiles.
- No existe replicación de tareas entre servidores.
- El Registry constituye un punto central de dependencia.
- La comunicación local utiliza canales sin TLS.
- No se implementó una suite de pruebas automatizadas.
- La recuperación de disponibilidad no garantiza la recuperación de datos ni la repetición transparente de operaciones interrumpidas.

Como mejoras futuras se propone:

- Implementar una base de datos persistente.
- Incorporar mecanismos de replicación.
- Implementar autenticación y cifrado TLS.
- Mejorar la disponibilidad del Registry.
- Incorporar pruebas automatizadas de integración y concurrencia.
- Desplegar los nodos en equipos independientes.

## 17. Documentación técnica

La documentación complementaria contiene la descripción de la arquitectura, componentes, comunicación, descubrimiento de servicios y pruebas de recuperación.

[Consultar documentación de arquitectura](docs/ARQUITECTURA.md)

[Consultar diagrama de arquitectura PNG](docs/diagramas/arquitectura_sdgt.png)

[Consultar diagrama UML PNG](docs/diagramas/uml_sdgt.png)

## 18. Video demostrativo

El video demostrativo presenta el funcionamiento del Sistema Distribuido de Gestión de Tareas.

[Ver video demostrativo en Google Drive](https://drive.google.com/file/d/1eQDjxhJMGHyaeMfRBZgGqXL9zLIAeJ8v/view?usp=sharing)

## 19. Conclusiones

El desarrollo del SDGT permitió aplicar los conceptos de comunicación remota, arquitectura cliente-servidor, descubrimiento dinámico de servicios y disponibilidad de componentes distribuidos.

La utilización de gRPC y Protocol Buffers permitió establecer contratos de comunicación tipados entre los componentes del sistema.

La implementación de Registry facilitó la localización de nodos disponibles y permitió validar la recuperación del acceso a los servicios ante la caída de un servidor.

La corrección de la biblioteca Registry.jar permitió resolver el problema identificado durante la eliminación de nodos inactivos.

## 20. Reconocimientos

El proyecto fue desarrollado con fines académicos a partir del código base de gRPC Services and Registry proporcionado para la asignatura.

Sobre dicha base se realizaron ampliaciones funcionales, implementación de servicios, gestión de tareas, descubrimiento automático, corrección de errores y pruebas de disponibilidad.

---

**Desarrollado por Juan Carlos Zhicay Pérez**

Universidad Internacional del Ecuador - UIDE

Ingeniería de Software | 2026
