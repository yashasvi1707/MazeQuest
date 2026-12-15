import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class StarsPanel extends JPanel {

    private final int earned;
    private final Timer timer;
    private long started;
    private double elapsed;

    public StarsPanel(int earned) {
        this.earned = earned;

        setOpaque(false);
        setPreferredSize(new Dimension(390, 115));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        timer = new Timer(16, e -> {
            elapsed = (System.nanoTime() - started) / 1_000_000_000.0;
        repaint();

        if (elapsed > 1.3) {
            ((Timer) e.getSource()).stop();
        }
        });
    }

    @Override
    public void addNotify() {
        super.addNotify();
        elapsed = 0;
        started = System.nanoTime();
        timer.start();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        for (int i = 0; i < 3; i++) {
            double x = getWidth() / 2.0 + (i - 1) * 100;
            double y = 58;
            double radius = i == 1 ? 39 : 33;

            Shape empty = star(x, y, radius);

            g.setColor(new Color(58, 73, 85));
            g.fill(empty);

            g.setColor(new Color(86, 103, 113));
            g.setStroke(new BasicStroke(1.5f));
            g.draw(empty);

            if (i >= earned) {
                continue;
            }

            double progress = Math.max(
                0, Math.min(1, (elapsed - i * .25) / .4)
            );

            if (progress == 0) {
                continue;
            }

            double scale = progress < .75
                ? progress / .75 * 1.12
                : 1.12 - (progress - .75) / .25 * .12;

            Shape filled = star(x, y, radius * scale);

            g.setColor(new Color(0, 0, 0, 45));
            g.fill(star(x, y + 5, radius * scale));

            g.setPaint(new GradientPaint(
                (float) x, (float) (y - radius),
                new Color(255, 228, 139),
                (float) x, (float) (y + radius),
                new Color(235, 157, 36)
            ));

            g.fill(filled);
            g.setColor(new Color(255, 223, 132));
            g.draw(filled);
        }

        g.dispose();
    }

    private Shape star(double x, double y, double radius) {
        Path2D shape = new Path2D.Double();

        for (int i = 0; i < 10; i++) {
            double angle = -Math.PI / 2 + i * Math.PI / 5;
            double length = i % 2 == 0 ? radius : radius * .45;

            double px = x + Math.cos(angle) * length;
            double py = y + Math.sin(angle) * length;

            if (i == 0) {
                shape.moveTo(px, py);
            } else {
                shape.lineTo(px, py);
            }
        }

        shape.closePath();
        return shape;
    }
}