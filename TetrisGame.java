import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class TetrisGame extends JFrame {
    private GamePanel gamePanel;
    private JPanel infoPanel;
    private JLabel scoreLabel;
    private JLabel highScoreLabel;
    private JLabel levelLabel;
    private JLabel nextPieceLabel;
    private JButton startButton;
    private JButton pauseButton;
    private JComboBox<String> difficultyCombo;
    private HighScoreManager highScoreManager;
    
    private static final int BOARD_WIDTH = 10;
    private static final int BOARD_HEIGHT = 20;
    private static final int BLOCK_SIZE = 30;
    
    private static final String[] DIFFICULTIES = {"入门", "简单", "普通", "困难", "专家", "大师", "地狱", "噩梦"};
    private static final int[] SPEEDS = {1200, 900, 600, 400, 280, 200, 120, 70};
    
    private static final int[] PRIMES = {2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47, 53, 59, 61, 67, 71};
    
    public TetrisGame() {
        setTitle("俄罗斯方块");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());
        
        highScoreManager = new HighScoreManager();
        
        createMenuBar();
        createGamePanel();
        createInfoPanel();
        
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("游戏");
        JMenuItem newGameItem = new JMenuItem("新游戏");
        JMenuItem highScoreItem = new JMenuItem("最高分记录");
        JMenuItem exitItem = new JMenuItem("退出");
        
        newGameItem.addActionListener(e -> startNewGame());
        highScoreItem.addActionListener(e -> showHighScores());
        exitItem.addActionListener(e -> System.exit(0));
        
        gameMenu.add(newGameItem);
        gameMenu.add(highScoreItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);
        menuBar.add(gameMenu);
        
        JMenu helpMenu = new JMenu("帮助");
        JMenuItem aboutItem = new JMenuItem("关于");
        JMenuItem controlsItem = new JMenuItem("操作说明");
        
        aboutItem.addActionListener(e -> showAbout());
        controlsItem.addActionListener(e -> showControls());
        
        helpMenu.add(aboutItem);
        helpMenu.add(controlsItem);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void createGamePanel() {
        gamePanel = new GamePanel();
        add(gamePanel, BorderLayout.CENTER);
    }
    
    private void createInfoPanel() {
        infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        infoPanel.setPreferredSize(new Dimension(200, BOARD_HEIGHT * BLOCK_SIZE));
        infoPanel.setBackground(Color.DARK_GRAY);
        
        JLabel scoreTitle = new JLabel("当前分数:");
        scoreTitle.setForeground(Color.WHITE);
        scoreTitle.setFont(new Font("宋体", Font.BOLD, 16));
        infoPanel.add(scoreTitle);
        
        scoreLabel = new JLabel("0");
        scoreLabel.setForeground(Color.YELLOW);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 24));
        infoPanel.add(scoreLabel);
        infoPanel.add(Box.createVerticalStrut(20));
        
        JLabel highScoreTitle = new JLabel("最高分:");
        highScoreTitle.setForeground(Color.WHITE);
        highScoreTitle.setFont(new Font("宋体", Font.BOLD, 16));
        infoPanel.add(highScoreTitle);
        
        highScoreLabel = new JLabel(String.valueOf(highScoreManager.getHighScore()));
        highScoreLabel.setForeground(Color.GREEN);
        highScoreLabel.setFont(new Font("Arial", Font.BOLD, 20));
        infoPanel.add(highScoreLabel);
        infoPanel.add(Box.createVerticalStrut(20));
        
        JLabel levelTitle = new JLabel("难度选择:");
        levelTitle.setForeground(Color.WHITE);
        levelTitle.setFont(new Font("宋体", Font.BOLD, 16));
        infoPanel.add(levelTitle);
        
        difficultyCombo = new JComboBox<>(DIFFICULTIES);
        difficultyCombo.setSelectedIndex(1);
        difficultyCombo.setFont(new Font("宋体", Font.PLAIN, 14));
        infoPanel.add(difficultyCombo);
        infoPanel.add(Box.createVerticalStrut(20));
        
        levelLabel = new JLabel("状态: 未开始");
        levelLabel.setForeground(Color.WHITE);
        levelLabel.setFont(new Font("宋体", Font.BOLD, 14));
        infoPanel.add(levelLabel);
        infoPanel.add(Box.createVerticalStrut(20));
        
        JLabel nextTitle = new JLabel("下一个:");
        nextTitle.setForeground(Color.WHITE);
        nextTitle.setFont(new Font("宋体", Font.BOLD, 16));
        infoPanel.add(nextTitle);
        
        nextPieceLabel = new JLabel();
        nextPieceLabel.setPreferredSize(new Dimension(120, 120));
        nextPieceLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        nextPieceLabel.setBackground(Color.BLACK);
        nextPieceLabel.setOpaque(true);
        infoPanel.add(nextPieceLabel);
        infoPanel.add(Box.createVerticalStrut(30));
        
        startButton = new JButton("开始游戏");
        startButton.setFont(new Font("宋体", Font.BOLD, 14));
        startButton.addActionListener(e -> startNewGame());
        infoPanel.add(startButton);
        infoPanel.add(Box.createVerticalStrut(10));
        
        pauseButton = new JButton("暂停");
        pauseButton.setFont(new Font("宋体", Font.BOLD, 14));
        pauseButton.setEnabled(false);
        pauseButton.addActionListener(e -> togglePause());
        infoPanel.add(pauseButton);
        
        add(infoPanel, BorderLayout.EAST);
    }
    
    private void startNewGame() {
        int difficulty = difficultyCombo.getSelectedIndex();
        int speed = SPEEDS[difficulty];
        String difficultyName = DIFFICULTIES[difficulty];
        
        gamePanel.startGame(speed, difficultyName);
        pauseButton.setEnabled(true);
        startButton.setText("重新开始");
        levelLabel.setText("难度: " + difficultyName);
    }
    
    private void togglePause() {
        if (gamePanel.isPaused()) {
            gamePanel.resumeGame();
            pauseButton.setText("暂停");
            levelLabel.setText("难度: " + gamePanel.getDifficultyName());
        } else {
            gamePanel.pauseGame();
            pauseButton.setText("继续");
            levelLabel.setText("状态: 已暂停");
        }
    }
    
    private void showHighScores() {
        java.util.List<HighScoreManager.ScoreEntry> scores = highScoreManager.getAllScores();
        StringBuilder sb = new StringBuilder("=== 历史最高分记录 ===\n\n");
        
        if (scores.isEmpty()) {
            sb.append("暂无记录，快来挑战吧！\n");
        } else {
            for (int i = 0; i < scores.size() && i < 10; i++) {
                HighScoreManager.ScoreEntry entry = scores.get(i);
                sb.append(String.format("%d. %d分 - %s (%s)\n", 
                    i + 1, entry.score, entry.date, entry.difficulty));
            }
        }
        
        JOptionPane.showMessageDialog(this, sb.toString(), "最高分记录", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showAbout() {
        JOptionPane.showMessageDialog(this, 
            "俄罗斯方块 v1.1\n\n" +
            "特色功能:\n" +
            "• 记录历史最高分\n" +
            "• 8种难度选择\n" +
            "• 高对比度颜色方块\n" +
            "• 连消奖励分数\n\n" +
            "计分规则:\n" +
            "• 消1行: 5分\n" +
            "• 消2行: 20分 (5×2×第1个质数)\n" +
            "• 消3行: 30分 (5×2×第2个质数)\n" +
            "• 消4行: 50分 (5×2×第3个质数)\n" +
            "• 消5行: 70分 (5×2×第4个质数)",
            "关于游戏", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showControls() {
        JOptionPane.showMessageDialog(this, 
            "=== 操作说明 ===\n\n" +
            "← 或 A : 左移\n" +
            "→ 或 D : 右移\n" +
            "↓ 或 S : 加速下落\n" +
            "↑ 或 W : 旋转\n" +
            "空格     : 直接落到底部\n" +
            "P 或 ESC : 暂停/继续",
            "操作说明", JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void updateScore(int score) {
        scoreLabel.setText(String.valueOf(score));
        if (score > highScoreManager.getHighScore()) {
            highScoreLabel.setText(String.valueOf(score));
            highScoreLabel.setForeground(Color.ORANGE);
        }
    }
    
    public void gameOver(int score, String difficultyName) {
        pauseButton.setEnabled(false);
        startButton.setText("开始游戏");
        levelLabel.setText("游戏结束");
        
        boolean isNewHighScore = highScoreManager.addScore(score, difficultyName);
        highScoreLabel.setText(String.valueOf(highScoreManager.getHighScore()));
        highScoreLabel.setForeground(Color.GREEN);
        
        String message;
        if (isNewHighScore) {
            message = String.format("恭喜！新纪录！\n\n最终得分: %d 分\n\n点击确定查看排名", score);
        } else {
            message = String.format("游戏结束！\n\n最终得分: %d 分\n\n最高分: %d 分", 
                score, highScoreManager.getHighScore());
        }
        
        int option = JOptionPane.showOptionDialog(this, message, 
            "游戏结束", JOptionPane.OK_CANCEL_OPTION, 
            JOptionPane.INFORMATION_MESSAGE, null, 
            new String[]{"再来一局", "查看记录"}, "再来一局");
        
        if (option == 0) {
            startNewGame();
        } else if (option == 1) {
            showHighScores();
        }
    }
    
    class GamePanel extends JPanel implements KeyListener {
        private Color[][] board;
        private Tetromino currentPiece;
        private Tetromino nextPiece;
        private Timer timer;
        private int score;
        private int speed;
        private boolean isRunning;
        private boolean isPaused;
        private String difficultyName;
        
        public GamePanel() {
            setPreferredSize(new Dimension(BOARD_WIDTH * BLOCK_SIZE, BOARD_HEIGHT * BLOCK_SIZE));
            setBackground(Color.BLACK);
            setFocusable(true);
            addKeyListener(this);
            setBorder(BorderFactory.createLineBorder(Color.WHITE));
            initBoard();
        }
        
        private void initBoard() {
            board = new Color[BOARD_HEIGHT][BOARD_WIDTH];
            for (int row = 0; row < BOARD_HEIGHT; row++) {
                for (int col = 0; col < BOARD_WIDTH; col++) {
                    board[row][col] = null;
                }
            }
        }
        
        public void startGame(int speed, String difficultyName) {
            this.speed = speed;
            this.difficultyName = difficultyName;
            initBoard();
            score = 0;
            updateScore(score);
            
            currentPiece = Tetromino.getRandomPiece();
            nextPiece = Tetromino.getRandomPiece(currentPiece.getColor());
            drawNextPiece();
            
            if (timer != null) {
                timer.stop();
            }
            
            timer = new Timer(speed, e -> moveDown());
            isRunning = true;
            isPaused = false;
            timer.start();
            
            requestFocusInWindow();
            repaint();
        }
        
        public void pauseGame() {
            if (isRunning && !isPaused) {
                isPaused = true;
                timer.stop();
                repaint();
            }
        }
        
        public void resumeGame() {
            if (isRunning && isPaused) {
                isPaused = false;
                timer.start();
                requestFocusInWindow();
                repaint();
            }
        }
        
        public boolean isPaused() {
            return isPaused;
        }
        
        public boolean isRunning() {
            return isRunning;
        }
        
        public String getDifficultyName() {
            return difficultyName;
        }
        
        private void drawNextPiece() {
            if (nextPiece == null) return;
            
            int[][] shape = nextPiece.getShape();
            Color color = nextPiece.getColor();
            
            JPanel previewPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    int previewSize = 25;
                    int offsetX = (120 - shape[0].length * previewSize) / 2;
                    int offsetY = (120 - shape.length * previewSize) / 2;
                    
                    for (int row = 0; row < shape.length; row++) {
                        for (int col = 0; col < shape[row].length; col++) {
                            if (shape[row][col] == 1) {
                                g.setColor(color);
                                g.fillRect(offsetX + col * previewSize, offsetY + row * previewSize, 
                                          previewSize - 2, previewSize - 2);
                                g.setColor(Color.WHITE);
                                g.drawRect(offsetX + col * previewSize, offsetY + row * previewSize, 
                                          previewSize - 2, previewSize - 2);
                            }
                        }
                    }
                }
            };
            
            previewPanel.setPreferredSize(nextPieceLabel.getSize());
            previewPanel.setBackground(Color.BLACK);
            nextPieceLabel.removeAll();
            nextPieceLabel.setLayout(new BorderLayout());
            nextPieceLabel.add(previewPanel, BorderLayout.CENTER);
            nextPieceLabel.revalidate();
            nextPieceLabel.repaint();
        }
        
        private void moveDown() {
            if (!isRunning || isPaused) return;
            
            if (canMove(currentPiece, 0, 1)) {
                currentPiece.moveDown();
            } else {
                placePiece();
                clearLines();
                spawnNewPiece();
            }
            repaint();
        }
        
        private boolean canMove(Tetromino piece, int dx, int dy) {
            int[][] shape = piece.getShape();
            int newX = piece.getX() + dx;
            int newY = piece.getY() + dy;
            
            for (int row = 0; row < shape.length; row++) {
                for (int col = 0; col < shape[row].length; col++) {
                    if (shape[row][col] == 1) {
                        int boardCol = newX + col;
                        int boardRow = newY + row;
                        
                        if (boardCol < 0 || boardCol >= BOARD_WIDTH) {
                            return false;
                        }
                        if (boardRow >= BOARD_HEIGHT) {
                            return false;
                        }
                        if (boardRow >= 0 && board[boardRow][boardCol] != null) {
                            return false;
                        }
                    }
                }
            }
            return true;
        }
        
        private void placePiece() {
            int[][] shape = currentPiece.getShape();
            Color color = currentPiece.getColor();
            int x = currentPiece.getX();
            int y = currentPiece.getY();
            
            for (int row = 0; row < shape.length; row++) {
                for (int col = 0; col < shape[row].length; col++) {
                    if (shape[row][col] == 1) {
                        int boardRow = y + row;
                        int boardCol = x + col;
                        if (boardRow >= 0 && boardRow < BOARD_HEIGHT) {
                            board[boardRow][boardCol] = color;
                        }
                    }
                }
            }
        }
        
        private void clearLines() {
            int linesCleared = 0;
            
            for (int row = BOARD_HEIGHT - 1; row >= 0; row--) {
                if (isLineFull(row)) {
                    removeLine(row);
                    linesCleared++;
                    row++;
                }
            }
            
            if (linesCleared > 0) {
                int points = calculateScore(linesCleared);
                score += points;
                updateScore(score);
            }
        }
        
        private boolean isLineFull(int row) {
            for (int col = 0; col < BOARD_WIDTH; col++) {
                if (board[row][col] == null) {
                    return false;
                }
            }
            return true;
        }
        
        private void removeLine(int lineToRemove) {
            for (int row = lineToRemove; row > 0; row--) {
                System.arraycopy(board[row - 1], 0, board[row], 0, BOARD_WIDTH);
            }
            for (int col = 0; col < BOARD_WIDTH; col++) {
                board[0][col] = null;
            }
        }
        
        private int calculateScore(int linesCleared) {
            int baseScore = 5;
            if (linesCleared == 1) {
                return baseScore;
            } else if (linesCleared >= 2) {
                int primeIndex = linesCleared - 2;
                if (primeIndex < PRIMES.length) {
                    return baseScore * 2 * PRIMES[primeIndex];
                } else {
                    return baseScore * 2 * getNthPrime(primeIndex + 1);
                }
            }
            return 0;
        }
        
        private int getNthPrime(int n) {
            if (n <= PRIMES.length) {
                return PRIMES[n - 1];
            }
            int count = PRIMES.length;
            int num = PRIMES[PRIMES.length - 1] + 1;
            while (count < n) {
                boolean isPrime = true;
                for (int p : PRIMES) {
                    if (p * p > num) break;
                    if (num % p == 0) {
                        isPrime = false;
                        break;
                    }
                }
                if (isPrime) {
                    count++;
                    if (count == n) return num;
                }
                num++;
            }
            return num;
        }
        
        private void spawnNewPiece() {
            currentPiece = nextPiece;
            nextPiece = Tetromino.getRandomPiece(currentPiece.getColor());
            drawNextPiece();
            
            if (!canMove(currentPiece, 0, 0)) {
                gameOver();
            }
        }
        
        private void gameOver() {
            isRunning = false;
            timer.stop();
            TetrisGame.this.gameOver(score, difficultyName);
        }
        
        private void moveLeft() {
            if (canMove(currentPiece, -1, 0)) {
                currentPiece.moveLeft();
                repaint();
            }
        }
        
        private void moveRight() {
            if (canMove(currentPiece, 1, 0)) {
                currentPiece.moveRight();
                repaint();
            }
        }
        
        private void rotate() {
            Tetromino rotated = currentPiece.rotate();
            if (canMove(rotated, 0, 0)) {
                currentPiece = rotated;
                repaint();
            }
        }
        
        private void hardDrop() {
            while (canMove(currentPiece, 0, 1)) {
                currentPiece.moveDown();
            }
            placePiece();
            clearLines();
            spawnNewPiece();
            repaint();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            g.setColor(Color.DARK_GRAY);
            for (int row = 0; row < BOARD_HEIGHT; row++) {
                for (int col = 0; col < BOARD_WIDTH; col++) {
                    g.drawRect(col * BLOCK_SIZE, row * BLOCK_SIZE, BLOCK_SIZE, BLOCK_SIZE);
                }
            }
            
            for (int row = 0; row < BOARD_HEIGHT; row++) {
                for (int col = 0; col < BOARD_WIDTH; col++) {
                    if (board[row][col] != null) {
                        drawBlock(g, col, row, board[row][col]);
                    }
                }
            }
            
            if (currentPiece != null && isRunning) {
                int[][] shape = currentPiece.getShape();
                Color color = currentPiece.getColor();
                int x = currentPiece.getX();
                int y = currentPiece.getY();
                
                for (int row = 0; row < shape.length; row++) {
                    for (int col = 0; col < shape[row].length; col++) {
                        if (shape[row][col] == 1) {
                            int boardRow = y + row;
                            int boardCol = x + col;
                            if (boardRow >= 0) {
                                drawBlock(g, boardCol, boardRow, color);
                            }
                        }
                    }
                }
            }
            
            if (isPaused) {
                g.setColor(new Color(0, 0, 0, 150));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Color.WHITE);
                g.setFont(new Font("宋体", Font.BOLD, 36));
                String text = "已暂停";
                int textWidth = g.getFontMetrics().stringWidth(text);
                g.drawString(text, (getWidth() - textWidth) / 2, getHeight() / 2);
            }
            
            if (!isRunning && board[0][0] == null) {
                g.setColor(new Color(0, 0, 0, 150));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Color.WHITE);
                g.setFont(new Font("宋体", Font.BOLD, 24));
                String text = "点击开始游戏";
                int textWidth = g.getFontMetrics().stringWidth(text);
                g.drawString(text, (getWidth() - textWidth) / 2, getHeight() / 2);
            }
        }
        
        private void drawBlock(Graphics g, int col, int row, Color color) {
            int x = col * BLOCK_SIZE;
            int y = row * BLOCK_SIZE;
            
            g.setColor(color);
            g.fillRect(x + 2, y + 2, BLOCK_SIZE - 4, BLOCK_SIZE - 4);
            
            g.setColor(color.brighter());
            g.drawLine(x + 2, y + 2, x + BLOCK_SIZE - 3, y + 2);
            g.drawLine(x + 2, y + 2, x + 2, y + BLOCK_SIZE - 3);
            
            g.setColor(color.darker());
            g.drawLine(x + BLOCK_SIZE - 3, y + 3, x + BLOCK_SIZE - 3, y + BLOCK_SIZE - 3);
            g.drawLine(x + 3, y + BLOCK_SIZE - 3, x + BLOCK_SIZE - 3, y + BLOCK_SIZE - 3);
        }
        
        @Override
        public void keyPressed(KeyEvent e) {
            if (!isRunning) return;
            
            int key = e.getKeyCode();
            
            if (isPaused && key != KeyEvent.VK_P && key != KeyEvent.VK_ESCAPE) {
                return;
            }
            
            switch (key) {
                case KeyEvent.VK_LEFT:
                case KeyEvent.VK_A:
                    moveLeft();
                    break;
                case KeyEvent.VK_RIGHT:
                case KeyEvent.VK_D:
                    moveRight();
                    break;
                case KeyEvent.VK_DOWN:
                case KeyEvent.VK_S:
                    moveDown();
                    break;
                case KeyEvent.VK_UP:
                case KeyEvent.VK_W:
                    rotate();
                    break;
                case KeyEvent.VK_SPACE:
                    hardDrop();
                    break;
                case KeyEvent.VK_P:
                case KeyEvent.VK_ESCAPE:
                    togglePause();
                    break;
            }
        }
        
        @Override
        public void keyReleased(KeyEvent e) {}
        
        @Override
        public void keyTyped(KeyEvent e) {}
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new TetrisGame());
    }
}
