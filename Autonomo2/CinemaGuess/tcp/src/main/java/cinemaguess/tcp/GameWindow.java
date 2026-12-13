
package cinemaguess.tcp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import org.json.JSONArray;

public class GameWindow extends JFrame {

    private static final Color BACKGROUND =
            new Color(17, 24, 39);

    private static final Color PANEL =
            new Color(31, 41, 55);

    private static final Color GOLD =
            new Color(251, 191, 36);

    private static final Color GREEN =
            new Color(22, 163, 74);

    private static final int IMAGE_SIZE = 190;

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;

    private boolean active = false;
    private boolean busy = false;

    private final JLabel playerLabel =
            new JLabel("Jugador: ");

    private final JLabel timeLabel =
            new JLabel("01:00", SwingConstants.CENTER);

    private final JLabel scoreLabel =
            new JLabel("0", SwingConstants.CENTER);

    private final JLabel correctLabel =
            new JLabel("0/3", SwingConstants.CENTER);

    private final JLabel imageLabel =
            new JLabel("?", SwingConstants.CENTER);

    private final JLabel clueNumberLabel =
            new JLabel("PISTA", SwingConstants.CENTER);

    private final JLabel clueLabel =
            new JLabel("Bienvenido a CinemaGuess",
                       SwingConstants.CENTER);

    private final JLabel messageLabel =
            new JLabel(" ", SwingConstants.CENTER);

    private final JTextField answerField =
            new JTextField();

    private final JButton answerButton =
            new JButton("RESPONDER");

    private final JButton moreButton =
            new JButton("Otra pista");

    private final JButton nextButton =
            new JButton("Siguiente");

    private final JButton leaderboardButton =
            new JButton("Marcador");

    private final JButton restartButton =
            new JButton("Jugar nuevamente");

    private final JButton exitButton =
            new JButton("Salir");

    private final Timer timer;

    public GameWindow(String host, int port) {

        setTitle("CinemaGuess - Cliente TCP");

        setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE);

        buildInterface();

        Rectangle screen = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();

        setSize(
            Math.min(760, screen.width),
            Math.min(650, screen.height)
        );

        setMinimumSize(new Dimension(
            Math.min(600, screen.width),
            Math.min(550, screen.height)
        ));

        setLocationRelativeTo(null);

        timer = new Timer(1000, e -> {

            if (active && !busy) {

                sendRequest(
                    new JSONObject().put("type", "status"));
            }
        });

        answerButton.addActionListener(e -> guess());

        answerField.addActionListener(e -> guess());

        moreButton.addActionListener(e ->
            sendRequest(
                new JSONObject().put("type", "more")));

        nextButton.addActionListener(e ->
            sendRequest(
                new JSONObject().put("type", "next")));

        leaderboardButton.addActionListener(e ->
            sendRequest(
                new JSONObject().put("type", "leaderboard")));

        restartButton.addActionListener(e ->
            sendRequest(
                new JSONObject().put("type", "restart")));

        exitButton.addActionListener(e -> closeGame());

        addWindowListener(new java.awt.event.WindowAdapter() {

            @Override
            public void windowClosing(
                    java.awt.event.WindowEvent e) {

                closeGame();
            }
        });

        updateButtons();

        setVisible(true);

        connect(host, port);
    }

    // ==========================================
    // CONSTRUCCION DE LA INTERFAZ GRAFICA
    // ==========================================

    private void buildInterface() {

        JPanel root = new JPanel(new BorderLayout(6, 6));

        root.setBackground(BACKGROUND);

        root.setBorder(new EmptyBorder(8, 15, 8, 15));

        setContentPane(root);

        // ENCABEZADO

        JPanel header = new JPanel();

        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS));

        header.setBackground(BACKGROUND);

        JLabel title = new JLabel("CINEMAGUESS");

        title.setFont(
            new Font("Arial", Font.BOLD, 30));

        title.setForeground(GOLD);

        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle =
            new JLabel("Cuanto sabes de cine?");

        subtitle.setForeground(Color.LIGHT_GRAY);

        subtitle.setFont(
            new Font("Arial", Font.PLAIN, 14));

        subtitle.setAlignmentX(
            Component.CENTER_ALIGNMENT);

        playerLabel.setForeground(Color.WHITE);

        playerLabel.setAlignmentX(
            Component.CENTER_ALIGNMENT);

        header.add(title);
        header.add(subtitle);
        header.add(Box.createVerticalStrut(5));
        header.add(playerLabel);

        root.add(header, BorderLayout.NORTH);

        // PANEL CENTRAL

        JPanel center = new JPanel(new BorderLayout(6, 6));

        center.setBackground(BACKGROUND);

        JPanel stats = new JPanel(new GridLayout(1, 3, 8, 0));

        stats.setBackground(BACKGROUND);

        stats.add(statCard("TIEMPO", timeLabel));
        stats.add(statCard("PUNTOS", scoreLabel));
        stats.add(statCard("ACIERTOS", correctLabel));

        center.add(stats, BorderLayout.NORTH);

        // PANEL DE IMAGENES Y PISTAS

        JPanel visual = new JPanel();

        visual.setLayout(
            new BoxLayout(visual, BoxLayout.Y_AXIS));

        visual.setBackground(PANEL);

        visual.setBorder(
            new EmptyBorder(5, 10, 5, 10));

        imageLabel.setForeground(GOLD);

        imageLabel.setFont(
            new Font("Arial", Font.BOLD, 60));

        imageLabel.setAlignmentX(
            Component.CENTER_ALIGNMENT);

        imageLabel.setPreferredSize(
            new Dimension(IMAGE_SIZE, IMAGE_SIZE));

        imageLabel.setMinimumSize(
            new Dimension(IMAGE_SIZE, IMAGE_SIZE));

        imageLabel.setMaximumSize(
            new Dimension(IMAGE_SIZE, IMAGE_SIZE));

        clueNumberLabel.setForeground(GOLD);

        clueNumberLabel.setFont(
            new Font("Arial", Font.BOLD, 12));

        clueNumberLabel.setAlignmentX(
            Component.CENTER_ALIGNMENT);

        clueLabel.setForeground(Color.WHITE);

        clueLabel.setFont(
            new Font("Arial", Font.BOLD, 16));

        clueLabel.setAlignmentX(
            Component.CENTER_ALIGNMENT);

        messageLabel.setForeground(Color.LIGHT_GRAY);

        messageLabel.setFont(
            new Font("Arial", Font.PLAIN, 12));

        messageLabel.setAlignmentX(
            Component.CENTER_ALIGNMENT);

        visual.add(imageLabel);
        visual.add(Box.createVerticalStrut(4));
        visual.add(clueNumberLabel);
        visual.add(Box.createVerticalStrut(4));
        visual.add(clueLabel);
        visual.add(Box.createVerticalStrut(4));
        visual.add(messageLabel);

        JScrollPane visualScroll = new JScrollPane(visual);

        visualScroll.setBorder(null);

        visualScroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        visualScroll.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        visualScroll.getViewport().setBackground(PANEL);

        center.add(visualScroll, BorderLayout.CENTER);

        root.add(center, BorderLayout.CENTER);

        // PANEL DE CONTROLES

        JPanel controls = new JPanel();

        controls.setLayout(
            new BoxLayout(controls, BoxLayout.Y_AXIS));

        controls.setBackground(BACKGROUND);

        answerField.setFont(
            new Font("Arial", Font.PLAIN, 16));

        answerField.setPreferredSize(
            new Dimension(500, 30));

        answerField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 30));

        answerField.setAlignmentX(
            Component.CENTER_ALIGNMENT);

        controls.add(answerField);
        controls.add(Box.createVerticalStrut(5));

        styleButton(answerButton, GREEN);

        answerButton.setAlignmentX(
            Component.CENTER_ALIGNMENT);

        answerButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 32));

        controls.add(answerButton);
        controls.add(Box.createVerticalStrut(5));

        // BOTONES PRINCIPALES

        JPanel buttons =
            new JPanel(new GridLayout(1, 3, 6, 0));

        buttons.setBackground(BACKGROUND);

        styleButton(moreButton, PANEL);
        styleButton(nextButton, PANEL);
        styleButton(leaderboardButton, PANEL);

        buttons.add(moreButton);
        buttons.add(nextButton);
        buttons.add(leaderboardButton);

        controls.add(buttons);
        controls.add(Box.createVerticalStrut(5));

        // BOTONES FINALES

        JPanel finalButtons =
            new JPanel(new GridLayout(1, 2, 6, 0));

        finalButtons.setBackground(BACKGROUND);

        styleButton(restartButton, GREEN);

        styleButton(exitButton,
            new Color(153, 27, 27));

        finalButtons.add(restartButton);
        finalButtons.add(exitButton);

        controls.add(finalButtons);

        JLabel footer = new JLabel(
            "CinemaGuess | Java Swing | TCP/IP",
            SwingConstants.CENTER);

        footer.setForeground(Color.LIGHT_GRAY);

        footer.setFont(
            new Font("Arial", Font.PLAIN, 11));

        footer.setAlignmentX(
            Component.CENTER_ALIGNMENT);

        controls.add(Box.createVerticalStrut(5));
        controls.add(footer);

        root.add(controls, BorderLayout.SOUTH);
    }

    // ==========================================
    // TARJETAS DE ESTADISTICAS
    // ==========================================

    private JPanel statCard(
            String title, JLabel value) {

        JPanel card = new JPanel(new BorderLayout());

        card.setBackground(PANEL);

        card.setBorder(
            new EmptyBorder(5, 8, 5, 8));

        JLabel label =
            new JLabel(title, SwingConstants.CENTER);

        label.setForeground(Color.LIGHT_GRAY);

        label.setFont(
            new Font("Arial", Font.BOLD, 11));

        value.setForeground(GOLD);

        value.setFont(
            new Font("Arial", Font.BOLD, 26));

        card.add(label, BorderLayout.NORTH);

        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // ==========================================
    // ESTILO DE LOS BOTONES
    // ==========================================

    private void styleButton(
            JButton button, Color color) {

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFont(
            new Font("Arial", Font.BOLD, 12));

        button.setFocusPainted(false);

        button.setOpaque(true);

        button.setBorder(
            new EmptyBorder(7, 8, 7, 8));

        button.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR));
    }

    // ==========================================
    // CONEXION CON EL SERVIDOR TCP
    // ==========================================

    private void connect(String host, int port) {

        busy = true;
        updateButtons();

        new SwingWorker<JSONObject, Void>() {

            @Override
            protected JSONObject doInBackground()
                    throws Exception {

                socket = new Socket();

                socket.connect(
                    new InetSocketAddress(host, port),
                    5000);

                socket.setSoTimeout(10000);

                input = new BufferedReader(
                    new InputStreamReader(
                        socket.getInputStream(),
                        StandardCharsets.UTF_8));

                output = new PrintWriter(
                    new OutputStreamWriter(
                        socket.getOutputStream(),
                        StandardCharsets.UTF_8), true);

                return receive();
            }

            @Override
            protected void done() {

                busy = false;

                try {

                    JSONObject welcome = get();

                    String player =
                        JOptionPane.showInputDialog(
                            GameWindow.this,
                            "Ingresa tu nombre:",
                            "CinemaGuess",
                            JOptionPane.QUESTION_MESSAGE);

                    if (player == null ||
                            player.trim().isEmpty()) {

                        closeGame();
                        return;
                    }

                    JSONObject request = new JSONObject();

                    request.put("type", "start");
                    request.put("player", player.trim());

                    sendRequest(request);

                } catch (Exception e) {

                    connectionError(e);
                }
            }

        }.execute();
    }

    // ==========================================
    // RECEPCION DE MENSAJES JSON
    // ==========================================

    private JSONObject receive() throws IOException {

        String line = input.readLine();

        if (line == null) {

            throw new EOFException(
                "El servidor cerro la conexion");
        }

        return new JSONObject(line);
    }

    // ==========================================
    // ENVIAR RESPUESTA DEL JUGADOR
    // ==========================================

    private void guess() {

        if (!active || busy) {
            return;
        }

        String answer = answerField.getText().trim();

        if (answer.isEmpty()) {

            messageLabel.setText(
                "Escribe el nombre del personaje");

            return;
        }

        JSONObject request = new JSONObject();

        request.put("type", "guess");
        request.put("answer", answer);

        answerField.setText("");

        sendRequest(request);
    }

    // ==========================================
    // ENVIO DE SOLICITUDES AL SERVIDOR
    // ==========================================

    private void sendRequest(JSONObject request) {

        if (busy || socket == null ||
                socket.isClosed()) {

            return;
        }

        busy = true;

        updateButtons();

        new SwingWorker<JSONObject, Void>() {

            @Override
            protected JSONObject doInBackground()
                    throws Exception {

                output.println(request.toString());

                if (output.checkError()) {

                    throw new IOException(
                        "Error al enviar la solicitud");
                }

                return receive();
            }

            @Override
            protected void done() {

                busy = false;

                try {

                    JSONObject response = get();

                    processResponse(response,
                        request.optString("type"));

                } catch (Exception e) {

                    connectionError(e);

                } finally {

                    updateButtons();

                    if (active &&
                        !"status".equals(request.optString("type"))) {

                        answerField.requestFocusInWindow();
                    }
                }
            }

        }.execute();
    }

    // ==========================================
    // PROCESAMIENTO DE RESPUESTAS DEL SERVIDOR
    // ==========================================

    private void processResponse(
            JSONObject response, String requestType) {

        String type = response.optString("type");

        if ("game".equals(type) ||
                "result".equals(type)) {

            playerLabel.setText(
                "Jugador: " + response.optString("player"));

            int seconds = Math.max(0,
                response.optInt("remainingTime"));

            timeLabel.setText(
                String.format("%02d:%02d",
                    seconds / 60, seconds % 60));

            timeLabel.setForeground(
                seconds <= 10 ? Color.RED : GOLD);

            scoreLabel.setText(
                String.valueOf(response.optInt("score")));

            correctLabel.setText(
                response.optInt("correctAnswers") + "/3");

            if (response.has("clue")) {

                clueLabel.setText(
                    response.optString("clue"));

                clueNumberLabel.setText(
                    "PISTA " +
                    response.optInt("clueNumber") +
                    " DE " +
                    response.optInt("totalClues"));
            }

            if (!"status".equals(requestType) ||
                    "result".equals(type)) {

                messageLabel.setText(
                    response.optString("message", " "));
            }

            if (response.has("imageBase64")) {

                showImage(
                    response.optString("imageBase64"));
            }

            if ("result".equals(type)) {

                active = false;

                timer.stop();

                boolean won =
                    response.optBoolean("won",
                        response.optInt("correctAnswers") >= 3);

                clueNumberLabel.setText(
                    "PARTIDA FINALIZADA");

                clueLabel.setText(
                    won ? "FELICITACIONES, GANASTE!"
                        : "HAS PERDIDO LA PARTIDA");

                clueLabel.setForeground(
                    won ? GOLD : Color.RED);

                messageLabel.setText(
                    response.optString("message", " "));

                answerField.setText("");

            } else {

                active = true;

                clueLabel.setForeground(Color.WHITE);

                if (!timer.isRunning()) {
                    timer.start();
                }
            }

        } else if ("leaderboard".equals(type)) {

            timer.stop();

            showLeaderboard(
                response.optJSONArray("entries"));

            if (active) {
                timer.start();
            }

        } else if ("bye".equals(type)) {

            active = false;

            timer.stop();

            closeSocket();

            dispose();

        } else {

            messageLabel.setText(
                response.optString("message"));
        }
    }

    // ==========================================
    // DECODIFICACION DE IMAGENES BASE64
    // ==========================================

    private void showImage(String base64) {

        BufferedImage image =
            ImageUtils.decodeImage(base64);

        if (image == null) {

            imageLabel.setIcon(null);
            imageLabel.setText("?");

            return;
        }

        double scale = Math.min(
            (double) IMAGE_SIZE / image.getWidth(),
            (double) IMAGE_SIZE / image.getHeight());

        int width = Math.max(1,
            (int) (image.getWidth() * scale));

        int height = Math.max(1,
            (int) (image.getHeight() * scale));

        Image resized = image.getScaledInstance(
            width, height, Image.SCALE_SMOOTH);

        imageLabel.setText("");

        imageLabel.setIcon(new ImageIcon(resized));
    }

    // ==========================================
    // MARCADOR DE PUNTUACIONES
    // ==========================================

    private void showLeaderboard(JSONArray entries) {

        StringBuilder text = new StringBuilder();

        text.append("MARCADOR GENERAL\n");
        text.append("============================\n\n");

        if (entries == null || entries.length() == 0) {

            text.append("No existen puntuaciones.");

        } else {

            for (int i = 0; i < entries.length(); i++) {

                JSONObject entry =
                    entries.getJSONObject(i);

                text.append(i + 1)
                    .append(". ")
                    .append(entry.optString("player"))
                    .append(" - ")
                    .append(entry.optInt("score"))
                    .append(" puntos - ")
                    .append(entry.optBoolean("won")
                        ? "Victoria" : "Derrota")
                    .append("\n");
            }
        }

        JTextArea area =
            new JTextArea(text.toString(), 12, 35);

        area.setEditable(false);

        area.setBackground(PANEL);

        area.setForeground(Color.WHITE);

        area.setFont(
            new Font("Monospaced", Font.PLAIN, 13));

        area.setBorder(
            new EmptyBorder(10, 10, 10, 10));

        JOptionPane.showMessageDialog(
            this,
            new JScrollPane(area),
            "Marcador de CinemaGuess",
            JOptionPane.INFORMATION_MESSAGE);
    }

    // ==========================================
    // CONTROL DE BOTONES
    // ==========================================

    private void updateButtons() {

        boolean connected =
            socket != null &&
            socket.isConnected() &&
            !socket.isClosed();

        answerButton.setEnabled(
            connected && active && !busy);

        answerField.setEnabled(
            connected && active);

        moreButton.setEnabled(
            connected && active && !busy);

        nextButton.setEnabled(
            connected && active && !busy);

        leaderboardButton.setEnabled(
            connected && !busy);

        restartButton.setEnabled(
            connected && !active && !busy);

        exitButton.setEnabled(!busy);
    }

    // ==========================================
    // CONTROL DE ERRORES
    // ==========================================

    private void connectionError(Exception e) {

        active = false;

        timer.stop();

        closeSocket();

        JOptionPane.showMessageDialog(
            this,
            "Error de comunicacion: " + e.getMessage(),
            "CinemaGuess",
            JOptionPane.ERROR_MESSAGE);

        updateButtons();
    }

    // ==========================================
    // CIERRE DEL SOCKET
    // ==========================================

    private void closeSocket() {

        try {

            if (socket != null) {
                socket.close();
            }

        } catch (IOException e) {

            System.err.println(e.getMessage());
        }
    }

    // ==========================================
    // SALIR DEL JUEGO
    // ==========================================

    private void closeGame() {

        if (busy) {
            return;
        }

        active = false;

        timer.stop();

        if (output != null && socket != null &&
                !socket.isClosed()) {

            output.println(
                new JSONObject()
                    .put("type", "quit").toString());
        }

        closeSocket();

        dispose();
    }

    // ==========================================
    // METODO PRINCIPAL
    // ==========================================

    public static void main(String[] args) {

        String host = args.length > 0
            ? args[0] : "localhost";

        int port = args.length > 1
            ? Integer.parseInt(args[1]) : 8080;

        SwingUtilities.invokeLater(() ->
            new GameWindow(host, port));
    }
}
