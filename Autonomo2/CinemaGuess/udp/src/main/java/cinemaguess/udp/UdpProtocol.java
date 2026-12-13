
package cinemaguess.udp;

import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.json.JSONObject;

public class UdpProtocol {

    private static final int CHUNK_SIZE = 1200;
    private static final int HEADER_SIZE = 16;
    private static final int MAGIC = 0x43475544;
    private static final int MAX_FRAGMENTS = 2048;
    private static final int TIMEOUT = 5000;

    private static final AtomicInteger MESSAGE_ID =
        new AtomicInteger(new Random().nextInt());

    // Mensaje recibido y direccion del remitente.

    public static class ReceivedMessage {

        public final JSONObject json;
        public final InetAddress address;
        public final int port;

        public ReceivedMessage(
                JSONObject json,
                InetAddress address,
                int port) {

            this.json = json;
            this.address = address;
            this.port = port;
        }
    }

    // Almacenamiento temporal de fragmentos.

    private static class Assembly {

        final byte[][] fragments;
        final long created;
        int received;

        Assembly(int total) {

            fragments = new byte[total][];
            created = System.currentTimeMillis();
            received = 0;
        }
    }

    private final Map<String, Assembly> assemblies =
        new HashMap<>();

    // ==========================================
    // ENVIAR MENSAJE JSON
    // ==========================================

    public static void send(
            DatagramSocket socket,
            JSONObject json,
            InetAddress address,
            int port) throws IOException {

        byte[] data = json.toString()
            .getBytes(StandardCharsets.UTF_8);

        int messageId = MESSAGE_ID.incrementAndGet();

        int total = Math.max(1,
            (data.length + CHUNK_SIZE - 1)
                / CHUNK_SIZE);

        if (total > MAX_FRAGMENTS) {

            throw new IOException(
                "Mensaje demasiado grande");
        }

        for (int index = 0; index < total; index++) {

            int offset = index * CHUNK_SIZE;

            int length = Math.min(
                CHUNK_SIZE,
                data.length - offset);

            ByteBuffer buffer = ByteBuffer.allocate(
                HEADER_SIZE + length);

            buffer.putInt(MAGIC);
            buffer.putInt(messageId);
            buffer.putInt(index);
            buffer.putInt(total);

            buffer.put(data, offset, length);

            byte[] packetData = buffer.array();

            DatagramPacket packet =
                new DatagramPacket(
                    packetData,
                    packetData.length,
                    address,
                    port);

            socket.send(packet);

            // Evitar saturar el receptor.

            if (total > 1) {

                try {

                    Thread.sleep(2);

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    throw new IOException(
                        "Envio interrumpido", e);
                }
            }
        }

        if (total > 1) {

            System.out.println(
                "Mensaje UDP enviado: "
                + data.length + " bytes, "
                + total + " fragmentos.");
        }
    }

    // ==========================================
    // RECIBIR Y RECONSTRUIR MENSAJE JSON
    // ==========================================

    public ReceivedMessage receive(
            DatagramSocket socket) throws IOException {

        byte[] buffer =
            new byte[HEADER_SIZE + CHUNK_SIZE + 1];

        while (true) {

            cleanExpiredMessages();

            DatagramPacket packet =
                new DatagramPacket(
                    buffer, buffer.length);

            socket.receive(packet);

            if (packet.getLength() < HEADER_SIZE ||
                packet.getLength() >
                    HEADER_SIZE + CHUNK_SIZE) {

                continue;
            }

            ByteBuffer reader = ByteBuffer.wrap(
                packet.getData(),
                packet.getOffset(),
                packet.getLength());

            int magic = reader.getInt();

            if (magic != MAGIC) {
                continue;
            }

            int messageId = reader.getInt();
            int index = reader.getInt();
            int total = reader.getInt();

            if (total <= 0 ||
                total > MAX_FRAGMENTS ||
                index < 0 ||
                index >= total) {

                continue;
            }

            byte[] fragment =
                new byte[reader.remaining()];

            reader.get(fragment);

            String key =
                packet.getAddress().getHostAddress()
                + ":" + packet.getPort()
                + ":" + messageId;

            Assembly assembly = assemblies.get(key);

            if (assembly == null) {

                if (assemblies.size() >= 64) {
                    continue;
                }

                assembly = new Assembly(total);

                assemblies.put(key, assembly);
            }

            if (assembly.fragments.length != total) {
                continue;
            }

            // Ignorar fragmentos duplicados.

            if (assembly.fragments[index] == null) {

                assembly.fragments[index] = fragment;

                assembly.received++;
            }

            // Reconstruir cuando llegan todos.

            if (assembly.received == total) {

                ByteArrayOutputStream result =
                    new ByteArrayOutputStream();

                for (byte[] part :
                        assembly.fragments) {

                    result.write(part);
                }

                assemblies.remove(key);

                String text = new String(
                    result.toByteArray(),
                    StandardCharsets.UTF_8);

                if (total > 1) {

                    System.out.println(
                        "Mensaje UDP reconstruido: "
                        + total + " fragmentos.");
                }

                try {

                    JSONObject json =
                        new JSONObject(text);

                    return new ReceivedMessage(
                        json,
                        packet.getAddress(),
                        packet.getPort());

                } catch (org.json.JSONException e) {

                    System.err.println(
                        "Mensaje JSON invalido");
                }
            }
        }
    }

    // ==========================================
    // ELIMINAR MENSAJES INCOMPLETOS
    // ==========================================

    private void cleanExpiredMessages() {

        long now = System.currentTimeMillis();

        assemblies.entrySet().removeIf(
            entry ->
                now - entry.getValue().created
                    > TIMEOUT);
    }
}
