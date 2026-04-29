import java.awt.Color;
import java.util.Random;

public class Tetromino {
    private int[][] shape;
    private Color color;
    private int x;
    private int y;
    private Type type;
    
    public enum Type {
        I, O, T, S, Z, J, L
    }
    
    private static final int[][][] SHAPES = {
        {{1, 1, 1, 1}},
        {{1, 1}, {1, 1}},
        {{0, 1, 0}, {1, 1, 1}},
        {{0, 1, 1}, {1, 1, 0}},
        {{1, 1, 0}, {0, 1, 1}},
        {{1, 0, 0}, {1, 1, 1}},
        {{0, 0, 1}, {1, 1, 1}}
    };
    
    private static final Color[] COLORS = {
        new Color(0, 255, 255),
        new Color(255, 255, 0),
        new Color(180, 0, 255),
        new Color(0, 255, 0),
        new Color(255, 0, 0),
        new Color(0, 100, 255),
        new Color(255, 140, 0)
    };
    
    private static final Random random = new Random();
    
    private Tetromino(Type type, Color color) {
        this.type = type;
        this.shape = deepCopy(SHAPES[type.ordinal()]);
        this.color = color;
        this.x = 4;
        this.y = -shape.length;
    }
    
    public static Color getRandomColor() {
        return COLORS[random.nextInt(COLORS.length)];
    }
    
    public static Color getRandomColor(Color excludeColor) {
        if (excludeColor == null) {
            return getRandomColor();
        }
        Color newColor;
        do {
            newColor = getRandomColor();
        } while (colorsEqual(newColor, excludeColor));
        return newColor;
    }
    
    private static boolean colorsEqual(Color c1, Color c2) {
        if (c1 == null || c2 == null) return false;
        return c1.getRGB() == c2.getRGB();
    }
    
    public static Tetromino getRandomPiece() {
        Type[] types = Type.values();
        Type randomType = types[random.nextInt(types.length)];
        Color randomColor = getRandomColor();
        return new Tetromino(randomType, randomColor);
    }
    
    public static Tetromino getRandomPiece(Color excludeColor) {
        Type[] types = Type.values();
        Type randomType = types[random.nextInt(types.length)];
        Color randomColor = getRandomColor(excludeColor);
        return new Tetromino(randomType, randomColor);
    }
    
    public Tetromino(int[][] shape, Color color, int x, int y, Type type) {
        this.shape = deepCopy(shape);
        this.color = color;
        this.x = x;
        this.y = y;
        this.type = type;
    }
    
    public Tetromino rotate() {
        int rows = shape.length;
        int cols = shape[0].length;
        
        int[][] rotated = new int[cols][rows];
        
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                rotated[j][rows - 1 - i] = shape[i][j];
            }
        }
        
        return new Tetromino(rotated, color, x, y, type);
    }
    
    public void moveLeft() {
        x--;
    }
    
    public void moveRight() {
        x++;
    }
    
    public void moveDown() {
        y++;
    }
    
    private int[][] deepCopy(int[][] original) {
        int[][] copy = new int[original.length][];
        for (int i = 0; i < original.length; i++) {
            copy[i] = original[i].clone();
        }
        return copy;
    }
    
    public int[][] getShape() {
        return deepCopy(shape);
    }
    
    public Color getColor() {
        return color;
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
    
    public Type getType() {
        return type;
    }
}
