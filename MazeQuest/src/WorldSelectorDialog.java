import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

/** Dedicated world selection and unlock screen. */
public class WorldSelectorDialog extends JDialog {
    private static final String[] WORLDS = {"Classic", "Forest", "Ice", "Volcano"};
    private final Set<String> unlocked;
    private final int balance;
    private final Consumer<String> onSelect;
    private final Function<String, Boolean> onUnlock;

    public WorldSelectorDialog(JFrame owner, String selected, Set<String> unlocked,
            int balance, Consumer<String> onSelect, Function<String, Boolean> onUnlock) {
        super(owner, "Choose Your World | Maze Quest", true);
        this.unlocked = unlocked;
        this.balance = balance;
        this.onSelect = onSelect;
        this.onUnlock = onUnlock;

        JPanel root = new WorldBackdrop(selected, new BorderLayout(18, 18));
        root.setBorder(new EmptyBorder(24, 26, 22, 26));
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setOpaque(false);
        header.add(new WorldMark(selected, 58), BorderLayout.WEST);
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = Theme.text("CHOOSE YOUR WORLD", 23, Theme.TEXT);
        title.setFont(Theme.font(Font.BOLD, 23));
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(Theme.text("Unlock new realms with the coins you collect on your adventures.", 13, Theme.MUTED));
        heading.add(Theme.text("YOUR BALANCE  /  " + balance + " COINS", 12, Theme.GOLD));
        header.add(heading, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 2, 14, 14));
        cards.setOpaque(false);
        for (String world : WORLDS) cards.add(worldCard(world, world.equals(selected)));
        root.add(cards, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        footer.add(Theme.button("Back to Adventure Hub", false, this::dispose));
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 550);
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private JPanel worldCard(String world, boolean selected) {
        boolean owned = unlocked.contains(world);
        int price = price(world);
        Color accent = WorldMark.accent(world);
        JPanel card = new JPanel(new BorderLayout(10, 8));
        card.setBackground(Theme.CARD);
        card.setBorder(new CompoundBorder(
            new LineBorder(selected ? accent : new Color(255,255,255,35), selected ? 2 : 1, true),
            new EmptyBorder(14, 14, 12, 14)));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        top.add(new WorldMark(world, 58), BorderLayout.WEST);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = Theme.text(world.toUpperCase() + " WORLD", 16, accent);
        name.setFont(Theme.font(Font.BOLD, 16));
        text.add(name);
        text.add(Box.createVerticalStrut(5));
        text.add(Theme.text(WorldMark.description(world), 12, Theme.MUTED));
        text.add(Box.createVerticalStrut(7));
        text.add(Theme.text(owned ? "UNLOCKED  ·  READY TO EXPLORE" : "LOCKED  ·  " + price + " COINS", 10, owned ? Theme.TEAL : Theme.GOLD));
        top.add(text, BorderLayout.CENTER);
        card.add(top, BorderLayout.CENTER);

        String label = selected ? "CURRENT WORLD ✓" : owned ? "EXPLORE THIS WORLD" : "🔒 UNLOCK · " + price + " COINS";
        JButton choose = Theme.button(label, !selected, () -> {
            if (selected) return;
            if (owned) {
                onSelect.accept(world);
                dispose();
                return;
            }
            int answer = JOptionPane.showConfirmDialog(this,
                "Unlock " + world + " World for " + price + " coins?",
                "Unlock new world", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) return;
            if (Boolean.TRUE.equals(onUnlock.apply(world))) {
                onSelect.accept(world);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "You need " + price + " coins. Keep exploring and collecting treasures!",
                    "Not enough coins", JOptionPane.WARNING_MESSAGE);
            }
        });
        card.add(choose, BorderLayout.SOUTH);
        return card;
    }

    private int price(String world) {
        switch (world) {
            case "Forest": return 40;
            case "Ice": return 80;
            case "Volcano": return 120;
            default: return 0;
        }
    }
}
