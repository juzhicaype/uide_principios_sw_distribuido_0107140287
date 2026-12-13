
package cinemaguess.tcp;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.json.JSONObject;
import org.json.JSONArray;

public class Client {

    public static void main(String[] args) {

        String host = args.length > 0
                ? args[0] : "localhost";

        int port = args.length > 1
                ? Integer.parseInt(args[1]) : 8080;

        System.out.println("==============================");
        System.out.println(" CINEMAGUESS - CLIENTE TCP");
        System.out.println("==============================");

        try (
            Socket socket = new Socket(host, port);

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
            );

            Scanner scanner = new Scanner(System.in)
        ) {

            System.out.println("Conectado a " + host + ":" + port);

            JSONObject welcome = receive(input);

            System.out.println(welcome.optString("message"));

            showLeaderboard(
                welcome.optJSONArray("leaderboard"));

            String player;

            do {
                System.out.print("Ingresa tu nombre: ");
                player = scanner.nextLine().trim();
            } while (player.isBlank());

            JSONObject request = new JSONObject();

            request.put("type", "start");
            request.put("player", player);

            JSONObject response = send(
                request, input, output);

            while (true) {

                showResponse(response);

                if ("result".equals(
                        response.optString("type"))) {

                    showLeaderboard(
                        response.optJSONArray("leaderboard"));

                    System.out.print(
                        "Deseas jugar nuevamente? (S/N): ");

                    String option = scanner.nextLine().trim();

                    request = new JSONObject();

                    if ("S".equalsIgnoreCase(option)) {

                        request.put("type", "restart");

                        response = send(
                            request, input, output);

                        continue;

                    } else {

                        request.put("type", "quit");

                        response = send(
                            request, input, output);

                        System.out.println(
                            response.optString("message"));

                        break;
                    }
                }

                showMenu();

                String option = scanner.nextLine().trim();

                request = new JSONObject();

                switch (option) {

                    case "1":

                        System.out.print(
                            "Nombre del personaje: ");

                        String answer = scanner.nextLine();

                        request.put("type", "guess");
                        request.put("answer", answer);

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
                        break;

                    default:

                        System.out.println("Opcion invalida.");
                        continue;
                }

                response = send(
                    request, input, output);

                if ("bye".equals(
                        response.optString("type"))) {

                    System.out.println(
                        response.optString("message"));

                    break;
                }
            }

        } catch (Exception e) {

            System.err.println(
                "Error del cliente: " + e.getMessage());
        }
    }

    private static JSONObject send(
            JSONObject request,
            BufferedReader input,
            PrintWriter output) throws IOException {

        output.println(request.toString());

        if (output.checkError()) {
            throw new IOException(
                "No se pudo enviar el mensaje");
        }

        return receive(input);
    }

    private static JSONObject receive(
            BufferedReader input) throws IOException {

        String line = input.readLine();

        if (line == null) {

            throw new EOFException(
                "El servidor cerro la conexion");
        }

        return new JSONObject(line);
    }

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

    private static void showResponse(
            JSONObject response) {

        String type = response.optString("type");

        System.out.println();

        if ("game".equals(type)
                || "result".equals(type)) {

            System.out.println(
                "==============================");

            System.out.println(
                "Jugador: " + response.optString("player"));

            System.out.println(
                "Tiempo: "
                + response.optInt("remainingTime")
                + " segundos");

            System.out.println(
                "Puntuacion: " + response.optInt("score"));

            System.out.println(
                "Aciertos: "
                + response.optInt("correctAnswers")
                + "/3");

            if (response.has("earnedPoints")) {

                System.out.println(
                    "Puntos obtenidos: "
                    + response.optInt("earnedPoints"));
            }

            if (response.has("clue")) {

                System.out.println(
                    "Pista "
                    + response.optInt("clueNumber")
                    + "/"
                    + response.optInt("totalClues"));

                System.out.println(
                    "Frase: " + response.optString("clue"));
            }

            System.out.println(
                response.optString("message"));

            System.out.println(
                "==============================");

        } else if ("leaderboard".equals(type)) {

            showLeaderboard(
                response.optJSONArray("entries"));

        } else {

            System.out.println(
                response.optString("message"));
        }
    }

    private static void showLeaderboard(
            JSONArray entries) {

        System.out.println();
        System.out.println("========= MARCADOR =========");

        if (entries == null || entries.length() == 0) {

            System.out.println(
                "No existen puntuaciones registradas.");

            return;
        }

        for (int i = 0; i < entries.length(); i++) {

            JSONObject entry = entries.getJSONObject(i);

            System.out.printf(
                "%d. %s - %d puntos - %s%n",
                i + 1,
                entry.optString("player"),
                entry.optInt("score"),
                entry.optBoolean("won")
                    ? "Victoria" : "Derrota"
            );
        }

        System.out.println("============================");
    }
}
