import javax.swing.*;
import java.awt.*;
import java.util.Random;

/** Lightweight animated confetti banner used by the victory dialog. */
public class CelebrationPanel extends JPanel {
    private static class Piece {
        float x, y, speed, width, angle;
        Color color;
        Piece(Random r, int w, int h) {
            x = r.nextInt(Math.max(1, w)); y = -r.nextInt(Math.max(1, h));
            speed = 1.5f + r.nextFloat() * 3.5f;
            width = 4 + r.nextFloat() * 6;
            angle = r.nextFloat() * 6.28f;
            Color accent = WorldMark.accent(Theme.activeWorld);
            Color[] colors = { Theme.GOLD, Theme.TEAL, Theme.PINK, accent, Color.WHITE };
            color = colors[r.nextInt(colors.length)];
        }
    }
    private final Piece[] pieces = new Piece[65];
    private final Random random = new Random();
    private final Timer animation;

    public CelebrationPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(390, 128));
        for (int i = 0; i < pieces.length; i++) pieces[i] = new Piece(random, 390, 128);
        animation = new Timer(35, e -> {
            for (Piece p : pieces) {
                p.y += p.speed;
                p.x += Math.sin(p.angle += 0.06) * 1.3;
                if (p.y > getHeight() + 12) { p.y = -8; p.x = random.nextInt(Math.max(1, getWidth())); }
            }
            repaint();
        });
        animation.start();
    }
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color accent = WorldMark.accent(Theme.activeWorld);
        Color deep = Theme.CARD.darker();
        g.setPaint(new GradientPaint(0, 0, deep, getWidth(), getHeight(), Theme.BG));
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 45));
        g.fillOval(getWidth() - 120, -55, 170, 150);
        drawWorldMotif(g, getWidth(), getHeight(), Theme.activeWorld, accent);
        g.setFont(Theme.font(Font.BOLD, 30));
        g.setColor(Theme.GOLD);
        String title = "LEVEL CLEARED!";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(title, (getWidth() - fm.stringWidth(title)) / 2, 56);
        g.setFont(Theme.font(Font.BOLD, 15));
        g.setColor(Color.WHITE);
        String sub;
        switch (Theme.activeWorld) {
            case "Forest": sub = "THE FOREST PATH IS YOURS  •  WELL DONE"; break;
            case "Ice": sub = "FROZEN KINGDOM CONQUERED  •  WELL DONE"; break;
            case "Volcano": sub = "INFERNO CONQUERED  •  LEGENDARY ESCAPE"; break;
            default: sub = "YOU FOUND THE EXIT  •  AMAZING WORK";
        }
        fm = g.getFontMetrics();
        g.drawString(sub, (getWidth() - fm.stringWidth(sub)) / 2, 84);
        for (Piece p : pieces) {
            g.setColor(p.color);
            g.rotate(p.angle, p.x, p.y);
            g.fillRoundRect((int)p.x, (int)p.y, (int)p.width, 5, 3, 3);
            g.rotate(-p.angle, p.x, p.y);
        }
        g.dispose();
    }
    private void drawWorldMotif(Graphics2D g, int w, int h, String world, Color accent) {
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 105));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if ("Forest".equals(world)) {
            for (int i = 0; i < 5; i++) {
                int x = 22 + i * 24;
                g.drawArc(x, 8 + (i % 2) * 7, 18, 26, 35, 250);
                g.drawLine(x + 7, 17, x + 18, 30);
            }
        } else if ("Ice".equals(world)) {
            for (int i = 0; i < 3; i++) {
                int x = w - 35 - i * 24, y = 22 + i * 12;
                g.drawLine(x - 8, y, x + 8, y); g.drawLine(x, y - 8, x, y + 8);
                g.drawLine(x - 6, y - 6, x + 6, y + 6); g.drawLine(x - 6, y + 6, x + 6, y - 6);
            }
        } else if ("Volcano".equals(world)) {
            Polygon flame = new Polygon(new int[]{w-72,w-61,w-55,w-44,w-37}, new int[]{h-8,h-38,h-19,h-48,h-8}, 5);
            g.drawPolygon(flame);
        } else {
            for (int i = 0; i < 4; i++) g.drawOval(w - 90 + i * 13, 15 + i * 8, 16, 16);
        }
    }

    public void stop() { animation.stop(); }
}
