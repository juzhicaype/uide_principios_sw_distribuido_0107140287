package example.grpcclient;

import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import service.TimerGrpc;
import service.TimerRequest;
import service.TimerResponse;
import service.TimerList;
import service.Time;

import java.util.Map;
import java.util.TreeMap;

class TimerImpl extends TimerGrpc.TimerImplBase {

    private static class TimerData {

        final String name;
        final long startTime;

        TimerData(String name) {
            this.name = name;
            this.startTime = System.nanoTime();
        }
    }

    private final Map<String, TimerData> timers =
        new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    private double elapsedSeconds(TimerData timer) {

        return (System.nanoTime() - timer.startTime)
                / 1_000_000_000.0;
    }

    private Time buildTime(TimerData timer) {

        return Time.newBuilder()
            .setName(timer.name)
            .setSecondsPassed(elapsedSeconds(timer))
            .build();
    }

    private TimerResponse error(String message) {

        return TimerResponse.newBuilder()
            .setIsSuccess(false)
            .setError(message)
            .build();
    }

    @Override
    public synchronized void start(
            TimerRequest req,
            StreamObserver<TimerResponse> observer) {

        String name = req.getName().trim();

        TimerResponse response;

        if (name.isEmpty()) {

            response = error(
                "El nombre no puede estar vacio."
            );

        } else if (timers.containsKey(name)) {

            response = error(
                "Ya existe un temporizador con ese nombre."
            );

        } else {

            TimerData timer = new TimerData(name);

            timers.put(name, timer);

            response = TimerResponse.newBuilder()
                .setIsSuccess(true)
                .setTimer(
                    Time.newBuilder()
                        .setName(name)
                        .setSecondsPassed(0)
                        .build()
                )
                .build();

            System.out.println(
                "[Timer] Temporizador iniciado: " + name
            );
        }

        observer.onNext(response);
        observer.onCompleted();
    }

    @Override
    public synchronized void check(
            TimerRequest req,
            StreamObserver<TimerResponse> observer) {

        String name = req.getName().trim();

        TimerData timer = timers.get(name);

        TimerResponse response;

        if (timer == null) {

            response = error(
                "El temporizador no existe."
            );

        } else {

            response = TimerResponse.newBuilder()
                .setIsSuccess(true)
                .setTimer(buildTime(timer))
                .build();

            System.out.printf(
                "[Timer] Consulta: %s - %.2f segundos%n",
                timer.name,
                response.getTimer().getSecondsPassed()
            );
        }

        observer.onNext(response);
        observer.onCompleted();
    }

    @Override
    public synchronized void close(
            TimerRequest req,
            StreamObserver<TimerResponse> observer) {

        String name = req.getName().trim();

        TimerData timer = timers.remove(name);

        TimerResponse response;

        if (timer == null) {

            response = error(
                "El temporizador no existe."
            );

        } else {

            response = TimerResponse.newBuilder()
                .setIsSuccess(true)
                .setTimer(buildTime(timer))
                .build();

            System.out.printf(
                "[Timer] Cerrado: %s - %.2f segundos%n",
                timer.name,
                response.getTimer().getSecondsPassed()
            );
        }

        observer.onNext(response);
        observer.onCompleted();
    }

    @Override
    public synchronized void list(
            Empty req,
            StreamObserver<TimerList> observer) {

        TimerList.Builder response =
            TimerList.newBuilder();

        for (TimerData timer : timers.values()) {

            response.addTimers(buildTime(timer));
        }

        System.out.println(
            "[Timer] Temporizadores activos: "
            + timers.size()
        );

        observer.onNext(response.build());
        observer.onCompleted();
    }
}