import java.util.*;

public class GameSession {
    static final int[] SIZES = {11, 13, 15, 17, 19, 21, 23, 25, 27, 29, 31, 33};
    enum Action { RETRY, RESTART, SAME_CHALLENGE, NEXT_NORMAL, NEXT_CHALLENGE, NEW_MAZE }

    Maze maze;
    Player player;
    int level, minimum, limit, hints, solutions;
    int hintCell = -1;
    boolean challenge;
    boolean recordSaved = true;
    String world = "Classic";
    List<Integer> solution = Collections.emptyList();
    private final ScoreStore scores = new ScoreStore();
    private static final class MoveSnapshot {
        final int row, col, moves;
        final Set<Integer> collectedTreasures;
        MoveSnapshot(int row, int col, int moves, Set<Integer> collectedTreasures) {
            this.row = row; this.col = col; this.moves = moves;
            this.collectedTreasures = new HashSet<>(collectedTreasures);
        }
    }
    private final Deque<MoveSnapshot> moveHistory = new ArrayDeque<>();

    void start(int level, boolean challenge, boolean fresh) {
        start(level, challenge, fresh, "Classic");
    }

    void start(int level, boolean challenge, boolean fresh, String selectedWorld) {
        if (level < 0 || level >= SIZES.length) throw new IllegalArgumentException("Invalid level.");
        boolean generate = fresh || maze == null || this.level != level;
        if (generate) {
            maze = new Maze(SIZES[level]);
            new MazeGenerator().generateMaze(maze, level);
            maze.configureWorld(selectedWorld, level);
        }
        this.level = level;
        this.challenge = challenge;
        this.world = maze.world;
        player = new Player();
        List<Integer> route = maze.path(0, 0);
        minimum = route.size() - 1;
        if (minimum < 0) throw new IllegalStateException("No exit route.");
        limit = minimum + (challenge ? 0 : Math.max(5, minimum / 4));
        hints = solutions = 0;
        moveHistory.clear();
        hintCell = -1;
        solution = Collections.emptyList();
        recordSaved = true;
    }

    int movesLeft() { return Math.max(0, limit - player.moves); }
    boolean won() { return player.hasWon(maze); }
    boolean finished() { return won() || movesLeft() == 0; }

    boolean move(char key) {
        if (finished()) return false;
        MoveSnapshot previous = new MoveSnapshot(player.row, player.col, player.moves, maze.collectedTreasures);
        if (!player.move(key, maze)) return false;
        moveHistory.push(previous);
        solution = Collections.emptyList();
        hintCell = -1;
        if (won()) recordSaved = scores.save(this);
        return true;
    }


    boolean canUndo() { return !won() && !moveHistory.isEmpty(); }

    boolean undoMove() {
        if (!canUndo()) return false;
        MoveSnapshot previous = moveHistory.pop();
        player.row = previous.row;
        player.col = previous.col;
        player.moves = previous.moves;
        maze.collectedTreasures.clear();
        maze.collectedTreasures.addAll(previous.collectedTreasures);
        solution = Collections.emptyList();
        hintCell = -1;
        recordSaved = true;
        return true;
    }

    void addExtraMoves(int amount) {
        if (amount > 0 && !won()) limit += amount;
    }

    boolean showHint() {
        if (challenge || finished()) return false;
        List<Integer> path = maze.path(player.row, player.col);
        if (path.size() < 2) return false;
        hintCell = path.get(1);
        hints++;
        return true;
    }

    void showSolution() {
        if (challenge || finished()) return;
        solution = maze.path(player.row, player.col);
        hintCell = -1;
        solutions++;
    }

    int stars() {
        if (!won() || solutions > 0) return 0;
        if (challenge || (player.moves == minimum && hints == 0)) return 3;
        int extra = limit - minimum;
        return hints <= 1 && player.moves - minimum <= extra / 2 ? 2 : 1;
    }

    int bestRating() { return scores.best(this); }

    List<Action> actions() {
        List<Action> options = new ArrayList<>();
        if (finished()) {
            if (!won()) options.add(Action.RETRY);
            else {
                if (!challenge) options.add(Action.SAME_CHALLENGE);
                if (level < SIZES.length - 1) {
                    options.add(Action.NEXT_NORMAL);
                    options.add(Action.NEXT_CHALLENGE);
                }
            }
        }
        options.add(Action.NEW_MAZE);
        return options;
    }

    void choose(Action action) {
        if (action == Action.RESTART) { start(level, challenge, false, world); return; }
        if (!actions().contains(action)) throw new IllegalStateException("Action unavailable.");
        switch (action) {
            case RETRY: start(level, challenge, false, world); break;
            case SAME_CHALLENGE: start(level, true, false, world); break;
            case NEXT_NORMAL: start(level + 1, false, true, world); break;
            case NEXT_CHALLENGE: start(level + 1, true, true, world); break;
            case NEW_MAZE: start(level, challenge, true, world); break;
            default: break;
        }
    }
}
