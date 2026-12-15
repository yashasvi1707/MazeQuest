// import java.util.Scanner;
// public class Main {

//     public static void main(String[] args) {

//         Scanner sc = new Scanner(System.in);

//         Maze m = new Maze();

//         MazeGenerator generator = new MazeGenerator();

//         generator.generateMaze(m);

//         Player p = new Player(m);

//         System.out.println("========== MAZE QUEST ==========");

//         while (!p.hasWon(m)) {

//             m.displayMaze(p);

//             System.out.println("\nMoves: " + p.totalMoves);

//             System.out.print("Enter movement (W/A/S/D) or Q to quit: ");

//             char direction = sc.next().charAt(0);

//             if (Character.toUpperCase(direction) == 'Q') {

//                 System.out.println("Game exited!");
//                 break;

//             }

//             p.movePlayer(direction, m);

//         }

//         if (p.hasWon(m)) {

//             System.out.println("\n================================");
//             System.out.println("          YOU WON!");
//             System.out.println("================================");

//             System.out.println("Total Moves: " + p.totalMoves);

//         }

//         sc.close();
//     }
// }











import java.util.*;

public class Main {

    static Scanner sc = new Scanner(System.in);
    static ConsoleView view = new ConsoleView();

    public static void main(String[] args) {
        // Launch the updated Swing game (login, profiles, coins and keyboard controls).
        javax.swing.SwingUtilities.invokeLater(() -> new GameWindow().setVisible(true));
    }

    static void play(boolean challenge) {
        GameSession game = new GameSession();
        game.start(0, challenge, true);

        while (true) {
            while (!game.finished()) {
                view.display(game);

                System.out.println("Level " + (game.level + 1)
                    + (game.challenge ? " / Challenge" : " / Normal")
                    + " | Moves Left: " + game.movesLeft());

                String command = input();

                if (command.equals("Q")) return;

                switch (command) {
                    case "R":
                        game.choose(GameSession.Action.NEW_MAZE);
                        break;

                    case "H":
                        if (game.showHint()) {
                            int current = game.player.row * game.maze.n
                                + game.player.col;

                            System.out.println("Next move: "
                                + game.maze.direction(
                                    current, game.hintCell
                                ));
                        } else {
                            System.out.println("Hint unavailable.");
                        }
                        break;

                    case "V":
                        game.showSolution();
                        break;

                    default:
                        if (command.length() == 1
                                && "WASD".contains(command)) {
                            if (!game.move(command.charAt(0))) {
                                System.out.println("Wall ahead.");
                            }
                        } else {
                            System.out.println("Invalid command.");
                        }
                }
            }

            view.display(game);

            System.out.println(game.won()
                ? "LEVEL COMPLETE!" : "NO MOVES LEFT!");

            System.out.println("Moves: " + game.player.moves
                + " | Minimum: " + game.minimum
                + " | Hints: " + game.hints
                + " | Stars: " + game.stars()
                + " | Best: " + game.bestRating());

            if (!game.recordSaved) {
                System.out.println("Record could not be saved to file.");
            }

            List<GameSession.Action> options = game.actions();

            for (int i = 0; i < options.size(); i++) {
                System.out.println((i + 1) + ". "
                    + options.get(i).name().replace('_', ' '));
            }

            System.out.println("Q. Main Menu");

            while (true) {
                String choice = input();
                if (choice.equals("Q")) return;

                try {
                    int index = Integer.parseInt(choice) - 1;

                    if (index >= 0 && index < options.size()) {
                        game.choose(options.get(index));
                        break;
                    }
                } catch (NumberFormatException ignored) {
                }

                System.out.println("Choose a listed option.");
            }
        }
    }

    static String input() {
        System.out.print("> ");
        return sc.hasNextLine()
            ? sc.nextLine().trim().toUpperCase(Locale.ROOT) : "Q";
    }
}