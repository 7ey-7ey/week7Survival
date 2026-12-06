package week7.ui;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;

/**
 * AssetLoader loads illustrations without letting a missing file crash a game.
 *
 * Images are first looked up inside the JAR (for example /images/map/campus.png).
 * During development, resources/images is used as a fallback. All scaling keeps
 * the original aspect ratio and letterboxes the remaining space.
 */
public class AssetLoader {

    public static BufferedImage load(String relativePath) {
        String clean = relativePath.startsWith("/") ? relativePath.substring(1) : relativePath;
        try {
            InputStream stream = AssetLoader.class.getResourceAsStream("/images/" + clean);
            if (stream != null) {
                try {
                    return ImageIO.read(stream);
                } finally {
                    stream.close();
                }
            }
            File file = new File("resources/images", clean);
            if (file.isFile()) {
                return ImageIO.read(file);
            }
        } catch (Exception ignored) {
            // Optional art must never stop the game from launching.
        }
        return null;
    }

    /**
     * Scale an image to fit inside width x height while preserving its shape.
     * The returned image has a transparent border where the ratios differ.
     */
    public static BufferedImage fit(BufferedImage source, int width, int height) {
        if (source == null || width <= 0 || height <= 0) {
            return null;
        }
        BufferedImage result = new BufferedImage(width, height,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        double scale = Math.min(width / (double) source.getWidth(),
                height / (double) source.getHeight());
        int drawWidth = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int drawHeight = Math.max(1, (int) Math.round(source.getHeight() * scale));
        int x = (width - drawWidth) / 2;
        int y = (height - drawHeight) / 2;
        g.drawImage(source, x, y, drawWidth, drawHeight, null);
        g.dispose();
        return result;
    }

    /** Draw a rounded fallback illustration when an optional image is absent. */
    public static void drawFallback(Graphics2D g, int x, int y, int width, int height,
                                    String title) {
        java.awt.Paint oldPaint = g.getPaint();
        g.setColor(new Color(0xD9, 0xE4, 0xD5));
        g.fillRoundRect(x, y, width, height, 20, 20);
        g.setColor(new Color(0x4A, 0x72, 0x61));
        g.fillRoundRect(x + width / 5, y + height / 3, width * 3 / 5,
                height * 2 / 5, 14, 14);
        g.setColor(new Color(0xF5, 0xEC, 0xDB));
        g.setFont(Theme.HEAD);
        g.drawString(title, x + width / 5 + 12, y + height / 2 + 6);
        g.setPaint(oldPaint);
    }
}
