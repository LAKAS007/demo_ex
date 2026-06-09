package com.store.util;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.SnapshotParameters;
import javafx.scene.text.Font;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

public final class Images {

    public static final int W = 300;
    public static final int H = 200;
    private static final Path STORAGE = Paths.get("product_images");
    private static Image cachedPlaceholder;

    private Images() {}

    public static Image placeholder() {
        if (cachedPlaceholder != null) return cachedPlaceholder;
        var stream = Images.class.getResourceAsStream("/images/picture.png");
        if (stream != null) {
            cachedPlaceholder = new Image(stream);
            return cachedPlaceholder;
        }
        Canvas canvas = new Canvas(W, H);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#E0E0E0"));
        g.fillRect(0, 0, W, H);
        g.setStroke(Color.web("#9E9E9E"));
        g.strokeRect(0, 0, W, H);
        g.setFill(Color.web("#616161"));
        g.setFont(Font.font(16));
        g.fillText("Нет изображения", 80, H / 2.0);
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        WritableImage img = new WritableImage(W, H);
        canvas.snapshot(params, img);
        cachedPlaceholder = img;
        return cachedPlaceholder;
    }

    public static Image loadOrPlaceholder(String path) {
        if (path == null || path.isBlank()) return placeholder();
        File f = new File(path);
        if (!f.exists()) return placeholder();
        return new Image(f.toURI().toString());
    }

    public static String saveResized(File src) throws Exception {
        Files.createDirectories(STORAGE);
        BufferedImage original = ImageIO.read(src);
        if (original == null) throw new IllegalArgumentException("Не удалось прочитать изображение");
        BufferedImage out = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(original, 0, 0, W, H, null);
        g.dispose();
        String name = UUID.randomUUID() + ".png";
        Path target = STORAGE.resolve(name);
        ImageIO.write(out, "png", target.toFile());
        return target.toString();
    }

    public static void deleteIfExists(String path) {
        if (path == null || path.isBlank()) return;
        try { Files.deleteIfExists(Paths.get(path)); } catch (Exception ignored) {}
    }
}
