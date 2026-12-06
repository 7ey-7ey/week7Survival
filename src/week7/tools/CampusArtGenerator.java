package week7.tools;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

/**
 * CampusArtGenerator creates the original PNG illustrations used by the game.
 *
 * The project does not depend on external artwork. Running this class writes
 * every file under resources/images. The game still runs if these files are
 * deleted: each UI panel has a Java2D fallback.
 */
public class CampusArtGenerator {

    private static final Color CREAM = new Color(0xF7, 0xF0, 0xDF);
    private static final Color INK = new Color(0x26, 0x3B, 0x34);
    private static final Color SAGE = new Color(0x84, 0xA8, 0x86);
    private static final Color FOREST = new Color(0x35, 0x66, 0x56);

    public static void main(String[] args) throws Exception {
        File root = new File(args.length > 0 ? args[0] : "resources/images");
        makeFolder(root, "map");
        makeFolder(root, "characters");
        makeFolder(root, "buildings");
        makeFolder(root, "locations");
        makeFolder(root, "events");
        makeFolder(root, "ui");

        save(drawCampusMap(), new File(root, "map/campus.png"));
        save(drawPortrait(), new File(root, "characters/student_portrait.png"));

        save(drawDormitory(), new File(root, "locations/dorm.png"));
        save(drawLibrary(), new File(root, "locations/library.png"));
        save(drawGym(), new File(root, "locations/gym.png"));
        save(drawAcademic(), new File(root, "locations/academic.png"));
        save(drawDining(), new File(root, "locations/dining.png"));
        save(drawStudentCenter(), new File(root, "locations/student.png"));
        save(drawOutdoor(), new File(root, "locations/outdoor.png"));

        save(drawEventArtwork(0), new File(root, "events/study.png"));
        save(drawEventArtwork(1), new File(root, "events/lecture.png"));
        save(drawEventArtwork(2), new File(root, "events/social.png"));
        save(drawEventArtwork(3), new File(root, "events/night.png"));
        save(drawCampusSeal(), new File(root, "ui/campus_seal.png"));
        System.out.println("Campus artwork written to " + root.getAbsolutePath());
    }

    private static void makeFolder(File root, String name) {
        File folder = new File(root, name);
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    private static void save(BufferedImage image, File file) throws Exception {
        ImageIO.write(image, "png", file);
    }

    private static Graphics2D graphics(BufferedImage image) {
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }

    private static BufferedImage drawCampusMap() {
        BufferedImage image = new BufferedImage(1400, 960, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = graphics(image);
        g.scale(1.4, 1.4);

        g.setPaint(new GradientPaint(0, 0, new Color(0xD9, 0xE8, 0xD0),
                0, 680, new Color(0xB8, 0xD1, 0xAE)));
        g.fillRect(0, 0, 1000, 680);

        drawCampusTexture(g);
        drawWater(g, 390, 45, 245, 145);
        drawRoadNetwork(g);
        drawAllTrees(g);

        drawDormitoryBuilding(g, 65, 80);
        drawLibraryBuilding(g, 60, 315);
        drawGymBuilding(g, 80, 520);
        drawAcademicBuilding(g, 665, 75);
        drawDiningBuilding(g, 710, 320);
        drawStudentBuilding(g, 640, 520);
        drawOutdoorPavilion(g, 455, 445);

        // Soft vignette gives the map depth without making the buildings muddy.
        g.setColor(new Color(24, 53, 43, 42));
        g.setStroke(new BasicStroke(34));
        g.drawRoundRect(-16, -16, 1032, 712, 60, 60);
        g.dispose();
        return image;
    }

    private static void drawCampusTexture(Graphics2D g) {
        Random random = new Random(17);
        for (int i = 0; i < 520; i++) {
            int x = random.nextInt(1000);
            int y = random.nextInt(680);
            int size = 1 + random.nextInt(4);
            g.setColor(new Color(50, 105, 70, 10 + random.nextInt(12)));
            g.fillOval(x, y, size, size);
        }
    }

    private static void drawWater(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(80, 132, 135, 45));
        g.fillOval(x + 8, y + 12, w, h);
        g.setPaint(new GradientPaint(x, y, new Color(0x9B, 0xCD, 0xCB),
                x, y + h, new Color(0x74, 0xB3, 0xB7)));
        g.fillOval(x, y, w, h);
        g.setColor(new Color(255, 255, 255, 65));
        g.setStroke(new BasicStroke(2));
        for (int i = 0; i < 4; i++) {
            g.drawArc(x + 30 + i * 35, y + 40 + i * 12, 100, 38, 8, 160);
        }
        g.setColor(new Color(0x77, 0x98, 0x74));
        for (int i = 0; i < 15; i++) {
            g.fillOval(x + 20 + (i * 47) % (w - 40), y + h - 12, 10, 7);
        }
    }

    private static void drawRoadNetwork(Graphics2D g) {
        g.setStroke(new BasicStroke(42, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0xB9, 0xB3, 0x9D));
        g.drawLine(505, 210, 505, 350);
        g.drawLine(505, 350, 505, 485);
        g.drawLine(295, 350, 505, 350);
        g.drawLine(505, 350, 665, 350);
        g.drawLine(505, 350, 280, 210);
        g.drawLine(505, 350, 655, 210);
        g.drawLine(505, 350, 300, 515);
        g.drawLine(505, 350, 610, 510);
        g.drawLine(505, 350, 505, 420);

        g.setStroke(new BasicStroke(34, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0xE7, 0xDB, 0xC3));
        g.drawLine(505, 210, 505, 350);
        g.drawLine(505, 350, 505, 485);
        g.drawLine(295, 350, 505, 350);
        g.drawLine(505, 350, 665, 350);
        g.drawLine(505, 350, 280, 210);
        g.drawLine(505, 350, 655, 210);
        g.drawLine(505, 350, 300, 515);
        g.drawLine(505, 350, 610, 510);
        g.drawLine(505, 350, 505, 420);

        g.setColor(new Color(0x34, 0x6C, 0x59));
        g.fillOval(492, 337, 26, 26);
        g.setColor(new Color(0xF1, 0xE3, 0xC8));
        g.fillOval(499, 344, 12, 12);
    }

    private static void drawAllTrees(Graphics2D g) {
        int[][] trees = {
                {25, 250, 1}, {35, 470, 0}, {350, 80, 0}, {365, 270, 1},
                {345, 475, 0}, {620, 255, 0}, {935, 250, 1}, {925, 470, 0},
                {585, 430, 0}, {400, 555, 1}, {560, 565, 0}, {945, 45, 0}
        };
        for (int i = 0; i < trees.length; i++) {
            drawTree(g, trees[i][0], trees[i][1], trees[i][2] == 1);
        }
    }

    private static void drawTree(Graphics2D g, int x, int y, boolean large) {
        int r = large ? 25 : 19;
        g.setColor(new Color(35, 65, 45, 45));
        g.fillOval(x - r + 4, y + r - 5, r * 2, 12);
        g.setColor(new Color(0x76, 0x61, 0x49));
        g.fillRoundRect(x - 4, y, 8, r + 12, 6, 6);
        g.setColor(new Color(0x4F, 0x84, 0x62));
        g.fillOval(x - r, y - r, r * 2, r * 2);
        g.setColor(new Color(0x72, 0xA1, 0x73));
        g.fillOval(x - r + 7, y - r + 1, r, r);
        g.setColor(new Color(0xA3, 0xC2, 0x89));
        g.fillOval(x - 7, y - r + 4, 12, 10);
    }

    private static void drawDormitoryBuilding(Graphics2D g, int x, int y) {
        g.setColor(new Color(30, 56, 45, 45));
        g.fillRoundRect(x + 10, y + 16, 210, 130, 18, 18);
        g.setColor(new Color(0xD9, 0xB5, 0x91));
        g.fillRoundRect(x, y + 12, 215, 128, 16, 16);
        Path2D roof = new Path2D.Double();
        roof.moveTo(x - 8, y + 20);
        roof.lineTo(x + 40, y - 8);
        roof.lineTo(x + 178, y - 8);
        roof.lineTo(x + 224, y + 20);
        roof.closePath();
        g.setColor(new Color(0x9B, 0x66, 0x55));
        g.fill(roof);
        g.setColor(new Color(0xF8, 0xE1, 0xB6));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 5; col++) {
                g.fillRoundRect(x + 20 + col * 37, y + 30 + row * 29, 20, 16, 4, 4);
            }
        }
        g.setColor(new Color(0x67, 0x4C, 0x3F));
        g.fillRoundRect(x + 92, y + 105, 34, 35, 4, 4);
    }

    private static void drawLibraryBuilding(Graphics2D g, int x, int y) {
        g.setColor(new Color(30, 56, 45, 45));
        g.fillRoundRect(x + 10, y + 18, 260, 115, 18, 18);
        g.setColor(new Color(0xE5, 0xD4, 0xB7));
        g.fillRoundRect(x, y + 18, 265, 115, 16, 16);
        g.setColor(new Color(0xC5, 0xA4, 0x73));
        g.fillRect(x + 20, y + 34, 225, 8);
        for (int i = 0; i < 7; i++) {
            g.setColor(new Color(0xA8, 0xC8, 0xC8));
            g.fillRoundRect(x + 18 + i * 32, y + 55, 22, 58, 4, 4);
            g.setColor(new Color(0x72, 0x96, 0x91));
            g.fillRect(x + 28 + i * 32, y + 55, 2, 58);
        }
        g.setColor(new Color(0x75, 0x5A, 0x43));
        g.fillRoundRect(x + 111, y + 98, 42, 35, 4, 4);
        g.setColor(new Color(0xD7, 0xC1, 0x99));
        g.fillOval(x + 106, y - 2, 54, 34);
    }

    private static void drawGymBuilding(Graphics2D g, int x, int y) {
        g.setColor(new Color(30, 56, 45, 45));
        g.fillRoundRect(x + 8, y + 15, 265, 100, 18, 18);
        g.setColor(new Color(0xB9, 0xC8, 0xBA));
        g.fillRoundRect(x, y + 16, 275, 98, 16, 16);
        Path2D roof = new Path2D.Double();
        roof.moveTo(x + 3, y + 36);
        roof.quadTo(x + 75, y - 18, x + 138, y + 20);
        roof.quadTo(x + 205, y - 18, x + 272, y + 36);
        roof.closePath();
        g.setColor(new Color(0x72, 0x8E, 0x83));
        g.fill(roof);
        g.setColor(new Color(0xF2, 0xF0, 0xDB));
        for (int i = 0; i < 4; i++) {
            g.fillRoundRect(x + 24 + i * 62, y + 54, 43, 37, 7, 7);
        }
        g.setColor(new Color(0x45, 0x70, 0x68));
        g.fillRoundRect(x + 118, y + 82, 38, 32, 4, 4);
    }

    private static void drawAcademicBuilding(Graphics2D g, int x, int y) {
        g.setColor(new Color(30, 56, 45, 45));
        g.fillRoundRect(x + 13, y + 20, 275, 140, 18, 18);
        g.setColor(new Color(0xD7, 0xD4, 0xC7));
        g.fillRoundRect(x, y + 12, 280, 145, 16, 16);
        g.setColor(new Color(0x58, 0x7C, 0x74));
        g.fillRoundRect(x + 18, y + 30, 244, 84, 10, 10);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 8; col++) {
                g.setColor(new Color(0xA4, 0xCB, 0xC6, 170));
                g.fillRect(x + 25 + col * 29, y + 38 + row * 23, 19, 14);
            }
        }
        g.setColor(new Color(0xEF, 0xE3, 0xC7));
        g.fillRect(x + 18, y + 119, 244, 7);
        g.setColor(new Color(0x3B, 0x5F, 0x58));
        g.fillRoundRect(x + 118, y + 128, 44, 29, 4, 4);
    }

    private static void drawDiningBuilding(Graphics2D g, int x, int y) {
        g.setColor(new Color(30, 56, 45, 45));
        g.fillRoundRect(x + 10, y + 18, 220, 122, 18, 18);
        g.setColor(new Color(0xE1, 0xC9, 0x99));
        g.fillRoundRect(x, y + 18, 225, 118, 16, 16);
        Path2D roof = new Path2D.Double();
        roof.moveTo(x, y + 32);
        roof.lineTo(x + 28, y - 2);
        roof.lineTo(x + 196, y - 2);
        roof.lineTo(x + 225, y + 32);
        roof.closePath();
        g.setColor(new Color(0xC3, 0x80, 0x58));
        g.fill(roof);
        g.setColor(new Color(0xF9, 0xF0, 0xD8));
        for (int i = 0; i < 5; i++) {
            g.fillRoundRect(x + 18 + i * 41, y + 55, 27, 55, 6, 6);
        }
        g.setColor(new Color(0x8B, 0x62, 0x43));
        g.fillRoundRect(x + 91, y + 95, 42, 41, 4, 4);
    }

    private static void drawStudentBuilding(Graphics2D g, int x, int y) {
        g.setColor(new Color(30, 56, 45, 45));
        g.fillRoundRect(x + 9, y + 18, 270, 112, 20, 20);
        g.setColor(new Color(0xD4, 0xC7, 0xCB));
        g.fillRoundRect(x, y + 18, 270, 105, 18, 18);
        g.setColor(new Color(0x8C, 0x7B, 0x9A));
        g.fillOval(x + 15, y + 8, 240, 80);
        g.setColor(new Color(0xF5, 0xEB, 0xDB));
        g.fillOval(x + 46, y + 31, 178, 48);
        g.setColor(new Color(0x8A, 0x67, 0x5C));
        g.fillRoundRect(x + 116, y + 82, 40, 41, 4, 4);
        g.setColor(new Color(0x81, 0xA3, 0x90));
        g.fillOval(x + 226, y + 109, 30, 20);
    }

    private static void drawOutdoorPavilion(Graphics2D g, int x, int y) {
        g.setColor(new Color(38, 72, 49, 40));
        g.fillOval(x - 22, y + 35, 175, 54);
        g.setColor(new Color(0xC2, 0xD7, 0xA8));
        g.fillOval(x - 24, y + 28, 160, 46);
        g.setColor(new Color(0x84, 0x65, 0x45));
        for (int i = 0; i < 4; i++) {
            g.fillRoundRect(x + i * 38, y, 7, 62, 4, 4);
        }
        Path2D roof = new Path2D.Double();
        roof.moveTo(x - 15, y + 6);
        roof.lineTo(x + 20, y - 22);
        roof.lineTo(x + 120, y - 22);
        roof.lineTo(x + 145, y + 6);
        roof.closePath();
        g.setColor(new Color(0xA0, 0x6E, 0x53));
        g.fill(roof);
        g.setColor(new Color(0xB7, 0x8A, 0x63));
        g.fillRoundRect(x + 15, y + 48, 105, 10, 5, 5);
    }

    private static BufferedImage drawPortrait() {
        BufferedImage image = new BufferedImage(360, 420, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = graphics(image);
        g.setPaint(new GradientPaint(0, 0, new Color(0xDC, 0xE8, 0xD5),
                360, 420, new Color(0x7F, 0xA7, 0x99)));
        g.fillRect(0, 0, 360, 420);
        g.setColor(new Color(255, 255, 255, 38));
        g.fillOval(30, 30, 290, 290);
        g.setColor(new Color(0x2C, 0x4C, 0x43));
        g.fillRoundRect(84, 320, 192, 140, 74, 74);
        g.setColor(new Color(0xDB, 0x9B, 0x7A));
        g.fillOval(132, 92, 98, 126);
        g.setColor(new Color(0x3A, 0x2D, 0x2A));
        g.fillOval(119, 65, 124, 98);
        g.fillRoundRect(116, 102, 25, 97, 18, 18);
        g.fillRoundRect(219, 98, 24, 100, 18, 18);
        g.setColor(new Color(0xF3, 0xD2, 0xB3));
        g.fillOval(151, 135, 60, 68);
        g.setColor(new Color(0x38, 0x2C, 0x2A));
        g.fillOval(164, 161, 5, 7);
        g.fillOval(195, 161, 5, 7);
        g.setColor(new Color(0xB7, 0x6F, 0x60));
        g.drawArc(174, 179, 15, 10, 205, 130);
        g.setColor(new Color(0xF2, 0xE7, 0xD4));
        g.fillRoundRect(138, 335, 84, 85, 22, 22);
        g.setColor(new Color(0x36, 0x65, 0x56));
        g.setStroke(new BasicStroke(7));
        g.drawLine(180, 337, 180, 420);
        g.dispose();
        return image;
    }

    private static BufferedImage drawLibrary() {
        BufferedImage image = sceneBackground();
        Graphics2D g = graphics(image);
        g.setColor(new Color(0x5E, 0x47, 0x38));
        g.fillRect(30, 35, 700, 330);
        for (int shelf = 0; shelf < 5; shelf++) {
            int x = 48 + shelf * 136;
            g.setColor(new Color(0x85, 0x5D, 0x3F));
            g.fillRoundRect(x, 55, 118, 285, 12, 12);
            g.setColor(new Color(0x3B, 0x2E, 0x2A));
            for (int row = 0; row < 4; row++) {
                g.fillRoundRect(x + 9, 75 + row * 63, 100, 47, 6, 6);
                for (int book = 0; book < 9; book++) {
                    Color[] colors = {new Color(0xB6, 0x6D, 0x58),
                            new Color(0xD4, 0xB4, 0x79), new Color(0x67, 0x89, 0x78),
                            new Color(0x7D, 0x77, 0x9B)};
                    g.setColor(colors[(book + row) % colors.length]);
                    g.fillRect(x + 13 + book * 10, 80 + row * 63, 7, 37);
                }
            }
        }
        g.setColor(new Color(0xED, 0xD8, 0xAC));
        g.fillRoundRect(215, 340, 345, 34, 18, 18);
        drawLamp(g, 385, 24);
        g.dispose();
        return image;
    }

    private static BufferedImage drawDormitory() {
        BufferedImage image = sceneBackground();
        Graphics2D g = graphics(image);
        g.setColor(new Color(0xDE, 0xC7, 0xA8));
        g.fillRect(25, 25, 710, 355);
        g.setColor(new Color(0xF4, 0xED, 0xDE));
        g.fillRect(25, 250, 710, 130);
        g.setColor(new Color(0x8F, 0xB9, 0xC6));
        g.fillRoundRect(52, 55, 225, 155, 12, 12);
        g.setColor(new Color(0xEE, 0xF1, 0xDB));
        g.fillRoundRect(66, 69, 197, 127, 8, 8);
        g.setColor(new Color(0x92, 0x73, 0x58));
        g.fillRoundRect(310, 95, 320, 178, 24, 24);
        g.setColor(new Color(0xD9, 0x7D, 0x6F));
        g.fillRoundRect(337, 66, 266, 73, 35, 35);
        g.setColor(new Color(0xF7, 0xF2, 0xE7));
        g.fillRoundRect(340, 114, 260, 130, 30, 30);
        g.setColor(new Color(0x73, 0x57, 0x43));
        g.fillRoundRect(66, 260, 255, 20, 8, 8);
        g.fillRoundRect(78, 280, 14, 70, 4, 4);
        g.fillRoundRect(292, 280, 14, 70, 4, 4);
        g.setColor(new Color(0x55, 0x78, 0x6B));
        g.fillRoundRect(500, 265, 145, 48, 8, 8);
        g.dispose();
        return image;
    }

    private static BufferedImage drawGym() {
        BufferedImage image = sceneBackground();
        Graphics2D g = graphics(image);
        g.setColor(new Color(0xEA, 0xEC, 0xDF));
        g.fillRect(25, 25, 710, 365);
        g.setColor(new Color(0x6B, 0x8F, 0x80));
        g.fillRect(25, 25, 710, 16);
        g.setColor(new Color(0x81, 0xA9, 0xC5));
        g.fillRoundRect(55, 62, 235, 110, 10, 10);
        g.fillRoundRect(300, 62, 235, 110, 10, 10);
        g.fillRoundRect(545, 62, 150, 110, 10, 10);
        g.setColor(new Color(0x3E, 0x5C, 0x58));
        g.fillRoundRect(80, 284, 190, 48, 16, 16);
        g.fillRoundRect(88, 330, 22, 58, 6, 6);
        g.fillRoundRect(240, 330, 22, 58, 6, 6);
        g.setColor(new Color(0xB6, 0x72, 0x5E));
        g.fillRoundRect(345, 305, 150, 23, 10, 10);
        g.fillOval(330, 274, 45, 75);
        g.fillOval(465, 274, 45, 75);
        g.setColor(new Color(0x72, 0x65, 0x56));
        g.fillRoundRect(560, 275, 120, 15, 8, 8);
        g.fillRoundRect(560, 330, 120, 28, 10, 10);
        g.dispose();
        return image;
    }

    private static BufferedImage drawAcademic() {
        BufferedImage image = sceneBackground();
        Graphics2D g = graphics(image);
        g.setColor(new Color(0xF0, 0xEC, 0xE0));
        g.fillRect(20, 20, 720, 380);
        g.setColor(new Color(0x42, 0x6B, 0x62));
        g.fillRoundRect(45, 42, 670, 152, 12, 12);
        g.setColor(new Color(0xDB, 0xE8, 0xDF));
        g.fillRoundRect(60, 57, 640, 122, 8, 8);
        g.setColor(new Color(0x5F, 0x82, 0x75));
        g.fillRoundRect(88, 82, 230, 10, 4, 4);
        g.fillRoundRect(88, 111, 360, 8, 4, 4);
        g.fillRoundRect(88, 140, 285, 8, 4, 4);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 6; col++) {
                g.setColor(new Color(0x78, 0x75, 0x68));
                g.fillRoundRect(80 + col * 105, 240 + row * 52, 66, 31, 10, 10);
            }
        }
        g.setColor(new Color(0xB7, 0x8F, 0x62));
        g.fillRoundRect(580, 244, 90, 45, 8, 8);
        g.dispose();
        return image;
    }

    private static BufferedImage drawDining() {
        BufferedImage image = sceneBackground();
        Graphics2D g = graphics(image);
        g.setColor(new Color(0xEF, 0xDC, 0xBC));
        g.fillRect(20, 30, 720, 360);
        g.setColor(new Color(0x9B, 0x68, 0x4C));
        g.fillRoundRect(45, 52, 670, 58, 16, 16);
        g.setColor(new Color(0xDF, 0xB7, 0x83));
        g.fillRoundRect(55, 64, 650, 34, 12, 12);
        for (int i = 0; i < 7; i++) {
            g.setColor(i % 2 == 0 ? new Color(0xB4, 0x6D, 0x50)
                    : new Color(0x78, 0x99, 0x68));
            g.fillOval(85 + i * 85, 48, 42, 30);
        }
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 3; col++) {
                int x = 95 + col * 225;
                int y = 185 + row * 110;
                g.setColor(new Color(0x77, 0x55, 0x43));
                g.fillRoundRect(x, y, 130, 18, 8, 8);
                g.fillRoundRect(x + 12, y + 18, 9, 42, 4, 4);
                g.fillRoundRect(x + 109, y + 18, 9, 42, 4, 4);
                g.setColor(new Color(0xE6, 0xD7, 0xB7));
                g.fillOval(x + 40, y - 6, 48, 24);
            }
        }
        drawLamp(g, 360, 118);
        g.dispose();
        return image;
    }

    private static BufferedImage drawStudentCenter() {
        BufferedImage image = sceneBackground();
        Graphics2D g = graphics(image);
        g.setColor(new Color(0xE6, 0xDC, 0xD3));
        g.fillRect(20, 20, 720, 380);
        g.setColor(new Color(0x7E, 0x6B, 0x85));
        g.fillRoundRect(35, 42, 690, 105, 18, 18);
        g.setColor(new Color(0xEF, 0xDE, 0xA8));
        g.fillOval(70, 58, 82, 67);
        g.fillOval(166, 58, 82, 67);
        g.setColor(new Color(0x5E, 0x8A, 0x7B));
        g.fillRoundRect(300, 54, 180, 74, 14, 14);
        g.setColor(new Color(0xEC, 0xEA, 0xDB));
        g.fillRoundRect(322, 70, 135, 9, 3, 3);
        g.fillRoundRect(322, 91, 91, 9, 3, 3);
        g.setColor(new Color(0x55, 0x76, 0x6B));
        g.fillRoundRect(65, 245, 270, 105, 28, 28);
        g.setColor(new Color(0xD5, 0xA7, 0x7B));
        g.fillRoundRect(350, 258, 285, 95, 26, 26);
        g.setColor(new Color(0x8D, 0x6A, 0x55));
        g.fillRoundRect(90, 343, 20, 44, 5, 5);
        g.fillRoundRect(280, 343, 20, 44, 5, 5);
        g.fillRoundRect(378, 343, 18, 44, 5, 5);
        g.fillRoundRect(585, 343, 18, 44, 5, 5);
        g.dispose();
        return image;
    }

    private static BufferedImage drawOutdoor() {
        BufferedImage image = new BufferedImage(760, 420, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = graphics(image);
        g.setPaint(new GradientPaint(0, 0, new Color(0xC1, 0xDA, 0xDD),
                0, 260, new Color(0xED, 0xE9, 0xCF)));
        g.fillRect(0, 0, 760, 420);
        g.setColor(new Color(0x84, 0xB3, 0x78));
        g.fillRect(0, 210, 760, 210);
        g.setColor(new Color(0xB8, 0xD4, 0x9B));
        g.fillOval(-70, 190, 430, 160);
        g.fillOval(420, 185, 410, 180);
        g.setColor(new Color(0xE0, 0xD1, 0xB5));
        Path2D path = new Path2D.Double();
        path.moveTo(260, 420);
        path.quadTo(350, 310, 520, 420);
        g.setStroke(new BasicStroke(68, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(path);
        for (int i = 0; i < 7; i++) {
            drawTree(g, 50 + i * 105, 205 + (i % 2) * 35, i % 3 == 0);
        }
        g.setColor(new Color(0x78, 0x58, 0x43));
        g.fillRoundRect(370, 278, 120, 12, 8, 8);
        g.fillRoundRect(380, 290, 10, 36, 4, 4);
        g.fillRoundRect(470, 290, 10, 36, 4, 4);
        g.setColor(new Color(0xF8, 0xF5, 0xE7, 150));
        g.fillOval(545, 42, 56, 32);
        g.fillOval(590, 50, 70, 35);
        g.dispose();
        return image;
    }

    private static BufferedImage sceneBackground() {
        BufferedImage image = new BufferedImage(760, 420, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = graphics(image);
        g.setPaint(new GradientPaint(0, 0, CREAM, 760, 420, new Color(0xC5, 0xD8, 0xCA)));
        g.fillRect(0, 0, 760, 420);
        g.setColor(new Color(255, 255, 255, 45));
        g.fillOval(-40, -80, 380, 250);
        g.dispose();
        return image;
    }

    private static void drawLamp(Graphics2D g, int x, int y) {
        g.setColor(new Color(0x7F, 0x69, 0x50));
        g.fillRoundRect(x, y, 7, 55, 4, 4);
        g.setColor(new Color(0xF5, 0xD8, 0x8B));
        g.fillOval(x - 15, y - 15, 37, 30);
        g.setColor(new Color(255, 244, 190, 45));
        g.fillOval(x - 55, y - 44, 118, 90);
    }

    private static BufferedImage drawEventArtwork(int type) {
        BufferedImage image = new BufferedImage(760, 280, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = graphics(image);
        Color start;
        Color end;
        if (type == 0) {
            start = new Color(0xD9, 0xE5, 0xCF);
            end = new Color(0x92, 0xB1, 0x8F);
        } else if (type == 1) {
            start = new Color(0xD8, 0xE2, 0xE2);
            end = new Color(0x7A, 0xA2, 0x98);
        } else if (type == 2) {
            start = new Color(0xF2, 0xD7, 0xB6);
            end = new Color(0xC5, 0x8B, 0x6D);
        } else {
            start = new Color(0x55, 0x65, 0x76);
            end = new Color(0x2E, 0x44, 0x4D);
        }
        g.setPaint(new GradientPaint(0, 0, start, 760, 280, end));
        g.fillRect(0, 0, 760, 280);
        g.setColor(new Color(255, 255, 255, 50));
        g.fillOval(470, -80, 380, 300);

        if (type == 0) {
            g.setColor(new Color(0xA8, 0x7C, 0x5A));
            g.fillRoundRect(180, 170, 400, 25, 10, 10);
            g.setColor(new Color(0x3D, 0x5C, 0x55));
            g.fillRoundRect(270, 105, 180, 82, 10, 10);
            g.setColor(new Color(0xD7, 0xE7, 0xDF));
            g.fillRoundRect(284, 118, 152, 56, 5, 5);
            for (int i = 0; i < 4; i++) {
                g.setColor(new Color(0xE7, 0xC8, 0x78));
                g.fillRect(215 + i * 25, 134, 15, 35);
            }
        } else if (type == 1) {
            g.setColor(new Color(0x3E, 0x66, 0x5E));
            g.fillRoundRect(105, 35, 550, 155, 16, 16);
            g.setColor(new Color(0xE8, 0xEE, 0xDD));
            g.fillRoundRect(125, 55, 510, 115, 10, 10);
            g.setColor(new Color(0x6C, 0x89, 0x7C));
            g.fillRoundRect(160, 85, 300, 8, 4, 4);
            g.fillRoundRect(160, 110, 400, 7, 4, 4);
            g.fillRoundRect(160, 135, 240, 7, 4, 4);
        } else if (type == 2) {
            g.setColor(new Color(0x6B, 0x4C, 0x43));
            g.fillRoundRect(150, 170, 460, 20, 8, 8);
            for (int i = 0; i < 4; i++) {
                g.setColor(new Color(0xF0, 0xE2, 0xC8));
                g.fillOval(200 + i * 98, 120, 44, 54);
                g.setColor(new Color(0x4F, 0x75, 0x66));
                g.fillOval(209 + i * 98, 111, 26, 22);
            }
        } else {
            g.setColor(new Color(0xF4, 0xE4, 0xAE));
            g.fillOval(580, 34, 78, 78);
            g.setColor(new Color(0xD5, 0xC5, 0xA0));
            for (int i = 0; i < 16; i++) {
                g.fillOval(50 + i * 45, 25 + (i % 4) * 13, 4, 4);
            }
            g.setColor(new Color(0x91, 0x6D, 0x56));
            g.fillRoundRect(230, 145, 330, 90, 14, 14);
            g.setColor(new Color(0x4F, 0x6B, 0x61));
            g.fillRoundRect(260, 120, 270, 48, 18, 18);
        }
        g.dispose();
        return image;
    }

    private static BufferedImage drawCampusSeal() {
        BufferedImage image = new BufferedImage(160, 160, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        g.setColor(new Color(0xF7, 0xF0, 0xDF));
        g.fillOval(4, 4, 152, 152);
        g.setColor(FOREST);
        g.setStroke(new BasicStroke(6));
        g.drawOval(12, 12, 136, 136);
        g.setColor(SAGE);
        g.fillOval(37, 80, 86, 35);
        g.setColor(FOREST);
        g.fillRoundRect(50, 58, 60, 46, 8, 8);
        g.setColor(CREAM);
        g.fillRect(62, 68, 14, 13);
        g.fillRect(82, 68, 14, 13);
        g.setColor(new Color(0xB5, 0x7D, 0x55));
        g.fillRect(75, 87, 12, 17);
        g.setColor(INK);
        g.setFont(new Font("Avenir Next", Font.BOLD, 18));
        g.drawString("DKU", 51, 52);
        g.dispose();
        return image;
    }
}
