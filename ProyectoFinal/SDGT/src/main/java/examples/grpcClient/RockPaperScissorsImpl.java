package example.grpcclient;

import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import service.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

class RockPaperScissorsImpl
        extends RockPaperScissorsGrpc.RockPaperScissorsImplBase {

    private static class PlayerStats {
        int wins;
        int lost;
    }

    private final Map<String, PlayerStats> players =
            new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    @Override
    public synchronized void play(
            PlayReq req,
            StreamObserver<PlayRes> observer) {

        String name = req.getName().trim();
        PlayReq.Played player = req.getPlay();

        PlayRes.Builder response = PlayRes.newBuilder();

        if (name.isEmpty()) {
            response.setIsSuccess(false)
                    .setError("El nombre no puede estar vacio.");

        } else if (player == PlayReq.Played.UNRECOGNIZED) {
            response.setIsSuccess(false)
                    .setError("Jugada no valida.");

        } else {

            PlayReq.Played computer =
                    PlayReq.Played.forNumber(
                        ThreadLocalRandom.current().nextInt(3)
                    );

            PlayerStats stats = players.computeIfAbsent(
                    name, key -> new PlayerStats());

            boolean draw = player == computer;

            boolean win =
                    (player == PlayReq.Played.ROCK
                        && computer == PlayReq.Played.SCISSORS)
                    ||
                    (player == PlayReq.Played.PAPER
                        && computer == PlayReq.Played.ROCK)
                    ||
                    (player == PlayReq.Played.SCISSORS
                        && computer == PlayReq.Played.PAPER);

            String result;

            if (draw) {
                result = "EMPATE";
            } else if (win) {
                stats.wins++;
                result = "GANASTE";
            } else {
                stats.lost++;
                result = "PERDISTE";
            }

            String message =
                    "Jugador: " + translate(player)
                    + " | Servidor: " + translate(computer)
                    + " | Resultado: " + result;

            response.setIsSuccess(true)
                    .setWin(win)
                    .setMessage(message);

            System.out.println(
                    "[RockPaperScissors] " + name
                    + " - " + message);
        }

        observer.onNext(response.build());
        observer.onCompleted();
    }

    @Override
    public synchronized void leaderboard(
            Empty req,
            StreamObserver<LeaderboardRes> observer) {

        List<Map.Entry<String, PlayerStats>> ranking =
                new ArrayList<>(players.entrySet());

        ranking.sort((a, b) -> {
            int result = Integer.compare(
                    b.getValue().wins,
                    a.getValue().wins);

            if (result == 0) {
                result = Integer.compare(
                        a.getValue().lost,
                        b.getValue().lost);
            }

            if (result == 0) {
                result = a.getKey().compareTo(b.getKey());
            }

            return result;
        });

        LeaderboardRes.Builder response =
                LeaderboardRes.newBuilder()
                    .setIsSuccess(true);

        int rank = 1;

        for (Map.Entry<String, PlayerStats> entry : ranking) {

            response.addLeaderboard(
                LeaderboardEntry.newBuilder()
                    .setName(entry.getKey())
                    .setRank(rank++)
                    .setWins(entry.getValue().wins)
                    .setLost(entry.getValue().lost)
                    .build()
            );
        }

        System.out.println(
                "[RockPaperScissors] Consulta de clasificacion");

        observer.onNext(response.build());
        observer.onCompleted();
    }

    private String translate(PlayReq.Played play) {

        switch (play) {
            case ROCK:
                return "PIEDRA";
            case PAPER:
                return "PAPEL";
            case SCISSORS:
                return "TIJERA";
            default:
                return "DESCONOCIDO";
        }
    }
}