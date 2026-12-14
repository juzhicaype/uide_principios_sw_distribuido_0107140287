package example.grpcclient;

import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import service.*;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.UUID;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class TaskManagerImpl extends TaskManagerGrpc.TaskManagerImplBase {

    private final Map<String, Task> tasks =
        new LinkedHashMap<>();

    private final DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private TaskResponse error(String message) {

        return TaskResponse.newBuilder()
            .setIsSuccess(false)
            .setError(message)
            .build();
    }

    private TaskResponse success(Task task, String message) {

        return TaskResponse.newBuilder()
            .setIsSuccess(true)
            .setTask(task)
            .setMessage(message)
            .build();
    }

    @Override
    public synchronized void createTask(
            CreateTaskRequest req,
            StreamObserver<TaskResponse> observer) {

        String title = req.getTitle().trim();
        String description = req.getDescription().trim();
        String responsible = req.getResponsible().trim();

        TaskResponse response;

        if (title.isEmpty()) {

            response = error(
                "El titulo de la tarea es obligatorio."
            );

        } else if (responsible.isEmpty()) {

            response = error(
                "El responsable de la tarea es obligatorio."
            );

        } else if (req.getPriority() == TaskPriority.UNRECOGNIZED) {

            response = error("Prioridad no valida.");

        } else {

            String id = UUID.randomUUID().toString();

            Task task = Task.newBuilder()
                .setId(id)
                .setTitle(title)
                .setDescription(description)
                .setResponsible(responsible)
                .setPriority(req.getPriority())
                .setStatus(TaskStatus.PENDING)
                .setCreatedAt(
                    LocalDateTime.now().format(formatter)
                )
                .build();

            tasks.put(id, task);

            response = success(
                task, "Tarea creada correctamente."
            );

            System.out.println(
                "[TaskManager] Tarea creada: " + title
            );

            System.out.println(
                "[TaskManager] ID: " + id
            );
        }

        observer.onNext(response);
        observer.onCompleted();
    }

    @Override
    public synchronized void listTasks(
            Empty req,
            StreamObserver<TaskListResponse> observer) {

        TaskListResponse response =
            TaskListResponse.newBuilder()
                .setIsSuccess(true)
                .addAllTasks(tasks.values())
                .setTotal(tasks.size())
                .build();

        System.out.println(
            "[TaskManager] Total de tareas: " + tasks.size()
        );

        observer.onNext(response);
        observer.onCompleted();
    }

    @Override
    public synchronized void completeTask(
            TaskIdRequest req,
            StreamObserver<TaskResponse> observer) {

        String id = req.getId().trim();

        Task task = tasks.get(id);

        TaskResponse response;

        if (task == null) {

            response = error("La tarea no existe.");

        } else if (task.getStatus() == TaskStatus.COMPLETED) {

            response = error(
                "La tarea ya se encuentra completada."
            );

        } else {

            Task updated = task.toBuilder()
                .setStatus(TaskStatus.COMPLETED)
                .build();

            tasks.put(id, updated);

            response = success(
                updated, "Tarea completada correctamente."
            );

            System.out.println(
                "[TaskManager] Tarea completada: "
                + updated.getTitle()
            );
        }

        observer.onNext(response);
        observer.onCompleted();
    }

    @Override
    public synchronized void deleteTask(
            TaskIdRequest req,
            StreamObserver<TaskResponse> observer) {

        String id = req.getId().trim();

        Task task = tasks.remove(id);

        TaskResponse response;

        if (task == null) {

            response = error("La tarea no existe.");

        } else {

            response = success(
                task, "Tarea eliminada correctamente."
            );

            System.out.println(
                "[TaskManager] Tarea eliminada: "
                + task.getTitle()
            );
        }

        observer.onNext(response);
        observer.onCompleted();
    }
}