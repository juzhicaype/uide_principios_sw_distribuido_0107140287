
package cinemaguess.tcp;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import org.json.JSONException;

public class Server {

    public static void main(String[] args) {

        int port = args.length > 0
                ? Integer.parseInt(args[0]) : 8080;

        System.out.println("==============================");
        System.out.println(" CINEMAGUESS - SERVIDOR TCP");
        System.out.println("==============================");

        try (
            ServerSocket server = new ServerSocket(port)
        ) {

            Leaderboard leaderboard = new Leaderboard();

            System.out.println("Puerto: " + port);
            System.out.println("Marcador cargado correctamente.");
            System.out.println("Esperando clientes...");

            while (true) {

                Socket client = server.accept();

                System.out.println("Cliente conectado: "
                        + client.getInetAddress());

                handleClient(client, leaderboard);

                System.out.println("Cliente desconectado.");
                System.out.println("Esperando nuevo cliente...");
            }

        } catch (Exception e) {

            System.err.println("Error del servidor: "
                    + e.getMessage());
        }
    }

    private static void handleClient(
            Socket client,
            Leaderboard leaderboard) {

        GameSession game = null;
        boolean resultSaved = false;

        try (
            Socket socket = client;

            BufferedReader input = new BufferedReader(
                new InputStreamReader(
                    socket.getInputStream(),
                    StandardCharsets.UTF_8
                )
            );

            PrintWriter output = new PrintWriter(
                new OutputStreamWriter(
                    socket.getOutputStream(),
                    StandardCharsets.UTF_8
                ), true
            )
        ) {

            JSONObject welcome = new JSONObject();

            welcome.put("type", "welcome");
            welcome.put("message", "Bienvenido a CinemaGuess");
            welcome.put("leaderboard",
                    leaderboard.getTopScores(10));

            output.println(welcome.toString());

            String line;

            while ((line = input.readLine()) != null) {

                JSONObject response;
                String type = "";

                try {

                    JSONObject request = new JSONObject(line);

                    type = request.getString("type");

                    if (!"status".equals(type)) {

                        System.out.println("Recibido: " + request);
                    }

                    // Registrar una partida que haya expirado.
                    if (game != null && game.isFinished()
                            && !resultSaved) {

                        leaderboard.addScore(
                            game.getPlayerName(),
                            game.getScore(),
                            game.isWon()
                        );

                        resultSaved = true;
                    }

                    switch (type) {

                        case "hello":

                            response = new JSONObject();

                            response.put("type", "success");
                            response.put("message",
                                "Conexion establecida correctamente");

                            break;

                        case "start":

                            if (game != null && !game.isFinished()) {

                                response = error(
                                    "Ya existe una partida activa");

                                break;
                            }

                            String player = request
                                    .getString("player").trim();

                            if (player.isBlank()) {

                                response = error(
                                    "Debes ingresar un nombre");

                                break;
                            }

                            game = new GameSession(player);
                            resultSaved = false;

                            response = game.getState();

                            System.out.println(
                                "Nueva partida: " + player);

                            break;

                        case "guess":

                            response = game == null
                                ? error("Primero inicia una partida")
                                : game.guess(
                                    request.getString("answer"));

                            break;

                        case "more":

                            response = game == null
                                ? error("Primero inicia una partida")
                                : game.more();

                            break;

                        case "next":

                            response = game == null
                                ? error("Primero inicia una partida")
                                : game.next();

                            break;

                        case "status":

                            response = game == null
                                ? error("No existe una partida")
                                : game.getState();

                            break;

                        case "leaderboard":

                            response =
                                leaderboard.getLeaderboard();

                            break;

                        case "restart":

                            if (game == null) {

                                response = error(
                                    "Primero inicia una partida");

                            } else if (!game.isFinished()) {

                                response = error(
                                    "La partida sigue activa");

                            } else {

                                game.startGame();
                                resultSaved = false;

                                response = game.getState();

                                System.out.println(
                                    "Partida reiniciada");
                            }

                            break;

                        case "quit":

                            response = new JSONObject();

                            response.put("type", "bye");
                            response.put("message", "Hasta pronto");

                            output.println(response.toString());

                            return;

                        default:

                            response = error(
                                "Comando no reconocido: " + type);

                            break;
                    }

                    // Guardar el resultado una sola vez.
                    if (game != null && game.isFinished()
                            && !resultSaved) {

                        leaderboard.addScore(
                            game.getPlayerName(),
                            game.getScore(),
                            game.isWon()
                        );

                        resultSaved = true;

                        System.out.println(
                            "Partida finalizada. Puntos: "
                            + game.getScore());
                    }

                    // Incorporar el marcador al resultado.
                    if ("result".equals(
                            response.optString("type"))) {

                        response.put("leaderboard",
                            leaderboard.getTopScores(10));
                    }

                } catch (JSONException e) {

                    response = error(
                        "Mensaje JSON invalido o incompleto");

                } catch (IOException e) {

                    response = error(
                        "No se pudo guardar la puntuacion");

                    System.err.println(e.getMessage());
                }

                // Incorporar la imagen al mensaje JSON.
                if (response.has("imagePath")) {

                    String imagePath =
                            response.getString("imagePath");

                    String imageBase64 =
                            ImageUtils.encodeImage(imagePath);

                    response.put("imageBase64", imageBase64);

                    if (!"status".equals(type)) {

                        System.out.println(
                            "Imagen procesada: " + imagePath);

                        System.out.println(
                            "Longitud Base64: "
                            + imageBase64.length()
                            + " caracteres");
                    }

                    // Evitar revelar el nombre del personaje.
                    response.remove("imagePath");
                }

                // Enviar la respuesta completa al cliente.
                output.println(response.toString());
            }

        } catch (IOException e) {

            System.err.println("Error del cliente: "
                    + e.getMessage());
        }
    }

    private static JSONObject error(String message) {

        JSONObject response = new JSONObject();

        response.put("type", "error");
        response.put("message", message);

        return response;
    }
}
