
package cinemaguess.udp;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.io.ByteArrayInputStream;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class ImageUtils {

    public static String encodeImage(String imagePath) {

        try {

            Path path = Path.of(imagePath);

            if (!Files.isRegularFile(path)) {

                System.err.println(
                    "Imagen no encontrada: " + imagePath);

                return "";
            }

            byte[] imageBytes = Files.readAllBytes(path);

            return Base64.getEncoder()
                    .encodeToString(imageBytes);

        } catch (IOException e) {

            System.err.println(
                "Error al leer imagen: " + e.getMessage());

            return "";
        }
    }

    public static BufferedImage decodeImage(String base64) {

        if (base64 == null || base64.isBlank()) {

            return null;
        }

        try {

            byte[] imageBytes = Base64.getDecoder()
                    .decode(base64);

            return ImageIO.read(
                new ByteArrayInputStream(imageBytes));

        } catch (IOException | IllegalArgumentException e) {

            System.err.println(
                "Error al decodificar imagen: "
                + e.getMessage());

            return null;
        }
    }
}
