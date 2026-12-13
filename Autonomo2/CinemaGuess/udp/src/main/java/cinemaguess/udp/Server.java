
package cinemaguess.udp;

import java.io.IOException;
import java.net.*;
import java.util.*;
import org.json.JSONObject;
import org.json.JSONException;

public class Server {

    private static final int DEFAULT_PORT = 8081;

    private static final long SESSION_TIMEOUT =
        30 * 60 * 1000L;

    // Sesion independiente para cada cliente UDP.

    private static class ClientSession {

        GameSession game;

        boolean resultSaved = false;

        long lastActivity = System.currentTimeMillis();

        final Map<String, JSONObject> responses =
            new LinkedHashMap<>();

        void remember(String id, JSONObject response) {

            responses.put(id, response);

            if (responses.size() > 16) {

                String first =
                    responses.keySet().iterator().next();

                responses.remove(first);
            }
        }
    }

    public static void main(String[] args) {

        int port = args.length > 0
            ? Integer.parseInt(args[0])
            : DEFAULT_PORT;

        System.out.println("==============================");
        System.out.println(" CINEMAGUESS - SERVIDOR UDP");
        System.out.println("==============================");

        Map<String, ClientSession> sessions =
            new HashMap<>();

        UdpProtocol protocol = new UdpProtocol();

        try (DatagramSocket socket =
                new DatagramSocket(port)) {

            socket.setReceiveBufferSize(1024 * 1024);
            socket.setSendBufferSize(1024 * 1024);

            Leaderboard leaderboard = new Leaderboard();

            System.out.println("Puerto: " + port);

            System.out.println(
                "Marcador cargado correctamente.");

            System.out.println(
                "Esperando solicitudes UDP...");

            while (true) {

                UdpProtocol.ReceivedMessage received =
                    protocol.receive(socket);

                JSONObject request = received.json;

                String clientKey =
                    received.address.getHostAddress()
                    + ":" + received.port;

                long now = System.currentTimeMillis();

                sessions.entrySet().removeIf(entry ->
                    now - entry.getValue().lastActivity
                        > SESSION_TIMEOUT);

                ClientSession session =
                    sessions.computeIfAbsent(
                        clientKey,
                        key -> new ClientSession());

                session.lastActivity = now;

                String requestId =
                    request.optString("requestId", "");

                String type =
                    request.optString("type", "");

                // Reenviar respuesta sin repetir la operacion.

                if (!requestId.isEmpty() &&
                    session.responses.containsKey(requestId)) {

                    UdpProtocol.send(
                        socket,
                        session.responses.get(requestId),
                        received.address,
                        received.port);

                    System.out.println(
                        "Respuesta UDP retransmitida.");

                    continue;
                }

                if (!"status".equals(type)) {

                    System.out.println(
                        "Cliente: " + clientKey);

                    System.out.println(
                        "Recibido: " + request);
                }

                JSONObject response;

                try {

                    response = processRequest(
                        request,
                        session,
                        leaderboard);

                    response.put("requestType", type);

                    // Incorporar imagen Base64.

                    if (response.has("imagePath")) {

                        String imagePath =
                            response.getString("imagePath");

                        // No repetir imagen en cada consulta
                        // del temporizador.

                        if (!"status".equals(type) ||
                            "result".equals(
                                response.optString("type"))) {

                            String imageBase64 =
                                ImageUtils.encodeImage(
                                    imagePath);

                            response.put(
                                "imageBase64",
                                imageBase64);

                            System.out.println(
                                "Imagen procesada: "
                                + imagePath);

                            System.out.println(
                                "Longitud Base64: "
                                + imageBase64.length());
                        }

                        response.remove("imagePath");
                    }

                } catch (JSONException e) {

                    response = error(
                        "Mensaje JSON invalido o incompleto");

                } catch (IOException e) {

                    response = error(
                        "Error al procesar datos");

                    System.err.println(e.getMessage());

                } catch (Exception e) {

                    response = error(
                        "Error interno del servidor");

                    System.err.println(e.getMessage());
                }

                response.put("requestType", type);

                if (!requestId.isEmpty()) {

                    response.put("requestId", requestId);

                    session.remember(
                        requestId, response);
                }

                try {

                    UdpProtocol.send(
                        socket,
                        response,
                        received.address,
                        received.port);

                } catch (IOException e) {

                    System.err.println(
                        "Error de envio UDP: "
                        + e.getMessage());
                }
            }

        } catch (Exception e) {

            System.err.println(
                "Error del servidor UDP: "
                + e.getMessage());
        }
    }

    // ==========================================
    // PROCESAMIENTO DE SOLICITUDES
    // ==========================================

    private static JSONObject processRequest(
            JSONObject request,
            ClientSession session,
            Leaderboard leaderboard)
            throws IOException {

        String type = request.getString("type");

        JSONObject response;

        saveResult(session, leaderboard);

        switch (type) {

            case "hello":

                response = new JSONObject();

                response.put("type", "welcome");

                response.put("message",
                    "Bienvenido a CinemaGuess UDP");

                response.put("leaderboard",
                    leaderboard.getTopScores(10));

                break;

            case "start":

                if (session.game != null &&
                    !session.game.isFinished()) {

                    return error(
                        "Ya existe una partida activa");
                }

                String player =
                    request.getString("player").trim();

                if (player.isBlank()) {

                    return error(
                        "Debes ingresar un nombre");
                }

                session.game = new GameSession(player);

                session.resultSaved = false;

                response = session.game.getState();

                System.out.println(
                    "Nueva partida UDP: " + player);

                break;

            case "guess":

                response = session.game == null

                    ? error("Primero inicia una partida")

                    : session.game.guess(
                        request.getString("answer"));

                break;

            case "more":

                response = session.game == null

                    ? error("Primero inicia una partida")

                    : session.game.more();

                break;

            case "next":

                response = session.game == null

                    ? error("Primero inicia una partida")

                    : session.game.next();

                break;

            case "status":

                response = session.game == null

                    ? error("No existe una partida")

                    : session.game.getState();

                break;

            case "leaderboard":

                response =
                    leaderboard.getLeaderboard();

                break;

            case "restart":

                if (session.game == null) {

                    return error(
                        "Primero inicia una partida");
                }

                if (!session.game.isFinished()) {

                    return error(
                        "La partida sigue activa");
                }

                session.game.startGame();

                session.resultSaved = false;

                response = session.game.getState();

                System.out.println(
                    "Partida UDP reiniciada.");

                break;

            case "quit":

                session.game = null;

                session.resultSaved = false;

                response = new JSONObject();

                response.put("type", "bye");

                response.put("message", "Hasta pronto");

                System.out.println(
                    "Cliente UDP finalizo su sesion.");

                break;

            default:

                response = error(
                    "Comando no reconocido: " + type);

                break;
        }

        saveResult(session, leaderboard);

        if ("result".equals(
                response.optString("type"))) {

            response.put("leaderboard",
                leaderboard.getTopScores(10));
        }

        return response;
    }

    // ==========================================
    // GUARDAR PUNTUACIONES
    // ==========================================

    private static void saveResult(
            ClientSession session,
            Leaderboard leaderboard)
            throws IOException {

        if (session.game != null &&
            session.game.isFinished() &&
            !session.resultSaved) {

            leaderboard.addScore(
                session.game.getPlayerName(),
                session.game.getScore(),
                session.game.isWon());

            session.resultSaved = true;

            System.out.println(
                "Puntuacion UDP guardada: "
                + session.game.getPlayerName()
                + " - "
                + session.game.getScore());

            System.out.println(
                "Resultado: "
                + (session.game.isWon()
                    ? "Victoria"
                    : "Derrota"));
        }
    }

    // ==========================================
    // MENSAJES DE ERROR
    // ==========================================

    private static JSONObject error(String message) {

        JSONObject response = new JSONObject();

        response.put("type", "error");

        response.put("message", message);

        return response;
    }
}
