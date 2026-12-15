import java.io.*;
import java.util.Properties;

public class ScoreStore {

    private final Properties records = new Properties();
    private static final String FILE = "maze-records.properties";

    public ScoreStore() {
        try (FileInputStream input = new FileInputStream(FILE)) {
            records.load(input);
        } catch (IOException | IllegalArgumentException e) {
            records.clear();
        }
    }

    private String key(GameSession game) {
        return (game.challenge ? "CHALLENGE" : "NORMAL")
            + ".level" + (game.level + 1);
    }

    int best(GameSession game) {
        try {
            int rating = Integer.parseInt(
                records.getProperty(key(game), "0")
            );

            return rating >= 0 && rating <= 3 ? rating : 0;

        } catch (NumberFormatException e) {
            return 0;
        }
    }


    int bestNormal(int level) { return bestFor("NORMAL", level); }
    int bestChallenge(int level) { return bestFor("CHALLENGE", level); }

    private int bestFor(String mode, int level) {
        try {
            int rating = Integer.parseInt(records.getProperty(mode + ".level" + (level + 1), "0"));
            return rating >= 0 && rating <= 3 ? rating : 0;
        } catch (NumberFormatException ex) { return 0; }
    }

    boolean completed(int level) {
        return bestNormal(level) > 0 || bestChallenge(level) > 0;
    }

    boolean save(GameSession game) {
        int rating = game.stars();

        if (rating <= best(game)) {
            return true;
        }

        records.setProperty(key(game), String.valueOf(rating));

        try (FileOutputStream output = new FileOutputStream(FILE)) {
            records.store(output, "Maze Quest best ratings");
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
