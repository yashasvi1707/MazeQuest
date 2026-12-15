import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Theme {

    static Color BG = new Color(12, 14, 35);
    static Color CARD = new Color(27, 31, 66);
    static Color TEXT = new Color(248, 247, 255);
    static Color MUTED = new Color(174, 178, 211);
    static Color GOLD = new Color(255, 204, 77);
    static Color TEAL = new Color(77, 231, 207);
    static Color RED = new Color(255, 105, 139);
    static Color PAPER = new Color(250, 249, 244);
    static Color PURPLE = new Color(160, 112, 255);
    static Color PINK = new Color(255, 105, 180);
    static String activeWorld = "Classic";

    // Each world changes the complete application palette, not only the maze board.
    static void setWorld(String world) {
        activeWorld = world == null ? "Classic" : world;
        switch (activeWorld) {
            case "Forest":
                BG = new Color(10, 35, 25); // replaced below
                CARD = new Color(25, 58, 43);
                TEXT = new Color(240, 255, 235);
                MUTED = new Color(177, 211, 181);
                GOLD = new Color(255, 211, 105);
                TEAL = new Color(116, 231, 151);
                PURPLE = new Color(154, 205, 135);
                PINK = new Color(255, 151, 112);
                break;
            case "Ice":
                BG = new Color(9, 27, 48);
                CARD = new Color(24, 57, 83);
                TEXT = new Color(239, 250, 255);
                MUTED = new Color(173, 211, 231);
                GOLD = new Color(255, 220, 130);
                TEAL = new Color(104, 225, 239);
                PURPLE = new Color(153, 190, 255);
                PINK = new Color(255, 157, 205);
                break;
            case "Volcano":
                BG = new Color(39, 13, 18);
                CARD = new Color(75, 28, 30);
                TEXT = new Color(255, 242, 231);
                MUTED = new Color(224, 177, 158);
                GOLD = new Color(255, 184, 74);
                TEAL = new Color(255, 119, 78);
                PURPLE = new Color(202, 104, 91);
                PINK = new Color(255, 105, 120);
                break;
            default:
                BG = new Color(12, 14, 35);
                CARD = new Color(27, 31, 66);
                TEXT = new Color(248, 247, 255);
                MUTED = new Color(174, 178, 211);
                GOLD = new Color(255, 204, 77);
                TEAL = new Color(77, 231, 207);
                PURPLE = new Color(160, 112, 255);
                PINK = new Color(255, 105, 180);
        }
        RED = new Color(255, 105, 139);
    }


    static Font font(int style, int size) {
        return new Font("SansSerif", style, size);
    }

    static JLabel text(String text, int size, Color colour) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.PLAIN, size));
        label.setForeground(colour);
        return label;
    }

    static JPanel column() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    static void add(JPanel panel, JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(component);
    }

    static void gap(JPanel panel, int size) {
        panel.add(Box.createVerticalStrut(size));
    }

    static JPanel card() {
        JPanel panel = new JPanel() {

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();

                g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                g.setColor(CARD);
                g.fillRoundRect(
                    0, 0, getWidth(), getHeight(), 24, 24
                );

                g.dispose();
                super.paintComponent(graphics);
            }
        };

        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(22, 22, 22, 22));
        return panel;
    }

    static JButton button(
            String title, boolean primary, Runnable action) {

        JButton button = new JButton(title) {

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();

                g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                Color colour = primary
                    ? GOLD : CARD.brighter();

                if (!isEnabled()) {
                    colour = CARD.darker();
                } else if (getModel().isPressed()) {
                    colour = colour.darker();
                } else if (getModel().isRollover()) {
                    colour = colour.brighter();
                }

                g.setColor(colour);
                g.fillRoundRect(
                    0, 0, getWidth(), getHeight(), 14, 14
                );

                if (isFocusOwner()) {
                    g.setColor(TEAL);
                    g.setStroke(new BasicStroke(2));
                    g.drawRoundRect(
                        2, 2, getWidth() - 5, getHeight() - 5, 12, 12
                    );
                }

                g.dispose();
                super.paintComponent(graphics);
            }
        };

        button.setFont(font(Font.BOLD, 14));
        button.setForeground(primary ? BG : TEXT);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(13, 17, 13, 17));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.addActionListener(e -> action.run());

        return button;
    }
}