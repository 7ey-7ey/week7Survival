package week7.ui;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** 读取 resources/images 里的图片：先从 JAR/classpath 找，再从项目文件夹找；找不到返回 null。 */
public class Images {
    private static final String[] EXTENSIONS = {".jpg", ".jpeg", ".png"};
    private static final Map<String, BufferedImage> CACHE = new HashMap<String, BufferedImage>();
    private static final Map<String, ImageIcon> ICONS = new HashMap<String, ImageIcon>();

    /** name 不带扩展名，例如 "locations/dorm"。 */
    public static BufferedImage get(String name) {
        if (CACHE.containsKey(name)) return CACHE.get(name);
        BufferedImage image = null;
        for (String ext : EXTENSIONS) {
            image = read(name + ext);
            if (image != null) break;
        }
        CACHE.put(name, image);
        return image;
    }

    /** 按比例缩放到不超过 w x h 的图标（缓存起来，避免每次刷新都重新缩放）；找不到图片返回 null。 */
    public static ImageIcon icon(String name, int w, int h) {
        String key = name + "@" + w + "x" + h;
        if (!ICONS.containsKey(key)) {
            BufferedImage image = get(name);
            ImageIcon icon = null;
            if (image != null) {
                double k = Math.min((double) w / image.getWidth(), (double) h / image.getHeight());
                icon = new ImageIcon(image.getScaledInstance((int) (image.getWidth() * k),
                        (int) (image.getHeight() * k), Image.SCALE_SMOOTH));
            }
            ICONS.put(key, icon);
        }
        return ICONS.get(key);
    }

    private static BufferedImage read(String path) {
        try {
            InputStream in = Images.class.getResourceAsStream("/images/" + path);
            if (in != null) {
                try {
                    return ImageIO.read(in);
                } finally {
                    in.close();
                }
            }
            File file = new File("resources/images/" + path);
            return file.isFile() ? ImageIO.read(file) : null;
        } catch (Exception e) {
            return null;
        }
    }
}
