package game;

import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.NonBlockingReader;
import database.DBManager;

public class GameEngine {
    private boolean isRunning = true;
    private Board board = new Board();

    private Tetromino current;
    private Tetromino nextPiece;    

    private int score = 0, userId;
    private String mode;

    public GameEngine(String mode, int userId) {
        this.mode = mode;
        this.userId = userId;

        nextPiece = TetrominoFactory.createRandomTetromino();
        spawnPiece();
    }

    private void spawnPiece() {
        current = nextPiece;
        current.resetPosition();
        nextPiece = TetrominoFactory.createRandomTetromino();

        if (board.hasCollision(current)) {
            isRunning = false;
        }
    }

    public void start() {
        try (Terminal terminal = TerminalBuilder.builder().system(true).jna(true).build()) {
            terminal.enterRawMode();
            NonBlockingReader reader = terminal.reader();

            System.out.print("\033[?1049h\033[?25l");

            long lastTick = System.currentTimeMillis();

            while (isRunning) {
                render();

                if (reader.peek(10) != NonBlockingReader.READ_EXPIRED) {
                    handleInput((char) reader.read());
                }

                if (System.currentTimeMillis() - lastTick > 500) {
                    tryMove(0, 1);
                    lastTick = System.currentTimeMillis();
                }

                try { Thread.sleep(30); } catch (InterruptedException e) {}
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            System.out.print("\033[?1049l\033[?25h");
            if (userId != -1) {
                DBManager.saveScore(userId, mode, score, 0);
            }
            System.out.println("Game Over! Score: " + score);
        }
    }

    private boolean tryMove(int dx, int dy) {
        Tetromino next = new Tetromino(current);
        next.move(dx, dy);
        if (!board.hasCollision(next)) {
            current = next;
            return true;
        }
        if (dy > 0) lockPiece();
        return false;
    }

    private void tryRotate() {
        Tetromino next = new Tetromino(current);
        next.rotate();
        if (!board.hasCollision(next)) current = next;
    }

    private void lockPiece() {
        board.placePiece(current);
        score += board.clearLines() * 100;
        spawnPiece();
    }

    private void handleInput(char key) {
        if (key == 'q') isRunning = false;
        if (key == 'a') tryMove(-1, 0);
        if (key == 'd') tryMove(1, 0);
        if (key == 's') { tryMove(0, 1); score++; }
        if (key == 'w') tryRotate();
        if (key == ' ') while (tryMove(0, 1)) score += 2;
    }

    private String getMiniPieceRow(Tetromino t, int row) {
        if (t == null) return "        ";
        int[][] shape = t.getShape();
        StringBuilder sb = new StringBuilder();

        for (int col = 0; col < 4; col++) {
            if (row < shape.length && col < shape[0].length && shape[row][col] != 0) {
                sb.append(t.getColor()).append("[]").append(ConsoleColors.RESET);
            } else {
                sb.append("  ");
            }
        }
        return sb.toString();
    }

    private void render() {
        StringBuilder sb = new StringBuilder();
        sb.append("\033[H");

        String[][] boardView = board.getPrintableGrid(current);
        int height = boardView.length;

        sb.append(ConsoleColors.BRIGHT_WHITE + "       TETRIS            NEXT   \n" + ConsoleColors.RESET);

        for (int i = 0; i < height; i++) {
            sb.append("    ");

            sb.append(ConsoleColors.BLUE + "|" + ConsoleColors.RESET);
            for (int j = 0; j < boardView[0].length; j++) {
                sb.append(boardView[i][j]);
            }
            sb.append(ConsoleColors.BLUE + "|  " + ConsoleColors.RESET);

            if (i < 4) {
                sb.append(getMiniPieceRow(nextPiece, i));
            } else if (i == 6) {
                sb.append(ConsoleColors.CYAN + "SCORE: " + score + ConsoleColors.RESET);
            } else if (i == 8) {
                sb.append(ConsoleColors.BRIGHT_YELLOW + "MODE: " + mode + ConsoleColors.RESET);
            }

            sb.append("\n");
        }

        sb.append("    ╚════════════════════╝\n");

        System.out.print(sb.toString());
    }
}
