package gui.components;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

import gui.Theme;

/**
 * Loads the photo of a wash package from assets/packages and keeps a neutral
 * placeholder when the file is missing, so a screen never fails over an image.
 */
public final class PackageImages {

    private static final Map<String, ImageIcon> CACHE = new HashMap<>();

    private PackageImages() {
    }

    /** The photo of a package, already scaled to the size the caller needs. */
    public static ImageIcon of(String packageId, int width, int height) {
        String key = packageId + "@" + width + "x" + height;
        ImageIcon cached = CACHE.get(key);
        if (cached == null) {
            cached = new ImageIcon(scaled(read(packageId), width, height));
            CACHE.put(key, cached);
        }
        return cached;
    }

    private static BufferedImage read(String packageId) {
        String name = packageId + ".jpg";
        InputStream stream = PackageImages.class.getResourceAsStream("/assets/packages/" + name);
        if (stream != null) {
            try {
                return ImageIO.read(stream);
            } catch (Exception ignored) {
                // fall through to the file next to the project
            } finally {
                try {
                    stream.close();
                } catch (Exception ignored) {
                    // nothing to do
                }
            }
        }
        String[] folders = {"assets/packages/", "../assets/packages/", "../../assets/packages/"};
        for (String folder : folders) {
            File file = new File(folder + name);
            if (file.isFile()) {
                try {
                    return ImageIO.read(file);
                } catch (Exception ignored) {
                    // try the next place
                }
            }
        }
        return null;
    }

    private static BufferedImage scaled(BufferedImage source, int width, int height) {
        BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (source == null) {
            g.setColor(new Color(0xF1, 0xEC, 0xE3));
            g.fillRect(0, 0, width, height);
            g.setColor(Theme.BORDER);
            g.drawRect(0, 0, width - 1, height - 1);
            g.setColor(Theme.MUTED);
            g.setFont(new Font("Tahoma", Font.PLAIN, 11));
            String text = "No photo";
            int textWidth = g.getFontMetrics().stringWidth(text);
            g.drawString(text, (width - textWidth) / 2, height / 2 + 4);
        } else {
            g.drawImage(cover(source, width, height), 0, 0, null);
        }
        g.dispose();
        return canvas;
    }

    /** Cuts the photo to the asked shape, keeping the middle of the picture. */
    private static Image cover(BufferedImage source, int width, int height) {
        double wanted = (double) width / height;
        double actual = (double) source.getWidth() / source.getHeight();
        if (actual > wanted) {
            int cropWidth = (int) Math.round(source.getHeight() * wanted);
            int x = (source.getWidth() - cropWidth) / 2;
            return source.getSubimage(x, 0, cropWidth, source.getHeight());
        }
        int cropHeight = (int) Math.round(source.getWidth() / wanted);
        int y = (source.getHeight() - cropHeight) / 2;
        return source.getSubimage(0, y, source.getWidth(), cropHeight);
    }
}
