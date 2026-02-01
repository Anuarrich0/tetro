package game;

import java.util.Random;

public class TetrominoFactory {

    private static final int[][][] SHAPES = {
        {{1, 1, 1, 1}},
        {{1, 0, 0}, {1, 1, 1}},
        {{0, 0, 1}, {1, 1, 1}},
        {{1, 1}, {1, 1}},
        {{0, 1, 1}, {1, 1, 0}},
        {{0, 1, 0}, {1, 1, 1}},
        {{1, 1, 0}, {0, 1, 1}}
    };

    private static final String[] COLORS = {
        ConsoleColors.CYAN, ConsoleColors.BLUE, ConsoleColors.BRIGHT_YELLOW,
        ConsoleColors.YELLOW, ConsoleColors.GREEN, ConsoleColors.PURPLE, ConsoleColors.RED
    };

    private static final Random random = new Random();

    public static Tetromino createRandomTetromino() {
        int pick = random.nextInt(ShapeType.values().length);
        ShapeType type = ShapeType.values()[pick];
        return createTetromino(type);
    }

    public static Tetromino createTetromino(ShapeType type) {
        int index = type.ordinal();
        return new Tetromino(type, SHAPES[index], COLORS[index]);
    }
}
