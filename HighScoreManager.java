import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class HighScoreManager {
    private static final String SCORE_FILE = "tetris_scores.txt";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    private List<ScoreEntry> scores;
    
    public HighScoreManager() {
        scores = loadScores();
    }
    
    public boolean addScore(int score, String difficulty) {
        ScoreEntry entry = new ScoreEntry(score, difficulty, LocalDateTime.now().format(DATE_FORMAT));
        scores.add(entry);
        Collections.sort(scores, (a, b) -> Integer.compare(b.score, a.score));
        
        if (scores.size() > 20) {
            scores = scores.subList(0, 20);
        }
        
        saveScores();
        
        return score == getHighScore();
    }
    
    public int getHighScore() {
        if (scores.isEmpty()) {
            return 0;
        }
        return scores.get(0).score;
    }
    
    public List<ScoreEntry> getAllScores() {
        return new ArrayList<>(scores);
    }
    
    private List<ScoreEntry> loadScores() {
        List<ScoreEntry> loaded = new ArrayList<>();
        Path path = Paths.get(SCORE_FILE);
        
        if (!Files.exists(path)) {
            return loaded;
        }
        
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    try {
                        int score = Integer.parseInt(parts[0].trim());
                        String difficulty = parts[1].trim();
                        String date = parts[2].trim();
                        loaded.add(new ScoreEntry(score, difficulty, date));
                    } catch (NumberFormatException e) {
                        // 忽略无效行
                    }
                }
            }
            Collections.sort(loaded, (a, b) -> Integer.compare(b.score, a.score));
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return loaded;
    }
    
    private void saveScores() {
        Path path = Paths.get(SCORE_FILE);
        
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            for (ScoreEntry entry : scores) {
                writer.write(String.format("%d|%s|%s%n", entry.score, entry.difficulty, entry.date));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static class ScoreEntry {
        public final int score;
        public final String difficulty;
        public final String date;
        
        public ScoreEntry(int score, String difficulty, String date) {
            this.score = score;
            this.difficulty = difficulty;
            this.date = date;
        }
    }
}
