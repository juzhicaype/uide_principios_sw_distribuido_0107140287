# GRPC Services and Registry

The following folder contains a Registry.jar which includes a Registering service where Nodes can register to allow clients to find them and use their implemented GRPC services. 

Some more detailed explanations will follow and please also check the build.gradle file

Before starting do a "gradle generateProto".

### gradle runRegistryServer
Will run the Registry node on localhost (arguments are possible see gradle). This node will run and allows nodes to register themselves. 

The Server allows Protobuf, JSON and gRPC. We will only be using gRPC

### gradle runNode
Will run a node with an Echo and Joke service. The node registers itself on the Registry. You can change the host and port the node runs on and this will register accordingly with the Registry

### gradle runClientJava
Will run a client which will call the services from the node, it talks to the node directly not through the registry. At the end the client does some calls to the Registry to pull the services, this will be needed later.

### gradle runDiscovery
Will create a couple of threads with each running a node with services in JSON and Protobuf. This is just an example and not needed for assignment 6. 

### gradle testProtobufRegistration
Registers the protobuf nodes from runDiscovery and do some calls. 

### gradle testJSONRegistration
Registers the json nodes from runDiscovery and do some calls. 

## Diagramas del sistema SDGT

### Arquitectura del sistema

Representación de los componentes del sistema distribuido,
el descubrimiento de servicios y la comunicación mediante gRPC.

![Arquitectura SDGT](docs/diagramas/arquitectura_sdgt.png)

### Diagrama de clases UML

Representación de las principales clases Java,
sus responsabilidades y relaciones.

![Diagrama UML SDGT](docs/diagramas/uml_sdgt.png)

### Documentación técnica

[Consultar arquitectura técnica del sistema](docs/ARQUITECTURA.md)


## Video demostrativo del proyecto SDGT

El siguiente video presenta el funcionamiento del Sistema Distribuido de Gestión de Tareas mediante Java, gRPC y Registry.

[Ver video demostrativo en Google Drive](https://drive.google.com/file/d/1eQDjxhJMGHyaeMfRBZgGqXL9zLIAeJ8v/view?usp=sharing)

**Autor:** Juan Carlos Zhicay Pérez

**Universidad:** Universidad Internacional del Ecuador (UIDE)

**Asignatura:** Principios de Software Distribuido
