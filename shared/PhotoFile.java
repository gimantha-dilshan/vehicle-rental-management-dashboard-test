import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

// Turns a picture file into bytes for the database, and bytes back into a picture
public class PhotoFile {
    private static final int MAX_SIZE = 800; // pixels on the longest side

    /** Reads a JPG or PNG and makes it small enough for the database. */
    public static byte[] prepare(File file) {
        try {
            BufferedImage original = ImageIO.read(file);
            if (original != null) {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                ImageIO.write(shrink(original), "jpg", output);
                return output.toByteArray();
            }
        } catch (IOException ex) {
            // same message as for a file that is not a picture
        }
        throw new IllegalArgumentException("This file could not be read as a picture. Choose a JPG or PNG photo.");
    }

    /** Returns null if the bytes are not a picture. */
    public static BufferedImage read(byte[] photo) {
        try {
            return photo == null ? null : ImageIO.read(new ByteArrayInputStream(photo));
        } catch (IOException ex) {
            return null;
        }
    }

    private static BufferedImage shrink(BufferedImage image) {
        double scale = Math.min(1, (double) MAX_SIZE / Math.max(image.getWidth(), image.getHeight()));
        int width = Math.max(1, (int) Math.round(image.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(image.getHeight() * scale));
        // Halve big camera photos step by step, which keeps them sharp
        while (image.getWidth() / 2 > width && image.getHeight() / 2 > height) {
            image = resize(image, image.getWidth() / 2, image.getHeight() / 2);
        }
        return resize(image, width, height);
    }

    private static BufferedImage resize(BufferedImage image, int width, int height) {
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(image, 0, 0, width, height, Color.WHITE, null);
        g.dispose();
        return result;
    }
}
