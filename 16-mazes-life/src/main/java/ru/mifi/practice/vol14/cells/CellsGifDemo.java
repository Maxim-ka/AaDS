package ru.mifi.practice.vol14.cells;

import ru.mifi.practice.vol14.images.Gif;
import ru.mifi.practice.vol14.life.BytesMatrix;
import ru.mifi.practice.vol14.life.GoL;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

/** Генерация учебных GIF клеточных автоматов. */
public final class CellsGifDemo {
    private static final int RULE_STEPS = 60;
    private static final int RULE_WIDTH = 2 * RULE_STEPS + 1;
    private static final int LIFE_SIZE = 128;

    private CellsGifDemo() { }

    public static void main(String[] args) throws IOException {
        final String directoryName;
        if (args.length != 1) {
            directoryName = "/Users/pastor/sync/repositories/github/BasePractice/AaDS/.temporary";
        } else {
            directoryName = args[0];
        }
        Path directory = Files.createDirectories(Path.of(directoryName));
        for (int rule : List.of(30, 90, 110)) {
            writeRule(directory, rule);
        }
        for (String pattern : LifePatterns.names()) {
            writeLife(directory, pattern);
        }
        writeLife(directory, "eater-glider");
        writeAnt(directory.resolve("langton-ant.gif"), "Муравей Лэнгтона", 0, 24, 1, 320);
        writeAnt(directory.resolve("langton-highway.gif"), "Шоссе муравья Лэнгтона", 9900, 12000, 20, 100);
    }

    private static void writeRule(Path directory, int rule) throws IOException {
        ElementaryAutomaton automaton = ElementaryAutomaton.single(rule, RULE_WIDTH);
        List<String> rows = new ArrayList<>(RULE_STEPS + 1);
        rows.add(automaton.state());
        for (int step = 0; step < RULE_STEPS; step++) {
            automaton.step();
            rows.add(automaton.state());
        }
        CellsGifFrame frame = new CellsGifFrame("Правило " + rule, new CellsGifFrame.Bounds(0, 0, RULE_STEPS, RULE_WIDTH - 1));
        write(directory.resolve("rule-" + rule + ".gif"), 95, rows.size(),
            step -> frame.image("Поколение " + step, (row, col) -> row <= step ? rows.get(row).charAt(col) - '0' : 0));
    }

    private static void writeLife(Path directory, String pattern) throws IOException {
        int steps = switch (pattern) {
            case "gosper-gun" -> 90;
            case "eater-glider" -> 40;
            case "glider", "lwss" -> 32;
            default -> 12;
        };
        BytesMatrix initial = LifePatterns.scene(pattern, LIFE_SIZE, LIFE_SIZE);
        List<BytesMatrix> states = new ArrayList<>(steps + 1);
        states.add(initial);
        GoL game = new GoL(initial);
        for (int step = 0; step < steps; step++) {
            game.tick((generation, matrix) -> states.add(matrix));
        }

        CellsGifFrame.Bounds bounds = new CellsGifFrame.Bounds(12, 12, 12, 12);
        for (BytesMatrix state : states) {
            for (int row = 0; row < state.rows(); row++) {
                for (int col = 0; col < state.cols(); col++) {
                    if (state.get(row, col) != 0) {
                        bounds.include(row, col);
                    }
                }
            }
        }

        CellsGifFrame frame = new CellsGifFrame("Жизнь · " + pattern, bounds.padded(2));
        write(directory.resolve("life-" + pattern + ".gif"), 180, states.size(), step -> {
            BytesMatrix state = states.get(step);
            return frame.image("Поколение " + step, (row, col) -> {
                if (row < 0 || col < 0 || row >= state.rows() || col >= state.cols()) {
                    return 0;
                }
                return state.get(row, col);
            });
        });
    }

    private static void writeAnt(Path file, String title, int first, int last, int stride, int delay) throws IOException {
        LangtonAnt ant = new LangtonAnt();
        CellsGifFrame.Bounds bounds = new CellsGifFrame.Bounds(0, 0, 0, 0);
        List<AntFrame> states = new ArrayList<>();
        for (int step = 0; step <= last; step++) {
            if (step >= first && (step - first) % stride == 0) {
                AntFrame state = new AntFrame(step, new LangtonAnt.Cell(ant.row(), ant.col()), ant.blackCells());
                bounds.include(ant.row(), ant.col());
                for (LangtonAnt.Cell cell : state.black()) {
                    bounds.include(cell.row(), cell.col());
                }
                states.add(state);
            }
            if (step < last) {
                ant.step();
            }
        }

        CellsGifFrame frame = new CellsGifFrame(title, bounds.padded(2));
        write(file, delay, states.size(), index -> {
            AntFrame state = states.get(index);
            return frame.image("Шаг " + state.step(), state::cellAt);
        });
    }

    private static void write(Path file, int delay, int frameCount, IntFunction<BufferedImage> image) throws IOException {
        Iterable<BufferedImage> frames = () -> IntStream.range(0, frameCount).mapToObj(image).iterator();
        Gif.create2(frames, file.toString(), delay, true);
    }

    private record AntFrame(int step, LangtonAnt.Cell position, Set<LangtonAnt.Cell> black) {
        int cellAt(int row, int col) {
            if (row == position.row() && col == position.col()) {
                return CellsGifFrame.ANT;
            }
            return black.contains(new LangtonAnt.Cell(row, col)) ? 1 : 0;
        }
    }
}
