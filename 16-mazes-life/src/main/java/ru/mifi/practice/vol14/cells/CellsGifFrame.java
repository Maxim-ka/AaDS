package ru.mifi.practice.vol14.cells;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.function.IntBinaryOperator;

/** Кадр с фиксированным окном поля и подписью поколения. */
final class CellsGifFrame {
    static final int ANT = 2;

    private static final Color INK = new Color(0x243746);
    private static final Color GRID = new Color(0xe3e8eb);
    private static final Color ANT_COLOR = new Color(0xc82732);
    private static final int PADDING = 12;
    private static final int GRID_TOP = 58;

    private final String title;
    private final int top;
    private final int left;
    private final int rows;
    private final int cols;
    private final int scale;

    CellsGifFrame(String title, Bounds bounds) {
        this.title = title;
        top = bounds.top;
        left = bounds.left;
        rows = bounds.bottom - top + 1;
        cols = bounds.right - left + 1;
        scale = Math.min(22, Math.max(3, 390 / Math.max(rows, cols)));
    }

    BufferedImage image(String counter, IntBinaryOperator cells) {
        int gridWidth = cols * scale;
        int gridHeight = rows * scale;
        int width = Math.max(256, gridWidth + PADDING * 2);
        BufferedImage image = new BufferedImage(width, GRID_TOP + gridHeight + PADDING, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setColor(INK);
            graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
            graphics.drawString(title, PADDING, 23);
            graphics.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            graphics.drawString(counter, PADDING, 43);
            drawGrid(graphics, cells, (width - gridWidth) / 2);
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private void drawGrid(Graphics2D graphics, IntBinaryOperator cells, int origin) {
        int gap = scale >= 7 ? 1 : 0;
        graphics.setColor(GRID);
        graphics.fillRect(origin - 1, GRID_TOP - 1, cols * scale + 2, rows * scale + 2);
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int cell = cells.applyAsInt(top + row, left + col);
                graphics.setColor(switch (cell) {
                    case 0 -> Color.WHITE;
                    case ANT -> ANT_COLOR;
                    default -> INK;
                });
                graphics.fillRect(origin + col * scale, GRID_TOP + row * scale, scale - gap, scale - gap);
            }
        }
    }

    static final class Bounds {
        private int top;
        private int left;
        private int bottom;
        private int right;

        Bounds(int top, int left, int bottom, int right) {
            this.top = top;
            this.left = left;
            this.bottom = bottom;
            this.right = right;
        }

        void include(int row, int col) {
            top = Math.min(top, row);
            left = Math.min(left, col);
            bottom = Math.max(bottom, row);
            right = Math.max(right, col);
        }

        Bounds padded(int padding) {
            return new Bounds(top - padding, left - padding, bottom + padding, right + padding);
        }
    }
}
