import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

/** Procedural, lightweight environment artwork shared by every major game screen. */
public class WorldBackdrop extends JPanel {
    private final String world;
    private final Random random = new Random(41);

    public WorldBackdrop(String world, LayoutManager layout) {
        super(layout);
        this.world = world == null ? "Classic" : world;
        setOpaque(true);
        setBackground(Theme.BG);
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        Color base = Theme.BG;
        Color glow = WorldMark.accent(world);
        g.setPaint(new GradientPaint(0, 0, base.brighter(), w, h, base));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), 18));
        g.fill(new Ellipse2D.Double(w * .56, -h * .40, w * .72, h * .78));
        g.fill(new Ellipse2D.Double(-w * .28, h * .62, w * .62, h * .58));
        switch (world) {
            case "Forest": drawForest(g, w, h, glow); break;
            case "Ice": drawIce(g, w, h, glow); break;
            case "Volcano": drawVolcano(g, w, h, glow); break;
            default: drawArcade(g, w, h, glow);
        }
        g.dispose();
    }

    private void drawForest(Graphics2D g, int w, int h, Color c) {
        g.setStroke(new BasicStroke(2f));
        for (int i = 0; i < 12; i++) {
            int x = (i * 137 + 31) % Math.max(1, w);
            int y = (i * 89 + 47) % Math.max(1, h);
            g.setColor(new Color(92, 190, 112, 22));
            g.drawLine(x, y, x - 13, y + 26);
            g.drawLine(x, y, x + 15, y + 23);
            g.fill(new Ellipse2D.Double(x - 14, y - 10, 13, 23));
            g.fill(new Ellipse2D.Double(x + 2, y - 8, 13, 22));
        }
        g.setColor(new Color(100, 190, 120, 20));
        for (int x = 0; x < w; x += 95) g.fillOval(x, h - 48, 130, 90);
    }

    private void drawIce(Graphics2D g, int w, int h, Color c) {
        g.setStroke(new BasicStroke(1.5f));
        for (int i = 0; i < 18; i++) {
            int x = (i * 113 + 19) % Math.max(1, w);
            int y = (i * 71 + 23) % Math.max(1, h);
            int r = 5 + (i % 4) * 3;
            g.setColor(new Color(150, 225, 255, 34));
            g.drawLine(x-r, y, x+r, y); g.drawLine(x, y-r, x, y+r);
            g.drawLine(x-r/2, y-r/2, x+r/2, y+r/2);
            g.drawLine(x-r/2, y+r/2, x+r/2, y-r/2);
            g.fillOval(x-2, y-2, 4, 4);
        }
        g.setColor(new Color(125, 210, 245, 18));
        for (int x = -30; x < w; x += 150) {
            Polygon shard = new Polygon(new int[]{x,x+38,x+12}, new int[]{h,h-90,h}, 3);
            g.fillPolygon(shard);
        }
    }

    private void drawVolcano(Graphics2D g, int w, int h, Color c) {
        g.setColor(new Color(255, 105, 48, 24));
        for (int i = 0; i < 24; i++) {
            int x = (i * 97 + 11) % Math.max(1, w);
            int y = (i * 61 + 17) % Math.max(1, h);
            int r = 2 + i % 5;
            g.fill(new Ellipse2D.Double(x, y, r, r));
        }
        g.setColor(new Color(255, 95, 45, 18));
        Path2D ridge = new Path2D.Double();
        ridge.moveTo(0, h); ridge.lineTo(0, h*.82); ridge.lineTo(w*.22, h*.70);
        ridge.lineTo(w*.38, h*.84); ridge.lineTo(w*.57, h*.65); ridge.lineTo(w*.76, h*.82);
        ridge.lineTo(w, h*.68); ridge.lineTo(w, h); ridge.closePath(); g.fill(ridge);
    }

    private void drawArcade(Graphics2D g, int w, int h, Color c) {
        g.setColor(new Color(160, 130, 255, 20));
        g.setStroke(new BasicStroke(1f));
        for (int x = 20; x < w; x += 48) g.drawLine(x, 0, x, h);
        for (int y = 20; y < h; y += 48) g.drawLine(0, y, w, y);
        g.setColor(new Color(185, 145, 255, 36));
        for (int i = 0; i < 16; i++) {
            int x = (i * 127 + 23) % Math.max(1, w), y = (i * 83 + 31) % Math.max(1, h);
            g.fillOval(x, y, 3, 3);
        }
    }
}
