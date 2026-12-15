import java.util.*;

/** Lightweight regression tests for maze generation and core game rules. */
public class TestMazeQuest {
    private static int tests = 0;

    private static void check(boolean condition, String message) {
        tests++;
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        int[] sizes = GameSession.SIZES;
        String[] worlds = {"Classic", "Forest", "Ice", "Volcano"};

        // Every selected stage uses its own size, level profile and matching world setup.
        for (int level = 0; level < sizes.length; level++) {
            for (String world : worlds) {
                Maze stageMaze = new Maze(sizes[level]);
                new MazeGenerator().generateMaze(stageMaze, level);
                stageMaze.configureWorld(world, level);
                check(stageMaze.level == level, "stage identity not stored");
                check(stageMaze.world.equals(world), "world identity not stored");
                check(stageMaze.path(0, 0).size() > 1, "stage-specific route missing");
            }
        }

        for (int size : sizes) {
            for (String world : worlds) {
                for (int run = 0; run < 10; run++) {
                    Maze maze = new Maze(size);
                    new MazeGenerator().generateMaze(maze);
                    maze.configureWorld(world);
                    List<Integer> path = maze.path(0, 0);
                    check(path.size() > 1, "route missing: " + size + " " + world);
                    check(path.get(0) == 0 && path.get(path.size() - 1) == size * size - 1,
                        "bad route endpoints");
                    for (int id : path) check(!maze.obstacleCells.contains(id), "obstacle on route");
                    check(maze.treasureCells.size() == 3, "expected three treasures");
                }
            }
        }

        GameSession normal = new GameSession();
        normal.start(0, false, true, "Classic");
        List<Integer> route = normal.maze.path(0, 0);
        char firstMove = normal.maze.direction(route.get(0), route.get(1));
        check(normal.move(firstMove), "first valid move rejected");
        check(normal.canUndo(), "undo unavailable after a valid move");
        normal.player.moves = normal.limit;
        check(normal.finished(), "move limit should end the run");
        check(normal.canUndo(), "undo should remain available after move limit");
        check(normal.undoMove(), "undo failed after move limit");
        check(normal.player.row == 0 && normal.player.col == 0 && normal.player.moves == 0,
            "undo did not restore player position and move count");

        normal.player.moves = normal.limit;
        int previousLimit = normal.limit;
        normal.addExtraMoves(5);
        check(normal.limit == previousLimit + 5, "extra moves failed at zero moves");

        normal.start(0, false, true, "Classic");
        List<Integer> treasurePath = normal.maze.path(0, 0);
        int treasureStep = -1;
        for (int i = 1; i < treasurePath.size(); i++) {
            if (normal.maze.treasureCells.contains(treasurePath.get(i))) {
                treasureStep = i;
                break;
            }
        }
        check(treasureStep > 0, "treasure not placed on route");
        for (int i = 1; i <= treasureStep; i++) {
            char direction = normal.maze.direction(treasurePath.get(i - 1), treasurePath.get(i));
            check(normal.move(direction), "route move to treasure failed");
            normal.maze.collectTreasure(normal.player.row, normal.player.col);
        }
        check(normal.maze.collectedTreasures.contains(treasurePath.get(treasureStep)),
            "treasure was not collected");
        check(normal.undoMove(), "undo on treasure cell failed");
        check(!normal.maze.collectedTreasures.contains(treasurePath.get(treasureStep)),
            "undo did not restore treasure state");

        GameSession challenge = new GameSession();
        challenge.start(0, true, true, "Classic");
        int challengeLimit = challenge.limit;
        List<Integer> challengePath = challenge.maze.path(0, 0);
        char challengeStep = challenge.maze.direction(challengePath.get(0), challengePath.get(1));
        check(challenge.move(challengeStep), "Challenge move failed");
        check(challenge.canUndo(), "Challenge should allow direct undo");
        check(challenge.undoMove(), "Challenge undo failed");
        check(challenge.player.moves == 0, "Challenge undo did not restore move count");
        challenge.addExtraMoves(5);
        check(challenge.limit == challengeLimit + 5, "Challenge +5 moves did not increase limit");

        System.out.println("PASS: " + tests + " assertions");
    }
}
