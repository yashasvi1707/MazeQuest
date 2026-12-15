import java.util.*;

/** Grid maze with world-specific blocked hazards and collectible treasure cells. */
public class Maze {
    final int n;
    final boolean[][] horizontal;
    final boolean[][] vertical;

    static final int[] DR = {-1, 1, 0, 0};
    static final int[] DC = {0, 0, -1, 1};
    static final String KEYS = "WSAD";

    final Set<Integer> obstacleCells = new HashSet<>();
    final Set<Integer> treasureCells = new HashSet<>();
    final Set<Integer> collectedTreasures = new HashSet<>();
    String world = "Classic";
    int level = 0;

    public Maze(int size) {
        n = size;
        horizontal = new boolean[n + 1][n];
        vertical = new boolean[n][n + 1];
        for (boolean[] row : horizontal) Arrays.fill(row, true);
        for (boolean[] row : vertical) Arrays.fill(row, true);
    }

    boolean inside(int row, int col) {
        return row >= 0 && row < n && col >= 0 && col < n;
    }

    int cellId(int row, int col) { return row * n + col; }
    boolean isObstacle(int row, int col) { return obstacleCells.contains(cellId(row, col)); }
    boolean hasTreasure(int row, int col) {
        int id = cellId(row, col);
        return treasureCells.contains(id) && !collectedTreasures.contains(id);
    }

    /** Returns true only once for each treasure in this maze. */
    boolean collectTreasure(int row, int col) {
        int id = cellId(row, col);
        return treasureCells.contains(id) && collectedTreasures.add(id);
    }

    boolean canMove(int row, int col, int direction) {
        if (direction < 0 || direction > 3 || !inside(row, col)) return false;
        int nextRow = row + DR[direction], nextCol = col + DC[direction];
        if (!inside(nextRow, nextCol) || isObstacle(nextRow, nextCol)) return false;
        switch (direction) {
            case 0: return !horizontal[row][col];
            case 1: return !horizontal[row + 1][col];
            case 2: return !vertical[row][col];
            default: return !vertical[row][col + 1];
        }
    }

    void openWall(int row, int col, int direction) {
        switch (direction) {
            case 0: horizontal[row][col] = false; break;
            case 1: horizontal[row + 1][col] = false; break;
            case 2: vertical[row][col] = false; break;
            case 3: vertical[row][col + 1] = false; break;
            default: throw new IllegalArgumentException("Invalid direction.");
        }
    }

    /**
     * Adds a small number of world-specific blocked cells away from the original
     * shortest route, then places three treasures on that guaranteed route.
     * This keeps every generated maze solvable even with obstacles enabled.
     */
    void configureWorld(String selectedWorld) {
        configureWorld(selectedWorld, 0);
    }

    void configureWorld(String selectedWorld, int selectedLevel) {
        world = normalizeWorld(selectedWorld);
        level = Math.max(0, Math.min(11, selectedLevel));
        obstacleCells.clear();
        treasureCells.clear();
        collectedTreasures.clear();

        List<Integer> safeRoute = path(0, 0);
        if (safeRoute.size() < 2) throw new IllegalStateException("Maze has no route to its exit.");

        Set<Integer> routeCells = new HashSet<>(safeRoute);
        List<Integer> candidates = new ArrayList<>();
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                int id = cellId(r, c);
                if (id != 0 && id != n * n - 1 && !routeCells.contains(id)) candidates.add(id);
            }
        }
        Collections.shuffle(candidates, new Random(System.nanoTime() ^ n));

        // Later stages add more off-route hazards while keeping the guaranteed route clear.
        int obstacleCount = Math.min(candidates.size(), Math.max(3, n / 3 + level / 2));
        for (int i = 0; i < obstacleCount; i++) obstacleCells.add(candidates.get(i));

        // Place treasures at spaced positions on the guaranteed route.
        int[] fractions = {1, 2, 3};
        for (int fraction : fractions) {
            int index = Math.min(safeRoute.size() - 2,
                Math.max(1, (safeRoute.size() - 1) * fraction / 4));
            treasureCells.add(safeRoute.get(index));
        }
    }

    private String normalizeWorld(String value) {
        if ("Forest".equals(value) || "Ice".equals(value) || "Volcano".equals(value)) return value;
        return "Classic";
    }

    List<Integer> path(int row, int col) {
        List<Integer> result = new ArrayList<>();
        if (!inside(row, col) || isObstacle(row, col)) return result;

        int start = cellId(row, col);
        int end = n * n - 1;
        int[] parent = new int[n * n];
        Arrays.fill(parent, -1);
        parent[start] = start;
        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(start);

        while (!queue.isEmpty() && parent[end] == -1) {
            int cell = queue.remove();
            int r = cell / n, c = cell % n;
            for (int d = 0; d < 4; d++) {
                if (!canMove(r, c, d)) continue;
                int next = cellId(r + DR[d], c + DC[d]);
                if (parent[next] == -1) {
                    parent[next] = cell;
                    queue.add(next);
                }
            }
        }
        if (parent[end] == -1) return result;
        for (int cell = end; ; cell = parent[cell]) {
            result.add(cell);
            if (cell == start) break;
        }
        Collections.reverse(result);
        return result;
    }

    char direction(int from, int to) {
        int rowChange = to / n - from / n;
        int colChange = to % n - from % n;
        for (int d = 0; d < 4; d++) {
            if (DR[d] == rowChange && DC[d] == colChange) return KEYS.charAt(d);
        }
        throw new IllegalArgumentException("Not neighbouring cells.");
    }
}
