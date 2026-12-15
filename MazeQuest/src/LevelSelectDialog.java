import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.function.IntConsumer;

/** Visual 12-stage world map with clear completed, current and locked states. */
public class LevelSelectDialog extends JDialog {
    private static final String[][] WORLD_NAMES = {
        {"Stone Gate", "Old Passage", "Ancient Hall", "Royal Courtyard", "Hidden Library", "Clockwork Wing", "Moonlit Bridge", "Crystal Gallery", "Shadow Corridor", "Golden Vault", "Royal Labyrinth", "Final Chamber"},
        {"Whispering Woods", "Mossy Trail", "Ancient Roots", "Fern Valley", "Jungle Ruins", "Enchanted Grove", "Mushroom Hollow", "Wildflower Path", "Canopy Crossing", "Sacred Tree", "Lost Sanctuary", "Heart of Forest"},
        {"Frozen Crossing", "Snowfall Pass", "Blue Ice Hall", "Crystal Cavern", "Glacier Trail", "Frost Garden", "Frozen River", "Aurora Tunnel", "Icebound Keep", "Snow Queen's Hall", "Crystal Palace", "Winter's Core"},
        {"Ashen Gate", "Ember Tunnels", "Obsidian Path", "Magma Bridge", "Cinder Cavern", "Fire Temple", "Lava Falls", "Smoky Passage", "Molten Keep", "Inferno Hall", "Dragon's Lair", "Volcano Heart"}
    };
    private static final String[][] WORLD_TAGS = {
        {"STONE", "PASSAGE", "ANCIENT HALL", "COURTYARD", "LIBRARY", "CLOCKWORK", "MOONLIT", "CRYSTAL", "SHADOW", "GOLDEN", "ROYAL", "FINAL TRIAL"},
        {"WOODLAND", "MOSS", "ANCIENT ROOTS", "FERN", "JUNGLE", "ENCHANTED", "MUSHROOM", "FLOWERS", "CANOPY", "SACRED", "SANCTUARY", "FOREST HEART"},
        {"FROST", "SNOW", "BLUE ICE", "CRYSTALS", "GLACIER", "FROZEN GARDEN", "ICE RIVER", "AURORA", "ICE KEEP", "SNOW QUEEN", "PALACE", "WINTER CORE"},
        {"ASH", "EMBER", "OBSIDIAN", "MAGMA", "CINDER", "FIRE TEMPLE", "LAVA FALLS", "SMOKE", "MOLTEN", "INFERNO", "DRAGON", "VOLCANO CORE"}
    };
    private final ScoreStore scores = new ScoreStore();
    private final IntConsumer onChoose;
    private int result = -1;

    public LevelSelectDialog(JFrame owner, String world, boolean challenge, IntConsumer onChoose) {
        super(owner, "Choose a Level | Maze Quest", true);
        this.onChoose = onChoose;
        Color accent = WorldMark.accent(world);
        JPanel root = new WorldBackdrop(world, new BorderLayout(14, 14));
        root.setBorder(new EmptyBorder(20, 22, 18, 22));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.add(new WorldMark(world, 58), BorderLayout.WEST);
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = Theme.text("WORLD MAP  /  12 LEVEL JOURNEY", 21, Theme.TEXT);
        title.setFont(Theme.font(Font.BOLD, 21));
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(Theme.text(world.toUpperCase() + " WORLD   ·   " + (challenge ? "CHALLENGE MODE" : "NORMAL MODE"), 12, accent));
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(Theme.text("Complete a level to reveal the next stage. Your progress is saved locally.", 12, Theme.MUTED));
        header.add(titleBox, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(0, 4, 12, 12));
        cards.setOpaque(false);
        for (int i = 0; i < 12; i++) cards.add(levelCard(i, world, challenge));
        JScrollPane scroll = new JScrollPane(cards,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(new EmptyBorder(2, 2, 2, 2));
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        root.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(Theme.text("✓ COMPLETED     ◆ AVAILABLE     🔒 LOCKED", 11, Theme.MUTED), BorderLayout.WEST);
        footer.add(Theme.button("Back", false, this::dispose), BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(980, 720);
        setMinimumSize(new Dimension(820, 620));
        setLocationRelativeTo(owner);
    }

    private JPanel levelCard(int level, String world, boolean challenge) {
        boolean completed = scores.completed(level);
        boolean unlocked = level == 0 || scores.completed(level - 1);
        boolean locked = !unlocked;
        Color accent = WorldMark.accent(world);
        JPanel card = new JPanel(new BorderLayout(6, 5));
        card.setBackground(new Color(20, 24, 48, 238));
        card.setBorder(new CompoundBorder(new LineBorder(completed ? new Color(91, 215, 151) : locked ? new Color(95, 101, 130) : accent, completed ? 2 : 1, true), new EmptyBorder(7, 7, 7, 7)));
        LevelThumbnail art = new LevelThumbnail(world, level, locked);
        art.setPreferredSize(new Dimension(190, 102));
        card.add(art, BorderLayout.CENTER);

        JPanel info = new JPanel(new BorderLayout(4, 2));
        info.setOpaque(false);
        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        JLabel name = Theme.text(String.format("LEVEL %02d  ·  %s", level + 1, levelName(world, level)), 11, locked ? Theme.MUTED : Theme.TEXT);
        name.setFont(Theme.font(Font.BOLD, 11));
        labels.add(name);
        labels.add(Theme.text(WORLD_TAGS[worldIndex(world)][level], 9, accent));
        info.add(labels, BorderLayout.CENTER);
        String status = locked ? "🔒 LOCKED" : completed ? "✓ COMPLETED  ·  " + stars(level) : "◆ PLAY NOW";
        JLabel badge = Theme.text(status, 9, locked ? Theme.MUTED : completed ? new Color(110, 230, 160) : Theme.GOLD);
        info.add(badge, BorderLayout.SOUTH);
        card.add(info, BorderLayout.SOUTH);

        if (!locked) {
            java.awt.event.MouseAdapter click = new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    result = level;
                    onChoose.accept(level);
                    dispose();
                }
            };
            makeClickable(card, click);
        } else {
            card.setToolTipText("Complete Level " + level + " to unlock this stage.");
        }
        return card;
    }

    private int worldIndex(String world) {
        return "Forest".equals(world) ? 1 : "Ice".equals(world) ? 2 : "Volcano".equals(world) ? 3 : 0;
    }

    static String levelName(String world, int level) {
        int worldIndex = "Forest".equals(world) ? 1 : "Ice".equals(world) ? 2 : "Volcano".equals(world) ? 3 : 0;
        return WORLD_NAMES[worldIndex][level];
    }

    private void makeClickable(Component component, java.awt.event.MouseListener click) {
        component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        component.addMouseListener(click);
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) makeClickable(child, click);
        }
    }

    private String stars(int level) {
        int best = Math.max(scores.bestNormal(level), scores.bestChallenge(level));
        return best + "/3 STARS";
    }

    public int selectedLevel() { return result; }
}

/** Small procedural artwork: unique maze card per stage without external image dependencies. */
class LevelThumbnail extends JPanel {
    private final String world;
    private final int level;
    private final boolean locked;
    LevelThumbnail(String world, int level, boolean locked) {
        this.world = world; this.level = level; this.locked = locked;
        setOpaque(false);
    }
    private Color stageAccent(String world, int stage) {
        int chapter = stage / 3;
        Color[][] palettes = {
            {new Color(145,160,178), new Color(190,145,88), new Color(155,128,190), new Color(242,190,77)},
            {new Color(74,155,82), new Color(112,132,62), new Color(54,160,112), new Color(148,205,92)},
            {new Color(93,184,225), new Color(137,207,239), new Color(72,167,207), new Color(171,225,255)},
            {new Color(204,91,54), new Color(157,75,54), new Color(231,92,45), new Color(255,166,67)}
        };
        int worldIndex = "Forest".equals(world) ? 1 : "Ice".equals(world) ? 2 : "Volcano".equals(world) ? 3 : 0;
        return palettes[worldIndex][chapter];
    }
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        Color accent = stageAccent(world, level);
        Color deep = new Color(12, 17, 31);
        g.setPaint(new GradientPaint(0, 0, deep, w, h, new Color(accent.getRed()/3, accent.getGreen()/3, accent.getBlue()/3)));
        g.fillRoundRect(0, 0, w, h, 12, 12);
        // Distinct terrain motifs for each level.
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 45));
        for (int i = 0; i < 8; i++) {
            int x = (i * 37 + level * 19) % Math.max(1, w);
            int y = (i * 23 + level * 11) % Math.max(1, h);
            g.fillOval(x, y, 9 + (i % 3) * 4, 9 + (i % 3) * 4);
        }
        int cell = Math.max(9, Math.min(w / 12, h / 6));
        int ox = (w - cell * 9) / 2, oy = (h - cell * 5) / 2;
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 190));
        g.setStroke(new BasicStroke(Math.max(3f, cell * .32f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // A compact maze-like route, varied by stage number.
        int[][] points = {{0,4},{0,1},{2,1},{2,3},{4,3},{4,0},{6,0},{6,2},{8,2},{8,4}};
        for (int i = 1; i < points.length; i++) {
            int shift = level % 3;
            int x1 = ox + points[i-1][0] * cell;
            int y1 = oy + ((points[i-1][1] + shift) % 5) * cell;
            int x2 = ox + points[i][0] * cell;
            int y2 = oy + ((points[i][1] + shift) % 5) * cell;
            g.drawLine(x1, y1, x2, y2);
        }
        g.setColor(new Color(255, 225, 120));
        g.fillOval(ox - 4, oy + 4 * cell - 4, 9, 9);
        g.setColor(new Color(125, 245, 190));
        g.fillOval(ox + 8 * cell - 4, oy + ((4 + level % 3) % 5) * cell - 4, 9, 9);
        String[][] symbols = {
            {"▦", "♜", "⌂", "▧", "♟", "⚙", "☾", "◇", "▥", "♛", "✦", "★"},
            {"♣", "❧", "♧", "❀", "♜", "✿", "🍄", "❋", "♢", "🌳", "✧", "★"},
            {"❄", "✧", "◇", "❅", "◆", "❆", "♢", "✦", "♜", "❄", "💎", "★"},
            {"♨", "🔥", "◆", "♨", "⚒", "♜", "♨", "✦", "⚑", "🔥", "♛", "★"}
        };
        int worldIndex = "Forest".equals(world) ? 1 : "Ice".equals(world) ? 2 : "Volcano".equals(world) ? 3 : 0;
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.setColor(new Color(255, 255, 255, 190));
        g.drawString(symbols[worldIndex][level], w - 23, 21);
        if (locked) {
            g.setColor(new Color(4, 7, 16, 165));
            g.fillRoundRect(0, 0, w, h, 12, 12);
            g.setColor(new Color(220, 225, 240));
            g.setFont(new Font("SansSerif", Font.BOLD, 24));
            g.drawString("🔒", w/2 - 13, h/2 + 8);
        }
        g.dispose();
    }
}
