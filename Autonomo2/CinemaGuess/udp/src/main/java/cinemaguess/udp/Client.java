
package cinemaguess.udp;

import java.io.*;
import java.net.*;
import java.util.Scanner;
import java.util.UUID;
import java.util.Base64;
import org.json.JSONObject;
import org.json.JSONArray;

public class Client implements AutoCloseable {

    private static final int DEFAULT_PORT = 8081;
    private static final int TIMEOUT = 5000;
    private static final int MAX_RETRIES = 3;

    private final DatagramSocket socket;
    private final InetAddress address;
    private final int port;

    private final UdpProtocol protocol =
        new UdpProtocol();

    // Constructor del cliente UDP.

    public Client(String host, int port)
            throws IOException {

        this.address = InetAddress.getByName(host);
        this.port = port;

        socket = new DatagramSocket();

        socket.connect(address, port);

        socket.setSoTimeout(TIMEOUT);

        socket.setReceiveBufferSize(1024 * 1024);
        socket.setSendBufferSize(1024 * 1024);
    }

    // ==========================================
    // ENVIAR SOLICITUD Y RECIBIR RESPUESTA
    // ==========================================

    public synchronized JSONObject sendRequest(
            JSONObject request) throws IOException {

        String requestId =
            UUID.randomUUID().toString();

        request.put("requestId", requestId);

        for (int attempt = 1;
                attempt <= MAX_RETRIES;
                attempt++) {

            UdpProtocol.send(
                socket,
                request,
                address,
                port);

            long deadline =
                System.nanoTime()
                + TIMEOUT * 1000000L;

            try {

                while (true) {

                    long remaining =
                        (deadline - System.nanoTime())
                        / 1000000L;

                    if (remaining <= 0) {

                        throw new SocketTimeoutException();
                    }

                    socket.setSoTimeout(
                        (int) Math.max(1, remaining));

                    UdpProtocol.ReceivedMessage received =
                        protocol.receive(socket);

                    JSONObject response = received.json;

                    if (requestId.equals(
                            response.optString("requestId"))) {

                        return response;
                    }
                }

            } catch (SocketTimeoutException e) {

                System.out.println(
                    "Tiempo de espera agotado. "
                    + "Intento " + attempt
                    + " de " + MAX_RETRIES);
            }
        }

        throw new IOException(
            "El servidor UDP no responde");
    }

    // Crear una solicitud sencilla.

    public JSONObject sendRequest(String type)
            throws IOException {

        JSONObject request = new JSONObject();

        request.put("type", type);

        return sendRequest(request);
    }

    // ==========================================
    // PROGRAMA PRINCIPAL
    // ==========================================

    public static void main(String[] args) {

        String host = args.length > 0
            ? args[0] : "localhost";

        int port = args.length > 1
            ? Integer.parseInt(args[1])
            : DEFAULT_PORT;

        System.out.println("==============================");
        System.out.println(" CINEMAGUESS - CLIENTE UDP");
        System.out.println("==============================");

        try (
            Client client = new Client(host, port);
            Scanner scanner = new Scanner(System.in)
        ) {

            System.out.println(
                "Servidor UDP: " + host + ":" + port);

            JSONObject welcome =
                client.sendRequest("hello");

            System.out.println(
                welcome.optString("message"));

            showLeaderboard(
                welcome.optJSONArray("leaderboard"));

            String player;

            do {

                System.out.print("Ingresa tu nombre: ");

                player = scanner.nextLine().trim();

            } while (player.isBlank());

            JSONObject start = new JSONObject();

            start.put("type", "start");
            start.put("player", player);

            JSONObject response =
                client.sendRequest(start);

            showResponse(response);

            boolean running = true;

            while (running) {

                if ("result".equals(
                        response.optString("type"))) {

                    showLeaderboard(
                        response.optJSONArray(
                            "leaderboard"));

                    System.out.print(
                        "Deseas jugar nuevamente? (S/N): ");

                    String answer =
                        scanner.nextLine().trim();

                    if (answer.equalsIgnoreCase("S")) {

                        response =
                            client.sendRequest("restart");

                        showResponse(response);

                        continue;

                    } else {

                        client.sendRequest("quit");

                        break;
                    }
                }

                showMenu();

                String option =
                    scanner.nextLine().trim();

                JSONObject request = new JSONObject();

                switch (option) {

                    case "1":

                        System.out.print(
                            "Nombre del personaje: ");

                        request.put("type", "guess");

                        request.put("answer",
                            scanner.nextLine().trim());

                        break;

                    case "2":

                        request.put("type", "more");

                        break;

                    case "3":

                        request.put("type", "next");

                        break;

                    case "4":

                        request.put("type", "status");

                        break;

                    case "5":

                        request.put("type", "leaderboard");

                        break;

                    case "0":

                        request.put("type", "quit");

                        running = false;

                        break;

                    default:

                        System.out.println(
                            "Opcion no valida");

                        continue;
                }

                response = client.sendRequest(request);

                showResponse(response);
            }

            System.out.println(
                "Cliente UDP finalizado.");

        } catch (Exception e) {

            System.err.println(
                "Error del cliente UDP: "
                + e.getMessage());
        }
    }

    // ==========================================
    // MENU DEL JUEGO
    // ==========================================

    private static void showMenu() {

        System.out.println();
        System.out.println("========= MENU =========");

        System.out.println("1. Adivinar personaje");
        System.out.println("2. Solicitar otra pista");
        System.out.println("3. Cambiar personaje");
        System.out.println("4. Consultar tiempo y puntos");
        System.out.println("5. Ver marcador");
        System.out.println("0. Salir");

        System.out.print("Selecciona una opcion: ");
    }

    // ==========================================
    // MOSTRAR RESPUESTAS
    // ==========================================

    private static void showResponse(
            JSONObject response) {

        System.out.println();
        System.out.println("==============================");

        // Mostrar los datos JSON sin imprimir
        // toda la cadena Base64 en la consola.

        JSONObject visible =
            new JSONObject(response.toString());

        visible.remove("imageBase64");
        visible.remove("requestId");
        visible.remove("requestType");

        System.out.println(visible.toString(4));

        // Verificar la reconstruccion de la imagen.

        if (response.has("imageBase64")) {

            try {

                String encoded =
                    response.getString("imageBase64");

                byte[] image =
                    Base64.getDecoder().decode(encoded);

                System.out.println(
                    "Imagen UDP recibida correctamente.");

                System.out.println(
                    "Longitud Base64: "
                    + encoded.length());

                System.out.println(
                    "Tamano de imagen: "
                    + image.length + " bytes");

            } catch (IllegalArgumentException e) {

                System.out.println(
                    "Error al decodificar la imagen.");
            }
        }

        System.out.println("==============================");
    }

    // ==========================================
    // MOSTRAR MARCADOR
    // ==========================================

    private static void showLeaderboard(
            JSONArray scores) {

        System.out.println();
        System.out.println("========= MARCADOR =========");

        if (scores == null || scores.length() == 0) {

            System.out.println(
                "No existen puntuaciones registradas.");

            return;
        }

        for (int i = 0; i < scores.length(); i++) {

            JSONObject score = scores.getJSONObject(i);

            System.out.println(
                (i + 1) + ". "
                + score.optString("player")
                + " - "
                + score.optInt("score")
                + " puntos - "
                + (score.optBoolean("won")
                    ? "Victoria" : "Derrota"));
        }

        System.out.println("==============================");
    }

    // ==========================================
    // CERRAR SOCKET UDP
    // ==========================================

    @Override
    public void close() {

        socket.close();
    }
}
