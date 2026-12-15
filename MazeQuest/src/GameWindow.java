import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.IdentityHashMap;
import java.util.Map;

public class GameWindow extends JFrame {

    private final GameSession game = new GameSession();
    private final UserStore users = new UserStore();
    private String activeEmail = "";
    private String activeName = "";
    private int coinsEarnedThisRun = 0;
    private boolean rewardProcessed = false;
    private final JLabel profileLabel = Theme.text("", 13, Theme.TEAL);

    private final CardLayout screens = new CardLayout();
    private final JPanel root = new JPanel(screens);
    private final MazePanel board = new MazePanel();

    private final JLabel heading = Theme.text("", 24, Theme.TEXT);
    private final JLabel subtitle = Theme.text("", 13, Theme.MUTED);
    private final JLabel moves = Theme.text("", 64, Theme.GOLD);
    private final JLabel used = Theme.text("", 13, Theme.MUTED);
    private final JLabel hints = Theme.text("", 13, Theme.MUTED);
    private final JLabel treasureStatus = Theme.text("", 13, Theme.GOLD);
    private final JLabel best = Theme.text("", 13, Theme.MUTED);
    private final JLabel notice = Theme.text("", 13, Theme.TEAL);

    private final JProgressBar progress = new JProgressBar();

    private JButton hintButton;
    private JButton solutionButton;
    private JButton challengeUndoButton;
    private JButton challengeMovesButton;
    private boolean playing;
    private boolean paused;
    private final Map<JDialog, JPanel> dialogPanels = new IdentityHashMap<>();
    private long elapsedMillis;
    private long runStartedAt;
    private final JLabel timerLabel = Theme.text("00:00", 18, Theme.GOLD);
    private final Timer clock = new Timer(250, e -> updateClock());

    public GameWindow() {
        super("Maze Quest | Find your way");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Reuse the last local player automatically; no sign-in screen on launch.
        activeEmail = users.getOrCreateActiveProfile();
        activeName = users.name(activeEmail);
        String savedWorld = users.setting(activeEmail, "world", "Classic");
        if (!users.isWorldUnlocked(activeEmail, savedWorld)) {
            savedWorld = "Classic";
            users.setSetting(activeEmail, "world", savedWorld);
        }
        Theme.setWorld(savedWorld);
        profileLabel.setText(activeName + "  /  " + users.coins(activeEmail) + " coins");

        root.setBackground(Theme.BG);
        root.add(home(), "home");
        root.add(gameScreen(), "game");

        setContentPane(root);
        bindKeys();

        setSize(1180, 820);
        setMinimumSize(new Dimension(1000, 720));
        setLocationRelativeTo(null);

        screens.show(root, "home");
    }

    private void restartGame() {
        if (!playing) return;
        int answer = JOptionPane.showConfirmDialog(this,
            "Restart this same maze from the beginning?", "Restart maze",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            game.start(game.level, game.challenge, false, users.setting(activeEmail, "world", "Classic"));
            rewardProcessed = false;
            coinsEarnedThisRun = 0;
            showAttempt();
        } else {
            restoreGameKeyboardFocus();
        }
    }

    private JPanel home() {
        JPanel home = new WorldBackdrop(users.setting(activeEmail, "world", "Classic"), new BorderLayout(22, 18));
        home.setBorder(new EmptyBorder(24, 30, 22, 30));

        String world = users.setting(activeEmail, "world", "Classic");
        JPanel homeTop = new JPanel(new BorderLayout(16, 0));
        homeTop.setOpaque(false);

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);
        brand.add(new WorldMark(world, 48));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel brandName = Theme.text("MAZE QUEST", 19, Theme.TEXT);
        brandName.setFont(Theme.font(Font.BOLD, 19));
        brandText.add(brandName);
        brandText.add(Theme.text("ADVENTURE HUB", 10, Theme.MUTED));
        brand.add(brandText);
        homeTop.add(brand, BorderLayout.WEST);

        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        topActions.setOpaque(false);
        JButton changeWorld = Theme.button("CHANGE WORLD  ›", false, this::customizeWorld);
        topActions.add(new WorldMark(world, 25));
        topActions.add(changeWorld);
        topActions.add(profileLabel);
        homeTop.add(topActions, BorderLayout.EAST);
        home.add(homeTop, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 18, 0));
        content.setOpaque(false);

        JPanel leftStack = new JPanel();
        leftStack.setOpaque(false);
        leftStack.setLayout(new BoxLayout(leftStack, BoxLayout.Y_AXIS));

        JPanel playCard = Theme.card();
        playCard.setLayout(new BoxLayout(playCard, BoxLayout.Y_AXIS));
        Theme.add(playCard, Theme.text("01  /  PLAY", 11, Theme.TEAL));
        Theme.gap(playCard, 7);
        JLabel playTitle = Theme.text("Choose your adventure", 22, Theme.TEXT);
        playTitle.setFont(Theme.font(Font.BOLD, 22));
        Theme.add(playCard, playTitle);
        Theme.gap(playCard, 14);
        Theme.add(playCard, Theme.button("▶  Start exploring  ·  Normal", true, () -> begin(false)));
        Theme.gap(playCard, 9);
        Theme.add(playCard, Theme.button("⚡  Take the challenge", false, () -> begin(true)));
        Theme.gap(playCard, 8);
        Theme.add(playCard, Theme.text("12 levels  ·  Random layouts  ·  Keyboard movement", 12, Theme.MUTED));
        leftStack.add(playCard);
        leftStack.add(Box.createVerticalStrut(14));

        JPanel hubCard = Theme.card();
        hubCard.setLayout(new BoxLayout(hubCard, BoxLayout.Y_AXIS));
        Theme.add(hubCard, Theme.text("02  /  TOOLS & HELP", 11, Theme.GOLD));
        Theme.gap(hubCard, 8);
        JLabel hubTitle = Theme.text("Hints and game guide", 20, Theme.TEXT);
        hubTitle.setFont(Theme.font(Font.BOLD, 20));
        Theme.add(hubCard, hubTitle);
        Theme.gap(hubCard, 12);
        Theme.add(hubCard, Theme.button("🪙  Item shop", false, this::openShop));
        Theme.gap(hubCard, 8);
        Theme.add(hubCard, Theme.button("?  How to play", false, this::instructions));
        leftStack.add(hubCard);

        JScrollPane menuScroll = new JScrollPane(leftStack);
        menuScroll.setBorder(null);
        menuScroll.setOpaque(false);
        menuScroll.getViewport().setOpaque(false);
        menuScroll.getVerticalScrollBar().setUnitIncrement(18);
        menuScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        content.add(menuScroll);

        JPanel right = Theme.card();
        right.setLayout(new BorderLayout(12, 14));
        JPanel worldHeader = new JPanel(new BorderLayout(12, 0));
        worldHeader.setOpaque(false);
        worldHeader.add(new WorldMark(world, 76), BorderLayout.WEST);
        JPanel worldText = new JPanel();
        worldText.setOpaque(false);
        worldText.setLayout(new BoxLayout(worldText, BoxLayout.Y_AXIS));
        Theme.add(worldText, Theme.text("YOUR ACTIVE WORLD", 10, Theme.MUTED));
        JLabel worldName = Theme.text(world.toUpperCase(), 25, WorldMark.accent(world));
        worldName.setFont(Theme.font(Font.BOLD, 25));
        Theme.add(worldText, worldName);
        Theme.add(worldText, Theme.text(WorldMark.description(world), 12, Theme.MUTED));
        worldHeader.add(worldText, BorderLayout.CENTER);
        right.add(worldHeader, BorderLayout.NORTH);

        GameSession demo = new GameSession();
        demo.start(0, false, true, world);
        demo.showSolution();
        MazePanel preview = new MazePanel();
        preview.setWorld(world);
        preview.setGame(demo);
        right.add(preview, BorderLayout.CENTER);

        JPanel summary = new JPanel(new GridLayout(1, 3, 8, 0));
        summary.setOpaque(false);
        summary.add(statTile("COINS", String.valueOf(users.coins(activeEmail)), Theme.GOLD));
        summary.add(statTile("VICTORIES", String.valueOf(users.wins(activeEmail)), Theme.TEAL));
        summary.add(statTile("HINT TOKENS", String.valueOf(users.hintTokens(activeEmail)), Theme.PURPLE));
        right.add(summary, BorderLayout.SOUTH);
        content.add(right);

        home.add(content, BorderLayout.CENTER);
        home.add(Theme.text("MAZE QUEST  ·  EXPLORE WORLDS  ·  COLLECT TREASURES  ·  REACH THE EXIT", 10, Theme.MUTED), BorderLayout.SOUTH);
        return home;
    }

    private JPanel statTile(String caption, String value, Color accent) {
        JPanel tile = new JPanel();
        tile.setOpaque(false);
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        JLabel number = Theme.text(value, 22, accent);
        number.setFont(Theme.font(Font.BOLD, 22));
        number.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel label = Theme.text(caption, 9, Theme.MUTED);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        tile.add(number);
        tile.add(Box.createVerticalStrut(3));
        tile.add(label);
        return tile;
    }

    private JPanel gameScreen() {
        JPanel screen = new WorldBackdrop(users.setting(activeEmail, "world", "Classic"), new BorderLayout(20, 14));
        screen.setBorder(new EmptyBorder(25, 28, 20, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel titles = Theme.column();
        Theme.add(titles, heading);
        Theme.gap(titles, 6);
        Theme.add(titles, subtitle);

        top.add(titles, BorderLayout.CENTER);
        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topActions.setOpaque(false);
        topActions.add(Theme.button("Pause / P", false, this::togglePause));
        topActions.add(Theme.button("Main menu", false, this::askHome));
        top.add(topActions, BorderLayout.EAST);

        screen.add(top, BorderLayout.NORTH);

        JPanel centre = new JPanel(new BorderLayout());
        centre.setOpaque(false);
        centre.add(board, BorderLayout.CENTER);

        JLabel legend = Theme.text(
            "MOUSE = YOU   /   CHEESE = EXIT   /   GOLD = TREASURE   /   WORLD MARKS = BLOCKED HAZARDS",
            11, Theme.MUTED
        );

        legend.setHorizontalAlignment(SwingConstants.CENTER);
        centre.add(legend, BorderLayout.SOUTH);

        screen.add(centre, BorderLayout.CENTER);

        JPanel side = Theme.card();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(245, 900));

        Theme.add(side, Theme.text("RUN STATUS", 11, Theme.TEAL));
        Theme.gap(side, 5);
        Theme.add(side, Theme.text("MAKE EVERY MOVE COUNT", 11, Theme.MUTED));

        Theme.gap(side, 12);
        Theme.add(side, moves);
        Theme.add(side, Theme.text("MOVES LEFT", 12, Theme.GOLD));
        Theme.gap(side, 12);
        Theme.add(side, Theme.text("TIME ELAPSED", 11, Theme.MUTED));
        Theme.gap(side, 4);
        Theme.add(side, timerLabel);
        Theme.gap(side, 15);

        progress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 7));
        progress.setPreferredSize(new Dimension(210, 7));
        progress.setBorderPainted(false);
        progress.setBackground(Theme.BG);

        Theme.add(side, progress);
        Theme.gap(side, 12);
        Theme.add(side, used);
        Theme.gap(side, 12);
        Theme.add(side, hints);
        Theme.gap(side, 8);
        Theme.add(side, treasureStatus);
        Theme.gap(side, 8);
        Theme.add(side, best);
        Theme.gap(side, 28);

        Theme.add(side, Theme.text("MAZE ACTIONS", 11, Theme.TEAL));
        Theme.gap(side, 5);
        hintButton = Theme.button("Use hint / H", false, this::hint);
        solutionButton = Theme.button(
            "Show solution / V", false, this::solution
        );

        Theme.add(side, hintButton);
        Theme.gap(side, 10);
        Theme.add(side, solutionButton);
        Theme.gap(side, 10);
        challengeUndoButton = Theme.button("Undo Last Move", false, this::undoMove);
        challengeMovesButton = Theme.button("Add 1 Move", false, this::addChallengeMoves);
        Theme.add(side, challengeUndoButton);
        Theme.gap(side, 8);
        Theme.add(side, challengeMovesButton);
        Theme.gap(side, 10);
        // Purchasable items remain grouped under one Item Shop entry.
        Theme.add(side, Theme.button("Item Shop", false, this::openShop));
        Theme.gap(side, 10);

        Theme.add(side, Theme.button("Restart this maze", false, this::restartGame));
        Theme.gap(side, 10);
        Theme.add(side, Theme.button("Generate new maze / R", false, this::askNewMaze));

        Theme.gap(side, 18);
        Theme.add(side, Theme.text("PREFERENCES", 11, Theme.TEAL));
        Theme.gap(side, 5);

        JCheckBox trail = new JCheckBox("Show my trail", true);
        trail.setOpaque(false);
        trail.setForeground(Theme.MUTED);
        trail.setFont(Theme.font(Font.PLAIN, 13));
        trail.addActionListener(e -> {
            board.showTrail(trail.isSelected());
            restoreGameKeyboardFocus();
        });

        Theme.add(side, trail);
        side.add(Box.createVerticalGlue());

        Theme.gap(side, 18);
        Theme.add(side, Theme.text("CONTROLS", 11, Theme.TEAL));
        Theme.gap(side, 12);
        Theme.add(side, Theme.text(
            "Arrow keys or W A S D", 14, Theme.TEXT
        ));

        Theme.gap(side, 8);

        JScrollPane sideScroll = new JScrollPane(
            side,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        sideScroll.setPreferredSize(new Dimension(280, 500));
        sideScroll.setBorder(null);
        sideScroll.setOpaque(false);
        sideScroll.getViewport().setOpaque(false);
        sideScroll.getVerticalScrollBar().setUnitIncrement(20);
        sideScroll.getVerticalScrollBar().setBlockIncrement(180);
        sideScroll.setWheelScrollingEnabled(true);
        sideScroll.getViewport().setScrollMode(JViewport.BLIT_SCROLL_MODE);
        sideScroll.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
        screen.add(sideScroll, BorderLayout.EAST);
        screen.add(notice, BorderLayout.SOUTH);

        return screen;
    }

    private void begin(boolean challenge) {
        String world = users.setting(activeEmail, "world", "Classic");
        final int[] selectedLevel = {-1};
        LevelSelectDialog picker = new LevelSelectDialog(this, world, challenge, level -> selectedLevel[0] = level);
        picker.setVisible(true);
        if (selectedLevel[0] < 0) return;
        game.start(selectedLevel[0], challenge, true, world);
        rewardProcessed = false;
        coinsEarnedThisRun = 0;
        showAttempt();
    }

    private void showAttempt() {
        rewardProcessed = false;
        coinsEarnedThisRun = 0;
        board.setWorld(users.setting(activeEmail, "world", "Classic"));
        board.setLevel(game.level);
        board.setGame(game);
        profileLabel.setText(activeName + "  /  " + users.coins(activeEmail) + " coins");
        playing = true;
        paused = false;
        elapsedMillis = 0;
        runStartedAt = System.currentTimeMillis();
        clock.start();

        notice.setText(game.challenge
            ? "Perfect path challenge. Every move matters."
            : "Find the cheese. Three hints are available.");

        screens.show(root, "game");
        refresh();
        board.requestFocusInWindow();
    }

    private void refresh() {
        if (game.maze == null || game.player == null) return;
        heading.setText("Maze Quest / Level " + (game.level + 1) + " · " + LevelSelectDialog.levelName(game.world, game.level));

        subtitle.setText(
            (game.challenge ? "CHALLENGE" : "NORMAL")
            + "   /   " + game.maze.n + " x " + game.maze.n
        );

        moves.setText(String.valueOf(game.movesLeft()));

        Color colour = game.movesLeft() <= Math.max(3, game.limit / 5)
            ? Theme.RED : Theme.GOLD;

        moves.setForeground(colour);
        progress.setForeground(colour);
        progress.setMaximum(game.limit);
        progress.setValue(game.movesLeft());

        used.setText(
            game.player.moves + " used / " + game.limit + " allowed"
        );

        hints.setText(game.challenge
            ? "Hints disabled  |  Purchased move and undo controls appear when available"
            : "Hints: " + game.hints + "  |  Hint tokens: " + users.hintTokens(activeEmail)
                + "  |  Undo: " + users.undoTokens(activeEmail) + "  |  Move tokens: " + users.moveTokens(activeEmail));

        treasureStatus.setText("Treasures: " + game.maze.collectedTreasures.size()
            + " / " + game.maze.treasureCells.size() + "  ·  +5 each on win");

        best.setText(
            "Best rating: " + game.bestRating() + " / 3 stars"
        );

        hintButton.setEnabled(!game.challenge && !game.finished());

        solutionButton.setEnabled(!game.challenge && !game.finished());
        int undoAvailable = users.undoTokens(activeEmail);
        int moveAvailable = users.moveTokens(activeEmail);
        challengeUndoButton.setText("Undo Last Move (" + undoAvailable + " available)");
        challengeMovesButton.setText("Add 1 Move (" + moveAvailable + " available)");
        challengeUndoButton.setVisible(undoAvailable > 0);
        challengeMovesButton.setVisible(moveAvailable > 0);
        challengeUndoButton.setEnabled(undoAvailable > 0 && game.canUndo() && !game.won() && !paused);
        challengeMovesButton.setEnabled(moveAvailable > 0 && !game.won() && !paused);

        board.repaint();
        updateClock();
    }

    private void move(char command) {
        if (!playing || paused) return;

        int row = game.player.row;
        int col = game.player.col;

        if (!game.move(command)) {
            notice.setText("A wall ahead. Try another direction.");
            return;
        }

        board.mark(row, col);

        if (game.maze.collectTreasure(game.player.row, game.player.col)) {
            notice.setText("Treasure collected! It adds a +5 coin bonus when you complete a rated run.");
        } else {
            notice.setText(game.solutions > 0
                ? "Practice attempt. No star rating."
                : "Keep going. Find the treasures and reach the exit!");
        }

        refresh();

        if (game.finished()) {
            elapsedMillis += System.currentTimeMillis() - runStartedAt;
            playing = false;
            if (game.won() && game.solutions == 0 && !rewardProcessed) {
                int completionReward = game.challenge ? 20 : 10;
                int treasureReward = game.maze.collectedTreasures.size() * 5;
                coinsEarnedThisRun = completionReward + treasureReward;
                users.awardWin(activeEmail, coinsEarnedThisRun);
                rewardProcessed = true;
                profileLabel.setText(activeName + "  /  " + users.coins(activeEmail) + " coins");
                    }
            clock.stop();
            updateClock();
            SwingUtilities.invokeLater(this::result);
        }
    }

    private void hint() {
        if (!playing || game.challenge || game.finished()) return;
        if (game.hints >= 3 && !users.useHintToken(activeEmail)) {
            notice.setText("No hint tokens left. Visit the Coin Shop to buy one for 15 coins.");
            openShop();
            return;
        }
        notice.setText(game.showHint()
            ? (game.hints <= 3 ? "Free hint used! The gold cell shows your next move." : "Purchased hint used! Follow the gold cell." )
            : "Hint unavailable.");
        refresh();
        restoreGameKeyboardFocus();
    }

    private void openShop() {
        if (activeEmail.isEmpty()) return;
        JDialog box = dialog("Item Shop", "One place for all gameplay upgrades. Buy hints, extra moves and undo tokens here. Purchased items appear as game controls only while you have a balance, and are consumed when used.");
        JLabel balance = Theme.text("BALANCE: " + users.coins(activeEmail) + " coins", 17, Theme.GOLD);
        Theme.add(dialogPanels.get(box), balance);
        Theme.gap(dialogPanels.get(box), 8);
        Theme.add(dialogPanels.get(box), Theme.text("HINTS", 12, Theme.TEAL));
        actionStay(box, "Buy 1 Hint Token · 15 coins", false, () -> {
            if (!users.buyHint(activeEmail)) insufficient();
            else notice.setText("Hint token purchased.");
            balance.setText("BALANCE: " + users.coins(activeEmail) + " coins");
            refreshHomeShopBalance(); refresh();
        });
        Theme.gap(dialogPanels.get(box), 6);
        Theme.add(dialogPanels.get(box), Theme.text("EXTRA MOVES", 12, Theme.TEAL));
        actionStay(box, "Buy +5 Moves · 15 coins", false, () -> {
            buyMoves(5); balance.setText("BALANCE: " + users.coins(activeEmail) + " coins");
        });
        actionStay(box, "Buy +10 Moves · 25 coins", false, () -> {
            buyMoves(10); balance.setText("BALANCE: " + users.coins(activeEmail) + " coins");
        });
        actionStay(box, "Buy +20 Moves · 45 coins", false, () -> {
            buyMoves(20); balance.setText("BALANCE: " + users.coins(activeEmail) + " coins");
        });
        Theme.gap(dialogPanels.get(box), 6);
        Theme.add(dialogPanels.get(box), Theme.text("UNDO TOKENS", 12, Theme.TEAL));
        actionStay(box, "Buy 1 Undo · 10 coins", false, () -> {
            buyUndo(1); balance.setText("BALANCE: " + users.coins(activeEmail) + " coins");
        });
        actionStay(box, "Buy 3 Undo · 25 coins", false, () -> {
            buyUndo(3); balance.setText("BALANCE: " + users.coins(activeEmail) + " coins");
        });
        actionStay(box, "Buy 5 Undo · 40 coins", false, () -> {
            buyUndo(5); balance.setText("BALANCE: " + users.coins(activeEmail) + " coins");
        });
        action(box, "Close Shop", true, () -> {});
        showDialog(box);
    }

    private void buyMoves(int count) {
        if (users.buyMovePack(activeEmail, count)) { notice.setText(count + " move tokens purchased. Use Add 1 Move from the side panel."); } else insufficient();
        refreshHomeShopBalance(); refresh();
    }
    private void buyUndo(int count) {
        if (users.buyUndoPack(activeEmail, count)) { notice.setText(count + " undo tokens purchased. Use Undo Last Move from the side panel."); } else insufficient();
        refreshHomeShopBalance(); refresh();
    }
    private void insufficient() {
        JOptionPane.showMessageDialog(this, "Not enough coins for this purchase.", "Purchase unavailable", JOptionPane.WARNING_MESSAGE);
        restoreGameKeyboardFocus();
    }

    private void resumeAfterMoveLimitIfNeeded() {
        if (!playing && !paused && game.maze != null
                && !game.won() && game.movesLeft() == 0) {
            playing = true;
            runStartedAt = System.currentTimeMillis();
            clock.start();
        }
    }

    /** Each click spends exactly one purchased move token and adds one move. */
    private void activateMovePack() {
        if (paused || game.maze == null || game.won()) {
            notice.setText("Extra moves are available only in an unfinished run.");
            return;
        }
        if (!playing) resumeAfterMoveLimitIfNeeded();
        if (!playing) {
            notice.setText("Resume the maze before adding a move.");
            return;
        }
        if (users.moveTokens(activeEmail) <= 0) {
            notice.setText("No purchased moves left. Buy a pack from the Item Shop.");
            refresh();
            return;
        }
        if (users.useMoveTokens(activeEmail, 1)) {
            game.addExtraMoves(1);
            notice.setText("+1 move added. " + users.moveTokens(activeEmail) + " purchased moves remaining.");
            refresh();
            restoreGameKeyboardFocus();
        }
    }

    /** Each click reverses exactly one previous valid step and consumes one token. */
    private void undoMove() {
        if (paused || game.maze == null || game.won()) {
            notice.setText("Undo is available only in an unfinished run.");
            return;
        }
        if (!playing) resumeAfterMoveLimitIfNeeded();
        if (!playing) {
            notice.setText("Resume the maze before using undo.");
            return;
        }
        if (!game.canUndo()) {
            notice.setText("There is no valid move to undo yet.");
            refresh();
            return;
        }
        if (users.undoTokens(activeEmail) <= 0) {
            notice.setText("No undo tokens left. Buy a pack from the Item Shop.");
            refresh();
            return;
        }
        if (!users.useUndoToken(activeEmail)) return;
        int undoneRow = game.player.row;
        int undoneCol = game.player.col;
        if (game.undoMove()) {
            board.unmark(undoneRow, undoneCol);
            notice.setText("Last move reversed. " + users.undoTokens(activeEmail) + " undo uses remaining.");
            refresh();
            restoreGameKeyboardFocus();
        } else {
            // A token should not be lost if the game state could not be reversed.
            users.addUndoTokens(activeEmail, 1);
        }
    }

    private void addChallengeMoves() {
        // Kept as a compatibility wrapper for any older result-dialog action.
        activateMovePack();
    }

    private void customizeWorld() {
        WorldSelectorDialog selector = new WorldSelectorDialog(
            this,
            users.setting(activeEmail, "world", "Classic"),
            users.unlockedWorlds(activeEmail),
            users.coins(activeEmail),
            this::applyWorld,
            world -> {
                boolean unlocked = users.unlockWorld(activeEmail, world);
                profileLabel.setText(activeName + "  /  " + users.coins(activeEmail) + " coins");
                return unlocked;
            }
        );
        selector.setVisible(true);
    }

    private void applyWorld(String world) {
        if (!users.isWorldUnlocked(activeEmail, world)) return;
        users.setSetting(activeEmail, "world", world);
        Theme.setWorld(world);
        board.setWorld(world);
        refreshInterfaceTheme();
    }

    private void refreshInterfaceTheme() {
        root.setBackground(Theme.BG);
        profileLabel.setForeground(Theme.TEAL);
        heading.setForeground(Theme.TEXT);
        subtitle.setForeground(Theme.MUTED);
        moves.setForeground(Theme.GOLD);
        used.setForeground(Theme.MUTED);
        hints.setForeground(Theme.MUTED);
        treasureStatus.setForeground(Theme.GOLD);
        best.setForeground(Theme.MUTED);
        notice.setForeground(Theme.TEAL);
        timerLabel.setForeground(Theme.GOLD);
        progress.setForeground(Theme.TEAL);
        progress.setBackground(Theme.BG);

        // Rebuild screens so every newly-created card, label and button uses the new palette.
        root.removeAll();
        root.add(home(), "home");
        root.add(gameScreen(), "game");
        screens.show(root, playing ? "game" : "home");
        root.revalidate();
        root.repaint();
        board.repaint();
    }

    private void refreshHomeShopBalance() {
        profileLabel.setText(activeName + "  /  " + users.coins(activeEmail) + " coins");
    }

    private void solution() {
        if (!playing || game.challenge) return;

        JDialog box = dialog(
            "Show the shortest path?",
            "This will make your attempt unrated."
        );

        action(box, "Show solution", true, () -> {
            game.showSolution();
            notice.setText(
                "Follow the green stars. Practice attempt."
            );
            refresh();
        });

        action(box, "Keep playing", false, () -> {});
        showDialog(box);
    }

    private void askNewMaze() {
        if (!playing) return;

        JDialog box = dialog(
            "A fresh start?",
            "Same level and mode. New maze and fresh counters."
        );

        action(box, "Generate new maze", true,
            () -> select(GameSession.Action.NEW_MAZE));

        action(box, "Keep this maze", false, () -> {});
        showDialog(box);
    }

    private void askHome() {
        if (!playing) return;

        JDialog box = dialog(
            "Return to the menu?",
            "This attempt will end. Best ratings will stay."
        );

        action(box, "Main menu", true, this::homeScreen);
        action(box, "Keep playing", false, () -> {});
        showDialog(box);
    }

    private void homeScreen() {
        playing = false;
        paused = false;
        clock.stop();
        screens.show(root, "home");
    }

    private void togglePause() {
        if (!playing && !paused) return;
        if (!paused) {
            elapsedMillis += System.currentTimeMillis() - runStartedAt;
            clock.stop();
            paused = true;
            playing = false;
            notice.setText("Game paused. Resume when you are ready.");
            JDialog box = dialog("Take a breather.", "Your timer is paused. The maze is waiting for you.");
            action(box, "Resume game", true, () -> resumeGame());
            action(box, "Restart maze", false, () -> restartPausedGame());
            action(box, "Main menu", false, this::askHomeFromPause);
            box.addWindowListener(new WindowAdapter() {
                @Override public void windowClosing(WindowEvent e) { resumeGame(); }
            });
            showDialog(box);
        } else {
            resumeGame();
        }
    }

    private void resumeGame() {
        if (!paused) return;
        paused = false;
        playing = true;
        runStartedAt = System.currentTimeMillis();
        clock.start();
        notice.setText("Back in the maze. Find the cheese!");
        board.requestFocusInWindow();
    }

    private void restartPausedGame() {
        game.start(game.level, game.challenge, false, users.setting(activeEmail, "world", "Classic"));
        rewardProcessed = false;
        coinsEarnedThisRun = 0;
        showAttempt();
    }

    private void askHomeFromPause() {
        paused = false;
        homeScreen();
    }

    private void updateClock() {
        long total = elapsedMillis;
        if (playing) total += System.currentTimeMillis() - runStartedAt;
        long seconds = total / 1000;
        timerLabel.setText(String.format(java.util.Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60));
    }

    private void select(GameSession.Action choice) {
        game.choose(choice);
        showAttempt();
    }

    private void result() {
        String title = !game.won() ? "Out of moves."
            : game.solutions > 0 ? "Practice complete!"
            : "Level complete!";

        String message = game.won()
            ? "You found the cheese. Nicely done."
            : "A fresh attempt. A smarter route.";

        JDialog box = dialog(title, message);
        JPanel panel = dialogPanels.get(box);

        if (game.won() && game.solutions == 0) {
            CelebrationPanel celebration = new CelebrationPanel();
            Theme.add(panel, celebration);
            box.addWindowListener(new WindowAdapter() { public void windowClosed(WindowEvent e) { celebration.stop(); } });
            Theme.gap(panel, 10);
            Theme.add(panel, new StarsPanel(game.stars()));
            Theme.gap(panel, 8);
            Theme.add(panel, Theme.text("+" + coinsEarnedThisRun + " coins earned!", 18, Theme.GOLD));
            Theme.add(panel, Theme.text(
                game.stars() + " / 3 stars earned", 16, Theme.GOLD
            ));
        } else if (game.won()) {
            Theme.add(panel, Theme.text(
                "PRACTICE / UNRATED", 16, Theme.TEAL
            ));
        }

        Theme.gap(panel, 18);

        Theme.add(panel, Theme.text(
            "<html>Moves used: " + game.player.moves
            + " / " + game.limit
            + "<br>Moves left: " + game.movesLeft()
            + "<br>Minimum moves: " + game.minimum
            + "<br>Hints used: " + game.hints
            + "<br>Best rating: " + game.bestRating() + " / 3"
            + "</html>",
            14, Theme.MUTED
        ));

        if (!game.recordSaved) {
            Theme.gap(panel, 8);
            Theme.add(panel, Theme.text(
                "Record kept this session; file could not be saved.",
                12, Theme.RED
            ));
        }

        Theme.gap(panel, 20);

        boolean first = true;

        for (GameSession.Action choice : game.actions()) {
            action(box, actionText(choice), first,
                () -> select(choice));
            first = false;
        }

        if (!game.won()) {
            if (users.moveTokens(activeEmail) > 0)
                action(box, "Add 1 Move and continue (" + users.moveTokens(activeEmail) + " available)", true, this::activateMovePack);
            if (users.undoTokens(activeEmail) > 0 && game.canUndo())
                action(box, "Undo Last Move (" + users.undoTokens(activeEmail) + " available)", false, this::undoMove);
            action(box, "Open Item Shop", false, this::openShop);
        }
        action(box, "Main menu", false, this::homeScreen);

        box.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { homeScreen(); }
        });
        refresh();
        showDialog(box);
    }

    private String actionText(GameSession.Action choice) {
        switch (choice) {
            case RETRY: return "Retry this maze";
            case RESTART: return "Restart same maze";
            case SAME_CHALLENGE: return "Same maze / Challenge";
            case NEXT_NORMAL: return "Next level / Normal";
            case NEXT_CHALLENGE: return "Next level / Challenge";
            default: return "New maze / Same level and mode";
        }
    }

    private void instructions() {
        JDialog box = dialog(
            "Small mouse. Big plans.",
            "Reach the cheese using the arrow keys or W/A/S/D."
            + "<br>Walls do not use moves."
            + "<br><br><b>Normal:</b> extra moves and three hints."
            + "<br>Viewing the solution makes the attempt unrated."
            + "<br><br><b>Item Shop:</b> buy +5/+10/+20 move packs and undo packs with coins. Purchased Add 1 Move and Undo Last Move controls appear in the side panel. Each click uses exactly one token; each Add 1 Move click adds only one move."
            + "<br><br><b>World hazards:</b> world-specific blocked tiles (trees, ice crystals, lava rocks or arcade pillars) must be routed around."
            + "<br><b>Treasure:</b> collect each gold chest for a +5 coin bonus when you complete a rated run. Treasures stay collected if you restart the same maze, so they cannot be farmed."
            + "<br><br><b>Challenge:</b> hints remain disabled. Purchased Add 1 Move and Undo Last Move controls work in both modes."
            + "<br>Pause: P. Timer stops while paused."
            + "<br><br><b>Stars:</b>"
            + "<br>3: perfect route, no hints."
            + "<br>2: at most one hint and half the extra allowance."
            + "<br>1: other wins without viewing the solution."
            + "<br>Challenge wins earn 3."
            + "<br><br>R: new maze. Restart button: same maze from the beginning."
            + "<br><br>Coins: +10 for a normal win, +20 for a challenge win, and +5 for each treasure collected."
            + "<br>Worlds: Classic is free; Forest costs 40 coins, Ice 80, and Volcano 120. Unlock a world once and keep it forever."
        );

        action(box, "Got it", true, () -> {});
        showDialog(box);
    }

    private JDialog dialog(String title, String message) {
        JDialog box = new JDialog(this, "Maze Quest", true);
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(true);
        content.setBackground(Theme.BG);
        content.setBorder(new EmptyBorder(22, 26, 20, 26));

        Theme.add(content, Theme.text("MAZE QUEST", 11, Theme.GOLD));
        Theme.gap(content, 12);
        JLabel label = Theme.text(title, 28, Theme.TEXT);
        label.setFont(Theme.font(Font.BOLD, 28));
        Theme.add(content, label);
        Theme.gap(content, 12);
        Theme.add(content, Theme.text(
            "<html><body style='width:330px'>" + message + "</body></html>",
            14, Theme.MUTED
        ));
        Theme.gap(content, 14);

        JScrollPane scroll = new JScrollPane(content,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(22);
        scroll.getVerticalScrollBar().setBlockIncrement(180);
        scroll.setWheelScrollingEnabled(true);
        scroll.setPreferredSize(new Dimension(470, 600));
        scroll.getViewport().setBackground(Theme.BG);
        box.setContentPane(scroll);
        dialogPanels.put(box, content);
        box.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        box.setResizable(true);
        return box;
    }

    private void action(
            JDialog box, String text,
            boolean primary, Runnable task) {

        JPanel panel = dialogPanels.get(box);
        if (panel == null) return;

        Theme.add(panel, Theme.button(text, primary, () -> {
            box.dispose();
            task.run();
            restoreGameKeyboardFocus();
        }));

        Theme.gap(panel, 8);
    }

    private void actionStay(JDialog box, String text, boolean primary, Runnable task) {
        JPanel panel = dialogPanels.get(box);
        if (panel == null) return;
        Theme.add(panel, Theme.button(text, primary, task::run));
        Theme.gap(panel, 8);
    }

    private void showDialog(JDialog box) {
        box.pack();
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int maxH = Math.max(360, screen.height - 70);
        if (box.getHeight() > maxH) box.setSize(box.getWidth(), maxH);
        box.setLocationRelativeTo(this);
        box.setVisible(true);
        dialogPanels.remove(box);
        restoreGameKeyboardFocus();
    }

    private void restoreGameKeyboardFocus() {
        if (!playing || paused || !isDisplayable()) return;
        SwingUtilities.invokeLater(() -> {
            if (playing && !paused && isShowing()) {
                board.requestFocusInWindow();
                getRootPane().requestFocusInWindow();
            }
        });
    }

    private void bindKeys() {
        String[] keys = {
            "UP", "DOWN", "LEFT", "RIGHT",
            "W", "S", "A", "D", "H", "V", "R", "P", "ESCAPE"
        };

        char[] commands = {
            'W', 'S', 'A', 'D',
            'W', 'S', 'A', 'D', 'H', 'V', 'R', 'P', 'Q'
        };

        for (int i = 0; i < keys.length; i++) {
            final char command = commands[i];

            getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(keys[i]), keys[i]);

            getRootPane().getActionMap().put(keys[i], new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    if (!playing) return;

                    switch (command) {
                        case 'H': hint(); break;
                        case 'V': solution(); break;
                        case 'R': askNewMaze(); break;
                        case 'P': togglePause(); break;
                        case 'Q': askHome(); break;
                        default: move(command);
                    }
                }
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
            () -> new GameWindow().setVisible(true)
        );
    }
}
// commit added