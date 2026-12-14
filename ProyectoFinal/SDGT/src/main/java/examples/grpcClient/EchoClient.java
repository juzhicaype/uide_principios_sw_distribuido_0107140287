package example.grpcclient;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import com.google.protobuf.Empty;
import service.*;

import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class EchoClient {

    private final EchoGrpc.EchoBlockingStub echoStub;
    private final TimerGrpc.TimerBlockingStub timerStub;
    private final TaskManagerGrpc.TaskManagerBlockingStub taskStub;
    private final JokeGrpc.JokeBlockingStub jokeStub;
    private final RockPaperScissorsGrpc.RockPaperScissorsBlockingStub gameStub;

    public EchoClient(ManagedChannel channel) {

        echoStub = EchoGrpc.newBlockingStub(channel);
        timerStub = TimerGrpc.newBlockingStub(channel);
        taskStub = TaskManagerGrpc.newBlockingStub(channel);
        jokeStub = JokeGrpc.newBlockingStub(channel);
        gameStub = RockPaperScissorsGrpc.newBlockingStub(channel);
    }

    private void echo(String message) {

        ServerResponse response = echoStub
            .withDeadlineAfter(5, TimeUnit.SECONDS)
            .parrot(
                ClientRequest.newBuilder()
                    .setMessage(message)
                    .build()
            );

        System.out.println("Respuesta: " + response.getMessage());
    }

    private void getJokes(int number) {

        JokeRes response = jokeStub
            .withDeadlineAfter(5, TimeUnit.SECONDS)
            .getJoke(
                JokeReq.newBuilder()
                    .setNumber(number)
                    .build()
            );

        System.out.println("\nCHISTES RECIBIDOS:");

        for (String joke : response.getJokeList()) {
            System.out.println("- " + joke);
        }
    }

    private void addJoke(String joke) {

        JokeSetRes response = jokeStub
            .withDeadlineAfter(5, TimeUnit.SECONDS)
            .setJoke(
                JokeSetReq.newBuilder()
                    .setJoke(joke)
                    .build()
            );

        System.out.println(
            response.getOk()
                ? "Chiste agregado correctamente."
                : "No se pudo agregar el chiste."
        );
    }

    private void play(String name, int option) {

        PlayReq.Played move =
            PlayReq.Played.forNumber(option - 1);

        PlayReq request = PlayReq.newBuilder()
            .setName(name)
            .setPlay(move)
            .build();

        PlayRes response = gameStub
            .withDeadlineAfter(5, TimeUnit.SECONDS)
            .play(request);

        if (response.getIsSuccess()) {

            System.out.println("\nRESULTADO DE LA PARTIDA");
            System.out.println(response.getMessage());

        } else {

            System.out.println("Error: " + response.getError());
        }
    }

    private void leaderboard() {

        LeaderboardRes response = gameStub
            .withDeadlineAfter(5, TimeUnit.SECONDS)
            .leaderboard(Empty.getDefaultInstance());

        if (!response.getIsSuccess()) {
            System.out.println("Error: " + response.getError());
            return;
        }

        System.out.println("\nCLASIFICACION DE JUGADORES");
        System.out.println("---------------------------------------------");

        System.out.printf(
            "%-8s %-20s %-10s %-10s%n",
            "Puesto", "Jugador", "Victorias", "Derrotas"
        );

        System.out.println("---------------------------------------------");

        if (response.getLeaderboardCount() == 0) {

            System.out.println("Todavia no existen jugadores.");

        } else {

            for (LeaderboardEntry entry :
                    response.getLeaderboardList()) {

                System.out.printf(
                    "%-8d %-20s %-10d %-10d%n",
                    entry.getRank(),
                    entry.getName(),
                    entry.getWins(),
                    entry.getLost()
                );
            }
        }

        System.out.println("---------------------------------------------");
    }

    private void timerAction(String action, String name) {

        TimerRequest request = TimerRequest.newBuilder()
            .setName(name)
            .build();

        TimerGrpc.TimerBlockingStub stub = timerStub
            .withDeadlineAfter(5, TimeUnit.SECONDS);

        TimerResponse response;

        switch (action) {

            case "start":
                response = stub.start(request);
                break;

            case "check":
                response = stub.check(request);
                break;

            case "close":
                response = stub.close(request);
                break;

            default:
                return;
        }

        if (response.getIsSuccess()) {

            System.out.println("\nOPERACION EXITOSA");

            System.out.println(
                "Temporizador: " + response.getTimer().getName()
            );

            System.out.printf(
                "Tiempo transcurrido: %.2f segundos%n",
                response.getTimer().getSecondsPassed()
            );

            if (action.equals("close")) {
                System.out.println("Temporizador cerrado.");
            }

        } else {

            System.out.println("Error: " + response.getError());
        }
    }

    private void listTimers() {

        TimerList response = timerStub
            .withDeadlineAfter(5, TimeUnit.SECONDS)
            .list(Empty.getDefaultInstance());

        System.out.println("\nTEMPORIZADORES ACTIVOS");
        System.out.println("----------------------------------------");

        if (response.getTimersCount() == 0) {

            System.out.println("No existen temporizadores activos.");

        } else {

            System.out.printf(
                "%-22s %-15s%n", "Nombre", "Segundos"
            );

            for (Time timer : response.getTimersList()) {

                System.out.printf(
                    "%-22s %-15.2f%n",
                    timer.getName(),
                    timer.getSecondsPassed()
                );
            }
        }

        System.out.println("----------------------------------------");
        System.out.println(
            "Total activos: " + response.getTimersCount()
        );
    }

    private void createTask(Scanner scanner) {

        String title = readText(
            scanner, "Titulo de la tarea: "
        );

        String description = readText(
            scanner, "Descripcion: "
        );

        String responsible = readText(
            scanner, "Responsable: "
        );

        System.out.println("1. Prioridad baja");
        System.out.println("2. Prioridad media");
        System.out.println("3. Prioridad alta");

        int priority = readInt(
            scanner, "Seleccione prioridad: ", 1, 3
        );

        CreateTaskRequest request =
            CreateTaskRequest.newBuilder()
                .setTitle(title)
                .setDescription(description)
                .setResponsible(responsible)
                .setPriority(TaskPriority.forNumber(priority - 1))
                .build();

        TaskResponse response = taskStub
            .withDeadlineAfter(5, TimeUnit.SECONDS)
            .createTask(request);

        showTaskResponse(response);
    }

    private String priorityText(TaskPriority priority) {

        switch (priority) {
            case LOW:
                return "BAJA";
            case MEDIUM:
                return "MEDIA";
            case HIGH:
                return "ALTA";
            default:
                return "DESCONOCIDA";
        }
    }

    private void showTask(Task task) {

        System.out.println("----------------------------------------");
        System.out.println("ID: " + task.getId());
        System.out.println("Titulo: " + task.getTitle());
        System.out.println("Descripcion: " + task.getDescription());
        System.out.println("Responsable: " + task.getResponsible());
        System.out.println("Prioridad: " + priorityText(task.getPriority()));

        System.out.println(
            "Estado: " +
            (task.getStatus() == TaskStatus.COMPLETED
                ? "COMPLETADA" : "PENDIENTE")
        );

        System.out.println("Fecha: " + task.getCreatedAt());
        System.out.println("----------------------------------------");
    }

    private void showTaskResponse(TaskResponse response) {

        if (response.getIsSuccess()) {

            System.out.println("\nOPERACION EXITOSA");
            System.out.println(response.getMessage());

            if (response.hasTask()) {
                showTask(response.getTask());
            }

        } else {

            System.out.println("Error: " + response.getError());
        }
    }

    private void listTasks() {

        TaskListResponse response = taskStub
            .withDeadlineAfter(5, TimeUnit.SECONDS)
            .listTasks(Empty.getDefaultInstance());

        System.out.println("\nLISTADO DE TAREAS");

        if (!response.getIsSuccess()) {
            System.out.println("Error: " + response.getError());
            return;
        }

        if (response.getTasksCount() == 0) {
            System.out.println("No existen tareas registradas.");
        }

        for (Task task : response.getTasksList()) {
            showTask(task);
        }

        System.out.println("Total de tareas: " + response.getTotal());
    }

    private void taskAction(String action, String id) {

        TaskIdRequest request = TaskIdRequest.newBuilder()
            .setId(id)
            .build();

        TaskManagerGrpc.TaskManagerBlockingStub stub =
            taskStub.withDeadlineAfter(5, TimeUnit.SECONDS);

        TaskResponse response;

        if (action.equals("complete")) {

            response = stub.completeTask(request);

        } else if (action.equals("delete")) {

            response = stub.deleteTask(request);

        } else {

            return;
        }

        showTaskResponse(response);
    }

    private static int readInt(
            Scanner scanner, String message, int min, int max) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine().trim();

            try {

                int value = Integer.parseInt(input);

                if (value >= min && value <= max) {
                    return value;
                }

            } catch (NumberFormatException e) {
                // Solicitar nuevamente el valor.
            }

            System.out.println(
                "Ingrese un numero entre " + min + " y " + max
            );
        }
    }

    private static String readText(
            Scanner scanner, String prompt) {

        while (true) {

            System.out.print(prompt);

            String value = scanner.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("El valor no puede estar vacio.");
        }
    }

    private static int readNumber(
            Scanner scanner,
            String prompt,
            int min,
            int max) {

        while (true) {

            System.out.print(prompt);

            try {

                int value = Integer.parseInt(
                    scanner.nextLine().trim()
                );

                if (value >= min && value <= max) {
                    return value;
                }

            } catch (NumberFormatException e) {
                // Solicitar nuevamente el valor.
            }

            System.out.println(
                "Ingrese un numero entre " + min + " y " + max
            );
        }
    }

    private void menu(
            Scanner scanner, String host, int port, boolean automaticMode) {

        while (true) {

            System.out.println("\n=========================================");
            System.out.println(" SISTEMA DISTRIBUIDO DE GESTION DE TAREAS");
            System.out.println(" UIDE - Principios de Software Distribuido");
            System.out.println(" Autor: Juan Carlos Zhicay Perez");
            System.out.println("=========================================");
            System.out.println(" Servidor: " + host + ":" + port);
            System.out.println(" Modo: " + (automaticMode ? "Automatico - Registry" : "Conexion directa gRPC"));
            System.out.println("-----------------------------------------");
            System.out.println(" 1. Servicio Echo");
            System.out.println(" 2. Solicitar chistes");
            System.out.println(" 3. Agregar un chiste");
            System.out.println(" 4. Jugar piedra, papel o tijera");
            System.out.println(" 5. Consultar clasificacion");
            System.out.println(" 6. Iniciar temporizador");
            System.out.println(" 7. Consultar temporizador");
            System.out.println(" 8. Cerrar temporizador");
            System.out.println(" 9. Listar temporizadores activos");
            System.out.println("10. Crear tarea");
            System.out.println("11. Listar tareas");
            System.out.println("12. Completar tarea");
            System.out.println("13. Eliminar tarea");
            System.out.println(" 0. Salir");
            System.out.println("-----------------------------------------");

            int option = readNumber(
                scanner, "Seleccione una opcion: ", 0, 13
            );

            try {

                switch (option) {

                    case 1:

                        echo(readText(
                            scanner, "Ingrese un mensaje: "
                        ));

                        break;

                    case 2:

                        getJokes(readNumber(
                            scanner, "Cantidad de chistes: ", 1, 100
                        ));

                        break;

                    case 3:

                        addJoke(readText(
                            scanner, "Ingrese el nuevo chiste: "
                        ));

                        break;

                    case 4:

                        String name = readText(
                            scanner, "Nombre del jugador: "
                        );

                        System.out.println("1. Piedra");
                        System.out.println("2. Papel");
                        System.out.println("3. Tijera");

                        int move = readNumber(
                            scanner, "Seleccione su jugada: ", 1, 3
                        );

                        play(name, move);

                        break;

                    case 5:

                        leaderboard();

                        break;

                    case 6:

                        timerAction("start", readText(
                            scanner, "Nombre del temporizador: "
                        ));

                        break;

                    case 7:

                        timerAction("check", readText(
                            scanner, "Nombre del temporizador: "
                        ));

                        break;

                    case 8:

                        timerAction("close", readText(
                            scanner, "Nombre del temporizador: "
                        ));

                        break;

                    case 9:

                        listTimers();

                        break;

                    case 10:
                        createTask(scanner);
                        break;

                    case 11:
                        listTasks();
                        break;

                    case 12:
                        taskAction("complete", readText(
                            scanner, "ID de la tarea: "
                        ));
                        break;

                    case 13:
                        taskAction("delete", readText(
                            scanner, "ID de la tarea: "
                        ));
                        break;

                    case 0:

                        System.out.println("Cliente finalizado.");
                        return;
                }

            } catch (StatusRuntimeException e) {

                System.out.println(
                    "Error de comunicacion gRPC: "
                    + e.getStatus().getCode()
                );

                System.out.println(
                    "Verifique que el servidor este disponible."
                );

            } catch (Exception e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) throws Exception {

        if (args.length != 6) {

            System.out.println("Argumentos incorrectos.");
            return;
        }

        String host = args[0];
        int port;

        try {

            port = Integer.parseInt(args[1]);

            if (port < 1 || port > 65535) {
                System.out.println("Puerto no valido.");
                return;
            }

        } catch (NumberFormatException e) {

            System.out.println("Puerto no valido.");
            return;
        }

        boolean automaticMode = Boolean.parseBoolean(args[5]);

        if (automaticMode) {

            String registryHost = args[2];
            int registryPort = Integer.parseInt(args[3]);

            System.out.println("\n=========================================");
            System.out.println(" DESCUBRIMIENTO AUTOMATICO DE SERVICIOS");
            System.out.println("=========================================");
            System.out.println("Registry: " + registryHost + ":" + registryPort);

            ManagedChannel registryChannel = ManagedChannelBuilder
                .forAddress(registryHost, registryPort)
                .usePlaintext()
                .build();

            try {

                RegistryGrpc.RegistryBlockingStub registryStub =
                    RegistryGrpc.newBlockingStub(registryChannel);

                String serviceName = "services.TaskManager/createTask";

                System.out.println("Buscando servicio: " + serviceName);

                ServerListRes response = registryStub
                    .withDeadlineAfter(5, TimeUnit.SECONDS)
                    .findServers(
                        FindServersReq.newBuilder()
                            .setServiceName(serviceName)
                            .build()
                    );

                if (!response.getIsSuccess()) {
                    System.out.println("Error Registry: " + response.getError());
                    return;
                }

                if (response.getConnectionsCount() == 0) {
                    System.out.println("No existen nodos disponibles.");
                    return;
                }

                System.out.println("\nNODOS DESCUBIERTOS");
                System.out.println("-----------------------------------------");

                for (Connection connection : response.getConnectionsList()) {

                    System.out.println(
                        connection.getName() + " | "
                        + connection.getUri() + ":"
                        + connection.getPort()
                    );
                }

                System.out.println("-----------------------------------------");
                System.out.println("Total de nodos: " + response.getConnectionsCount());

                java.util.List<Connection> candidates =
    new java.util.ArrayList<>(
        response.getConnectionsList()
    );

java.util.Collections.shuffle(candidates);

Connection selected = null;

System.out.println("\nVERIFICACION DE NODOS");
System.out.println("-----------------------------------------");

for (Connection candidate : candidates) {

    System.out.println(
        "Verificando: " + candidate.getName()
        + " | " + candidate.getUri()
        + ":" + candidate.getPort()
    );

    ManagedChannel probeChannel = ManagedChannelBuilder
        .forAddress(
            candidate.getUri(),
            candidate.getPort()
        )
        .usePlaintext()
        .build();

    try {

        EchoGrpc.EchoBlockingStub probeStub =
            EchoGrpc.newBlockingStub(probeChannel);

        probeStub
            .withDeadlineAfter(3, TimeUnit.SECONDS)
            .parrot(
                ClientRequest.newBuilder()
                    .setMessage("SDGT-HealthCheck")
                    .build()
            );

        selected = candidate;

        System.out.println("Estado: DISPONIBLE");

        break;

    } catch (StatusRuntimeException e) {

        System.out.println(
            "Estado: NO DISPONIBLE - "
            + e.getStatus().getCode()
        );

        System.out.println(
            "Buscando otro nodo disponible..."
        );

    } finally {

        probeChannel.shutdownNow()
            .awaitTermination(3, TimeUnit.SECONDS);
    }
}

if (selected == null) {

    System.out.println(
        "No existen nodos operativos."
    );

    return;
}

System.out.println(
    "Politica: seleccion aleatoria de nodos disponibles."
);

                host = selected.getUri();
                port = selected.getPort();

                System.out.println("\nNodo seleccionado: " + selected.getName());
                System.out.println("Direccion: " + host + ":" + port);
                System.out.println("Conexion mediante descubrimiento automatico.");

            } catch (StatusRuntimeException e) {

                System.out.println(
                    "Error de comunicacion con Registry: "
                    + e.getStatus().getCode()
                );

                return;

            } finally {

                registryChannel.shutdownNow()
                    .awaitTermination(5, TimeUnit.SECONDS);
            }
        }

        ManagedChannel channel = ManagedChannelBuilder
            .forAddress(host, port)
            .usePlaintext()
            .build();

        try (Scanner scanner = new Scanner(System.in)) {

            EchoClient client = new EchoClient(channel);

            client.menu(scanner, host, port, automaticMode);

        } catch (java.util.NoSuchElementException e) {

            System.out.println("Entrada finalizada.");

        } finally {

            channel.shutdownNow()
                .awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}