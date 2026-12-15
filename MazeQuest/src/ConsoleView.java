import java.util.Arrays;

public class ConsoleView {

    void display(GameSession game) {
        Maze maze = game.maze;

        char[][] screen = new char[2 * maze.n + 1][4 * maze.n + 1];

        for (char[] row : screen) {
            Arrays.fill(row, ' ');
        }

        for (int row = 0; row <= maze.n; row++) {
            for (int col = 0; col < maze.n; col++) {
                if (maze.horizontal[row][col]) {
                    for (int x = 0; x <= 4; x++) {
                        screen[2 * row][4 * col + x] = '*';
                    }
                }
            }
        }

        for (int row = 0; row < maze.n; row++) {
            for (int col = 0; col <= maze.n; col++) {
                if (maze.vertical[row][col]) {
                    for (int y = 0; y <= 2; y++) {
                        screen[2 * row + y][4 * col] = '*';
                    }
                }
            }
        }

        for (int cell : game.solution) {
            screen[2 * (cell / maze.n) + 1]
                  [4 * (cell % maze.n) + 2] = '*';
        }

        screen[1][2] = 'S';
        screen[2 * maze.n - 1][4 * maze.n - 2] = 'E';

        screen[2 * game.player.row + 1]
              [4 * game.player.col + 2] = 'P';

        for (char[] row : screen) {
            System.out.println(new String(row));
        }
    }
}
