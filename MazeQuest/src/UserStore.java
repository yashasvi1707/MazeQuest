import java.io.*;
import java.util.Properties;

/** Stores local player profiles and coin balances. */
public class UserStore {
    private static final String FILE = "maze-users.properties";
    private final Properties data = new Properties();

    public UserStore() {
        try (FileInputStream in = new FileInputStream(FILE)) { data.load(in); }
        catch (IOException ignored) { }
    }

    private String key(String email, String field) {
        return email.trim().toLowerCase().replaceAll("[^a-z0-9]", "_") + "." + field;
    }

    public boolean exists(String email) { return data.containsKey(key(email, "name")); }
    public String name(String email) { return data.getProperty(key(email, "name"), email); }

    /**
     * Returns the last-used local profile without asking the player to sign in
     * again. Existing profile files from earlier versions are also detected.
     * A default Explorer profile is created only on the very first launch.
     */
    public String getOrCreateActiveProfile() {
        String remembered = data.getProperty("app.lastEmail", "").trim();
        if (!remembered.isEmpty() && exists(remembered)) return remembered;

        // Migrate profiles created before automatic profile selection existed.
        String bestProfile = "";
        long latestLogin = Long.MIN_VALUE;
        for (String property : data.stringPropertyNames()) {
            if (!property.endsWith(".name")) continue;
            String profileId = property.substring(0, property.length() - 5);
            long lastLogin = 0L;
            try {
                lastLogin = Long.parseLong(data.getProperty(profileId + ".lastLogin", "0"));
            } catch (NumberFormatException ignored) { }
            if (bestProfile.isEmpty() || lastLogin > latestLogin) {
                bestProfile = profileId;
                latestLogin = lastLogin;
            }
        }
        if (!bestProfile.isEmpty()) {
            data.setProperty("app.lastEmail", bestProfile);
            save();
            return bestProfile;
        }

        // No profile exists yet: start directly with a local default player.
        String defaultId = "explorer@mazequest.local";
        if (!exists(defaultId)) login("Explorer", defaultId);
        data.setProperty("app.lastEmail", defaultId);
        save();
        return defaultId;
    }
    public int coins(String email) {
        try { return Math.max(0, Integer.parseInt(data.getProperty(key(email, "coins"), "0"))); }
        catch (NumberFormatException e) { return 0; }
    }

    public boolean login(String name, String email) {
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.isEmpty() || !cleanEmail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) return false;
        String k = key(cleanEmail, "name");
        if (!data.containsKey(k)) data.setProperty(k, cleanName);
        data.setProperty(key(cleanEmail, "lastLogin"), String.valueOf(System.currentTimeMillis()));
        data.setProperty("app.lastEmail", cleanEmail);
        return save();
    }

    public int hintTokens(String email) {
        try { return Math.max(0, Integer.parseInt(data.getProperty(key(email, "hintTokens"), "0"))); }
        catch (NumberFormatException e) { return 0; }
    }

    /** Purchases one hint token for 15 coins. */
    public boolean buyHint(String email) {
        if (email == null || email.trim().isEmpty() || coins(email) < 15) return false;
        data.setProperty(key(email, "coins"), String.valueOf(coins(email) - 15));
        data.setProperty(key(email, "hintTokens"), String.valueOf(hintTokens(email) + 1));
        return save();
    }

    public boolean useHintToken(String email) {
        int tokens = hintTokens(email);
        if (tokens <= 0) return false;
        data.setProperty(key(email, "hintTokens"), String.valueOf(tokens - 1));
        return save();
    }

    public int wins(String email) {
        try { return Math.max(0, Integer.parseInt(data.getProperty(key(email, "wins"), "0"))); }
        catch (NumberFormatException e) { return 0; }
    }

    /** Records a completed, reward-eligible run and its coin reward together. */
    public boolean awardWin(String email, int amount) {
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        if (cleanEmail.isEmpty() || amount < 0) return false;
        data.setProperty(key(cleanEmail, "coins"), String.valueOf(coins(cleanEmail) + amount));
        data.setProperty(key(cleanEmail, "wins"), String.valueOf(wins(cleanEmail) + 1));
        return save();
    }

    public boolean addCoins(String email, int amount) {
        if (amount <= 0) return true;
        data.setProperty(key(email, "coins"), String.valueOf(coins(email) + amount));
        return save();
    }



    public int worldPrice(String world) {
        switch (world) {
            case "Forest": return 40;
            case "Ice": return 80;
            case "Volcano": return 120;
            default: return 0;
        }
    }

    public java.util.Set<String> unlockedWorlds(String email) {
        java.util.Set<String> result = new java.util.LinkedHashSet<>();
        String stored = setting(email, "ownedWorlds", "Classic");
        for (String world : stored.split(",")) {
            String clean = world.trim();
            if (clean.equals("Classic") || clean.equals("Forest") || clean.equals("Ice") || clean.equals("Volcano")) {
                result.add(clean);
            }
        }
        result.add("Classic");
        return result;
    }

    public boolean isWorldUnlocked(String email, String world) {
        return unlockedWorlds(email).contains(world);
    }

    /** Deducts the unlock price and records ownership in one profile save. */
    public boolean unlockWorld(String email, String world) {
        if (isWorldUnlocked(email, world)) return true;
        int price = worldPrice(world);
        if (price <= 0 || coins(email) < price) return false;
        java.util.Set<String> owned = unlockedWorlds(email);
        owned.add(world);
        String coinsKey = key(email, "coins");
        String worldsKey = key(email, "ownedWorlds");
        String previousCoins = data.getProperty(coinsKey);
        String previousWorlds = data.getProperty(worldsKey);
        data.setProperty(coinsKey, String.valueOf(coins(email) - price));
        data.setProperty(worldsKey, String.join(",", owned));
        if (save()) return true;
        if (previousCoins == null) data.remove(coinsKey); else data.setProperty(coinsKey, previousCoins);
        if (previousWorlds == null) data.remove(worldsKey); else data.setProperty(worldsKey, previousWorlds);
        return false;
    }


    private int number(String email, String field) {
        try { return Math.max(0, Integer.parseInt(setting(email, field, "0"))); }
        catch (NumberFormatException ex) { return 0; }
    }
    public int undoTokens(String email) { return number(email, "undoTokens"); }
    public int moveTokens(String email) { return number(email, "moveTokens"); }
    public boolean buyMovePack(String email, int moves) {
        int price = moves == 5 ? 15 : moves == 10 ? 25 : moves == 20 ? 45 : -1;
        if (price < 0 || coins(email) < price) return false;
        data.setProperty(key(email, "coins"), String.valueOf(coins(email) - price));
        data.setProperty(key(email, "moveTokens"), String.valueOf(moveTokens(email) + moves));
        return save();
    }
    public boolean buyUndoPack(String email, int count) {
        int price = count == 1 ? 10 : count == 3 ? 25 : count == 5 ? 40 : -1;
        if (price < 0 || coins(email) < price) return false;
        data.setProperty(key(email, "coins"), String.valueOf(coins(email) - price));
        data.setProperty(key(email, "undoTokens"), String.valueOf(undoTokens(email) + count));
        return save();
    }
    public boolean useMoveTokens(String email, int count) {
        if (count <= 0 || moveTokens(email) < count) return false;
        data.setProperty(key(email, "moveTokens"), String.valueOf(moveTokens(email) - count)); return save();
    }
    public boolean useUndoToken(String email) {
        if (undoTokens(email) <= 0) return false;
        data.setProperty(key(email, "undoTokens"), String.valueOf(undoTokens(email) - 1)); return save();
    }

    public boolean addUndoTokens(String email, int count) {
        if (count <= 0) return false;
        data.setProperty(key(email, "undoTokens"), String.valueOf(undoTokens(email) + count));
        return save();
    }

    public String setting(String email, String field, String fallback) { return data.getProperty(key(email, field), fallback); }
    public boolean setSetting(String email, String field, String value) { data.setProperty(key(email, field), value); return save(); }
    public boolean spendCoins(String email, int amount) {
        if (amount < 0 || coins(email) < amount) return false;
        data.setProperty(key(email, "coins"), String.valueOf(coins(email) - amount));
        return save();
    }
    private boolean save() {
        try (FileOutputStream out = new FileOutputStream(FILE)) {
            data.store(out, "Maze Quest player profiles");
            return true;
        } catch (IOException e) { return false; }
    }
}
