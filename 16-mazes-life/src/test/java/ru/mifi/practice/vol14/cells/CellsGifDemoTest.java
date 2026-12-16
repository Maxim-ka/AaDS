package ru.mifi.practice.vol14.cells;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@DisplayName("Анимированные GIF клеточных автоматов")
final class CellsGifDemoTest {
    @Test
    @DisplayName("Генератор записывает GIF со всеми поколениями и сохраняет динамику клеток")
    void writesAnimatedExamples(@TempDir Path directory) throws IOException {
        CellsGifDemo.main(new String[]{directory.toString()});

        for (int rule : new int[]{30, 90, 110}) {
            assertFrames(directory, "rule-" + rule, 61);
        }
        for (String pattern : LifePatterns.names()) {
            int expected = switch (pattern) {
                case "gosper-gun" -> 91;
                case "glider", "lwss" -> 33;
                default -> 13;
            };
            assertFrames(directory, "life-" + pattern, expected);
        }
        assertFrames(directory, "life-eater-glider", 41);
        assertFrames(directory, "langton-ant", 25);
        assertFrames(directory, "langton-highway", 106);

        // У правила 90 центральная клетка второго поколения белая, а соседние — закрашены.
        assertNotEquals(pixel(directory, "rule-90", 0, 192, 58), pixel(directory, "rule-90", 1, 192, 61));
        assertEquals(pixel(directory, "rule-90", 0, 192, 58), pixel(directory, "rule-90", 1, 195, 61));
    }

    private static void assertFrames(Path directory, String name, int expected) throws IOException {
        ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
        try (ImageInputStream input = ImageIO.createImageInputStream(directory.resolve(name + ".gif").toFile())) {
            reader.setInput(input);
            assertEquals(expected, reader.getNumImages(true), name);
            assertEquals(reader.read(0).getWidth(), reader.read(expected - 1).getWidth(), name);
            assertEquals(reader.getHeight(0), reader.getHeight(expected - 1), name);
        } finally {
            reader.dispose();
        }
    }

    private static int pixel(Path directory, String name, int frame, int x, int y) throws IOException {
        ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
        try (ImageInputStream input = ImageIO.createImageInputStream(directory.resolve(name + ".gif").toFile())) {
            reader.setInput(input);
            return reader.read(frame).getRGB(x, y);
        } finally {
            reader.dispose();
        }
    }
}
