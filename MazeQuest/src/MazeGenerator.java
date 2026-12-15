// import java.util.Random;
// public class MazeGenerator {

//     private Random random = new Random();

//     public void generateMaze(Maze m) {

//         int rows = m.maze.length;
//         int cols = m.maze[0].length;

//         // Initially fill the maze with walls
//         for (int i = 0; i < rows; i++) {
//             for (int j = 0; j < cols; j++) {
//                 m.maze[i][j] = '#';
//             }
//         }

//         // Start generating from position (1,1)
//         generatePath(m.maze, 1, 1);

//         // Set starting and destination positions
//         m.setStartAndEnd(1, 1, rows - 2, cols - 2);
//     }

//     private void generatePath(char[][] maze, int row, int col) {

//         maze[row][col] = ' ';

//         // Four possible directions
//         int[][] directions = {
//             {-2, 0},
//             {2, 0},
//             {0, -2},
//             {0, 2}
//         };

//         // Randomly shuffle directions
//         for (int i = directions.length - 1; i > 0; i--) {

//             int j = random.nextInt(i + 1);

//             int[] temp = directions[i];
//             directions[i] = directions[j];
//             directions[j] = temp;
//         }

//         // Explore all directions
//         for (int[] dir : directions) {

//             int newRow = row + dir[0];
//             int newCol = col + dir[1];

//             if (newRow > 0 && newRow < maze.length - 1 &&
//                 newCol > 0 && newCol < maze[0].length - 1 &&
//                 maze[newRow][newCol] == '#') {

//                 maze[row + dir[0] / 2][col + dir[1] / 2] = ' ';

//                 generatePath(maze, newRow, newCol);
//             }
//         }
//     }
// }









import java.util.*;

public class MazeGenerator {
    private final Random random = new Random();

    public void generateMaze(Maze maze) {
        generateMaze(maze, 0);
    }

    public void generateMaze(Maze maze, int level) {
        boolean[][] visited = new boolean[maze.n][maze.n];
        carve(maze, visited, 0, 0);

        // Open selected internal walls to add loops.
        List<int[]> walls = new ArrayList<>();

        for (int r = 0; r < maze.n; r++) {
            for (int c = 0; c < maze.n; c++) {
                if (r + 1 < maze.n && maze.horizontal[r + 1][c]) {
                    walls.add(new int[]{r, c, 1});
                }
                if (c + 1 < maze.n && maze.vertical[r][c + 1]) {
                    walls.add(new int[]{r, c, 3});
                }
            }
        }

        Collections.shuffle(walls, random);
        // Early stages have more alternate routes; later stages become tighter.
        int divisor = 8 + Math.max(0, Math.min(11, level)) / 2;
        int count = Math.max(1, walls.size() / divisor);

        for (int i = 0; i < count && i < walls.size(); i++) {
            int[] wall = walls.get(i);
            maze.openWall(wall[0], wall[1], wall[2]);
        }
    }

    private void carve(Maze maze, boolean[][] visited, int r, int c) {
        visited[r][c] = true;

        List<Integer> directions =
            new ArrayList<>(Arrays.asList(0, 1, 2, 3));
        Collections.shuffle(directions, random);

        for (int d : directions) {
            int nr = r + Maze.DR[d];
            int nc = c + Maze.DC[d];

            if (maze.inside(nr, nc) && !visited[nr][nc]) {
                maze.openWall(r, c, d);
                carve(maze, visited, nr, nc);
            }
        }
    }
}