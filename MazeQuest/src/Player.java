// public class Player {

//     int playerRow;
//     int playerCol;

//     int totalMoves = 0;

//     // Initialize player at starting position
//     public Player(Maze maze) {

//         playerRow = maze.startRow;
//         playerCol = maze.startCol;

//     }

//     // Move player according to user input
//     public boolean movePlayer(char direction, Maze maze) {

//         int newRow = playerRow;
//         int newCol = playerCol;

//         switch (Character.toUpperCase(direction)) {

//             case 'W':
//                 newRow--;
//                 break;

//             case 'S':
//                 newRow++;
//                 break;

//             case 'A':
//                 newCol--;
//                 break;

//             case 'D':
//                 newCol++;
//                 break;

//             default:
//                 System.out.println("Invalid direction!");
//                 return false;
//         }

//         // Validate movement
//         if (!maze.isWalkable(newRow, newCol)) {

//             System.out.println("You cannot move there! Wall detected.");
//             return false;

//         }

//         // Update player position
//         playerRow = newRow;
//         playerCol = newCol;

//         totalMoves++;

//         return true;
//     }

//     // Check whether player reached destination
//     public boolean hasWon(Maze maze) {

//         return playerRow == maze.endRow &&
//                playerCol == maze.endCol;

//     }
// }








public class Player {
    int row = 0, col = 0;
    int moves = 0;

    boolean move(char command, Maze maze) {
        int d = Maze.KEYS.indexOf(Character.toUpperCase(command));

        if (!maze.canMove(row, col, d)) {
            System.out.println("Wall ahead! Try another direction.");
            return false;
        }

        row += Maze.DR[d];
        col += Maze.DC[d];
        moves++;
        return true;
    }

    boolean hasWon(Maze maze) {
        return row == maze.n - 1 && col == maze.n - 1;
    }
}