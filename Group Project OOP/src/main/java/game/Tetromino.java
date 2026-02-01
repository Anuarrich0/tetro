package game;

public class Tetromino {
    private int[][] shape;
    private int x, y;
    private String color;
    private ShapeType type;

    public Tetromino(ShapeType type, int[][] shape, String color) {
        this.type = type;
        this.shape = shape;
        this.color = color;
        resetPosition();
    }

    public Tetromino(Tetromino other) {
        this.type = other.type;
        this.shape = other.shape;
        this.color = other.color;
        this.x = other.x;
        this.y = other.y;
    }

    public void resetPosition() {
        this.x = 4;
        this.y = 0;
    }

    public void rotate() {
        if (type == ShapeType.O) return;

        int h = shape.length;
        int w = shape[0].length;
        int[][] newShape = new int[w][h];

        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                newShape[j][h - 1 - i] = shape[i][j];
            }
        }
        shape = newShape;
    }

    public void move(int dx, int dy) {
        x += dx;
        y += dy;
    }

    public int[][] getShape() { return shape; }
    public int getX() { return x; }
    public int getY() { return y; }
    public String getColor() { return color; }
    public ShapeType getType() { return type; }
}
