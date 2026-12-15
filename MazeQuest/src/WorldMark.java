import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Small vector-drawn emblem used for the Maze Quest brand and world selector. */
public class WorldMark extends JComponent {
    private final String world;
    private final int size;

    public WorldMark(String world, int size) {
        this.world = world == null ? "Classic" : world;
        this.size = size;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
        setOpaque(false);
        setToolTipText(this.world + " world");
    }

    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int s = Math.min(getWidth(), getHeight());
        Color accent = accent(world);
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 38));
        g.fillOval(1, 1, s - 2, s - 2);
        g.setColor(accent);
        g.setStroke(new BasicStroke(Math.max(2f, s / 18f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawOval(4, 4, s - 9, s - 9);
        double c = s / 2.0;
        double u = s / 36.0;
        switch (world) {
            case "Forest":
                g.fill(new Polygon(new int[]{(int)c,(int)(c-10*u),(int)(c+10*u)}, new int[]{(int)(c-12*u),(int)(c+3*u),(int)(c+3*u)}, 3));
                g.fill(new Polygon(new int[]{(int)c,(int)(c-8*u),(int)(c+8*u)}, new int[]{(int)(c-3*u),(int)(c+10*u),(int)(c+10*u)}, 3));
                g.setStroke(new BasicStroke(3f)); g.drawLine((int)c,(int)(c+8*u),(int)c,(int)(c+14*u));
                break;
            case "Ice":
                for (int a = 0; a < 6; a++) {
                    double angle = Math.PI * a / 3.0;
                    double x = Math.cos(angle), y = Math.sin(angle);
                    g.drawLine((int)(c-12*u*x),(int)(c-12*u*y),(int)(c+12*u*x),(int)(c+12*u*y));
                    double ex = c + 8*u*x, ey = c + 8*u*y;
                    double px = -y, py = x;
                    g.drawLine((int)ex,(int)ey,(int)(ex-4*u*x+3*u*px),(int)(ey-4*u*y+3*u*py));
                    g.drawLine((int)ex,(int)ey,(int)(ex-4*u*x-3*u*px),(int)(ey-4*u*y-3*u*py));
                }
                break;
            case "Volcano":
                Path2D mountain = new Path2D.Double();
                mountain.moveTo(c-14*u,c+11*u); mountain.lineTo(c-4*u,c-7*u);
                mountain.lineTo(c+1*u,c+1*u); mountain.lineTo(c+7*u,c-12*u);
                mountain.lineTo(c+15*u,c+11*u); mountain.closePath(); g.fill(mountain);
                g.setColor(new Color(255, 238, 190));
                g.drawLine((int)(c-4*u),(int)(c-7*u),(int)(c+1*u),(int)(c+1*u));
                break;
            default:
                Path2D star = new Path2D.Double();
                for (int i=0;i<10;i++) {
                    double a = -Math.PI/2 + i*Math.PI/5;
                    double r = (i%2==0 ? 13 : 6)*u;
                    double x=c+Math.cos(a)*r, y=c+Math.sin(a)*r;
                    if(i==0) star.moveTo(x,y); else star.lineTo(x,y);
                }
                star.closePath(); g.fill(star);
        }
        g.dispose();
    }

    public static Color accent(String world) {
        switch (world == null ? "Classic" : world) {
            case "Forest": return new Color(112, 220, 145);
            case "Ice": return new Color(105, 218, 245);
            case "Volcano": return new Color(255, 126, 72);
            default: return new Color(184, 139, 255);
        }
    }

    public static String description(String world) {
        switch (world == null ? "Classic" : world) {
            case "Forest": return "Thorn barriers in a magical woodland.";
            case "Ice": return "Crystal barriers in a frozen kingdom.";
            case "Volcano": return "Lava-rock barriers in a fiery realm.";
            default: return "A neon arcade maze with stone barriers.";
        }
    }
}
