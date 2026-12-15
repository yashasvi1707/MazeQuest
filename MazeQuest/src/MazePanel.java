import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;

public class MazePanel extends JPanel {

    private GameSession game;
    private boolean trailVisible = true;
    private String worldTheme = "Classic";
    private int levelTheme = 0;
    private final Set<Integer> trail = new HashSet<>();

    void setWorld(String theme) { worldTheme = theme == null ? "Classic" : theme; repaint(); }
    void setLevel(int level) { levelTheme = Math.max(0, Math.min(11, level)); repaint(); }

    private Color terrainColor() {
        Color[][] palettes = {
            {new Color(239,236,255),new Color(232,232,218),new Color(225,222,205),new Color(235,222,194),new Color(224,210,180),new Color(218,203,169),new Color(224,218,238),new Color(213,218,239),new Color(205,204,225),new Color(246,231,185),new Color(241,220,158),new Color(235,207,132)},
            {new Color(222,239,207),new Color(212,232,190),new Color(205,226,177),new Color(202,222,177),new Color(194,215,160),new Color(185,208,150),new Color(190,231,190),new Color(180,225,176),new Color(169,218,165),new Color(205,242,185),new Color(194,234,166),new Color(182,225,150)},
            {new Color(220,241,250),new Color(211,237,250),new Color(202,232,248),new Color(205,235,249),new Color(194,229,247),new Color(183,222,243),new Color(190,229,244),new Color(179,221,240),new Color(167,211,234),new Color(222,246,255),new Color(210,240,255),new Color(198,233,251)},
            {new Color(255,226,211),new Color(250,216,196),new Color(245,207,190),new Color(245,207,190),new Color(239,198,178),new Color(232,188,166),new Color(235,190,170),new Color(228,177,155),new Color(220,165,145),new Color(255,216,175),new Color(250,202,151),new Color(245,188,128)}
        };
        return palettes[worldIndex()][levelTheme];
    }

    private Color wallColor() {
        Color[][] palettes = {
            {new Color(55,62,73),new Color(65,69,75),new Color(73,68,60),new Color(126,91,54),new Color(137,100,58),new Color(119,82,47),new Color(67,54,83),new Color(78,64,96),new Color(57,49,76),new Color(133,91,28),new Color(145,101,34),new Color(118,75,20)},
            {new Color(38,91,55),new Color(45,100,58),new Color(53,105,59),new Color(65,91,48),new Color(73,98,46),new Color(59,83,40),new Color(42,105,67),new Color(38,116,72),new Color(33,94,62),new Color(30,92,49),new Color(40,105,49),new Color(26,82,42)},
            {new Color(43,105,145),new Color(48,117,155),new Color(53,126,164),new Color(60,130,170),new Color(52,122,165),new Color(46,112,155),new Color(40,116,158),new Color(35,106,150),new Color(30,98,142),new Color(28,91,139),new Color(34,103,150),new Color(22,82,130)},
            {new Color(130,55,42),new Color(139,60,43),new Color(119,49,39),new Color(112,48,40),new Color(126,51,40),new Color(101,42,36),new Color(145,45,32),new Color(132,42,30),new Color(116,37,29),new Color(91,35,29),new Color(109,39,27),new Color(78,28,25)}
        };
        return palettes[worldIndex()][levelTheme];
    }

    private int worldIndex() {
        return "Forest".equals(worldTheme) ? 1 : "Ice".equals(worldTheme) ? 2 : "Volcano".equals(worldTheme) ? 3 : 0;
    }

    public MazePanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(660, 660));
    }

    void setGame(GameSession game) {
        this.game = game;
        trail.clear();
        repaint();
    }

    void mark(int row, int col) {
        trail.add(row * game.maze.n + col);
    }

    void unmark(int row, int col) {
        if (game != null) trail.remove(row * game.maze.n + col);
        repaint();
    }

    void showTrail(boolean visible) {
        trailVisible = visible;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        if (game == null) {
            return;
        }

        Graphics2D g = (Graphics2D) graphics.create();

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        int side = Math.min(getWidth(), getHeight()) - 36;

        if (side < 30) {
            g.dispose();
            return;
        }

        double cell = (side - 36.0) / game.maze.n;
        double left = (getWidth() - side) / 2.0;
        double top = (getHeight() - side) / 2.0;

        // Board shadow.
        g.setColor(new Color(0, 0, 0, 50));
        g.fill(new RoundRectangle2D.Double(
            left, top + 8, side, side, 22, 22
        ));

        // Maze board.
        Color terrain = terrainColor();
        g.setColor(terrain);
        g.fill(new RoundRectangle2D.Double(left, top, side, side, 22, 22));
        Shape boardClip = new RoundRectangle2D.Double(left, top, side, side, 22, 22);
        Graphics2D terrainG = (Graphics2D) g.create();
        terrainG.clip(boardClip);
        drawTerrain(terrainG, left, top, side, worldTheme);
        terrainG.dispose();

        g.translate(left + 18, top + 18);

        drawCellTerrain(g, cell);
        drawTrail(g, cell);
        drawSolution(g, cell);
        drawHint(g, cell);
        drawWalls(g, cell);
        drawWorldObjects(g, cell);

        // Starting marker after the mouse leaves.
        if (game.player.row != 0 || game.player.col != 0) {
            g.setColor(new Color(86, 151, 131));
            g.setFont(Theme.font(
                Font.BOLD, Math.max(8, (int) (cell * .28))
            ));

            g.drawString(
                "S", (float) (cell * .38), (float) (cell * .62)
            );
        }

        drawCheese(
            g,
            (game.maze.n - .5) * cell,
            (game.maze.n - .5) * cell,
            cell * .74
        );

        drawMouse(g, (game.player.col + .5) * cell, (game.player.row + .5) * cell, cell * .78);

        g.dispose();
    }


    /** Subtle world-specific terrain details, kept low-contrast so paths stay readable. */
    private void drawTerrain(Graphics2D g, double left, double top, double side, String world) {
        if ("Forest".equals(world)) {
            g.setColor(new Color(68, 139, 76, 24));
            for (int i = 0; i < 42; i++) {
                double x = left + ((i * 47) % Math.max(1, (int) side));
                double y = top + ((i * 73) % Math.max(1, (int) side));
                g.fill(new Ellipse2D.Double(x, y, 7 + i % 5, 3 + i % 3));
            }
            g.setColor(new Color(255, 255, 255, 45));
            for (int i = 0; i < 8; i++) g.drawArc((int)left + i * 42, (int)top + 18, 35, 25, 20, 130);
        } else if ("Ice".equals(world)) {
            g.setColor(new Color(55, 145, 190, 30));
            for (int i = 0; i < 28; i++) {
                int x = (int)left + (i * 59) % Math.max(1, (int)side);
                int y = (int)top + (i * 83) % Math.max(1, (int)side);
                g.drawLine(x - 4, y, x + 4, y); g.drawLine(x, y - 4, x, y + 4);
            }
            g.setColor(new Color(255, 255, 255, 65));
            g.drawLine((int)left + 15, (int)top + 24, (int)(left + side - 20), (int)(top + side - 35));
        } else if ("Volcano".equals(world)) {
            g.setColor(new Color(190, 68, 39, 27));
            for (int i = 0; i < 35; i++) {
                int x = (int)left + (i * 43) % Math.max(1, (int)side);
                int y = (int)top + (i * 67) % Math.max(1, (int)side);
                int r = 2 + i % 3; g.fillOval(x, y, r, r);
            }
            g.setColor(new Color(255, 145, 75, 35));
            for (int i = 0; i < 6; i++) g.drawArc((int)left + i * 58, (int)top + 20, 42, 24, 15, 150);
        } else {
            g.setColor(new Color(130, 104, 190, 25));
            int spacing = Math.max(18, 46 - levelTheme * 2);
            for (int x = (int)left + 18; x < left + side; x += spacing) g.drawLine(x, (int)top, x, (int)(top + side));
            for (int y = (int)top + 18; y < top + side; y += spacing) g.drawLine((int)left, y, (int)(left + side), y);
        }
        // Chapter-specific environmental marks make the selected stage visible in play.
        g.setColor(new Color(255, 255, 255, 35));
        int marks = 4 + levelTheme;
        for (int i = 0; i < marks; i++) {
            int x = (int)left + (i * 67 + levelTheme * 13) % Math.max(1, (int)side);
            int y = (int)top + (i * 43 + levelTheme * 19) % Math.max(1, (int)side);
            if (levelTheme % 3 == 0) g.drawOval(x, y, 7, 7);
            else if (levelTheme % 3 == 1) g.drawLine(x, y, x + 8, y + 5);
            else g.drawRect(x, y, 6, 6);
        }
    }


    /** Gives each world a visibly different floor material; stage number increases detail. */
    private void drawCellTerrain(Graphics2D g, double cell) {
        int n = game.maze.n;
        int detail = 1 + levelTheme % 3;
        for (int row = 0; row < n; row++) {
            for (int col = 0; col < n; col++) {
                double x = col * cell, y = row * cell;
                switch (worldTheme) {
                    case "Forest":
                        g.setColor(new Color(42, 105, 55, 18 + detail * 5));
                        if ((row + col) % 2 == 0) g.fill(new Ellipse2D.Double(x + cell*.18, y + cell*.22, cell*.18, cell*.10));
                        g.setColor(new Color(120, 82, 45, 38));
                        if ((row * 3 + col + levelTheme) % 11 == 0) g.drawArc((int)(x+cell*.2), (int)(y+cell*.2), (int)(cell*.55), (int)(cell*.5), 20, 120);
                        break;
                    case "Ice":
                        g.setColor(new Color(255, 255, 255, 55));
                        g.fill(new RoundRectangle2D.Double(x+cell*.08, y+cell*.08, cell*.84, cell*.84, cell*.18, cell*.18));
                        g.setColor(new Color(55, 151, 196, 55 + detail*8));
                        if ((row + col + levelTheme) % 4 == 0) {
                            g.drawLine((int)(x+cell*.18), (int)(y+cell*.72), (int)(x+cell*.72), (int)(y+cell*.24));
                            g.drawLine((int)(x+cell*.48), (int)(y+cell*.53), (int)(x+cell*.66), (int)(y+cell*.66));
                        }
                        break;
                    case "Volcano":
                        g.setColor(new Color(72, 35, 31, 42));
                        g.fill(new RoundRectangle2D.Double(x+cell*.06, y+cell*.06, cell*.88, cell*.88, cell*.12, cell*.12));
                        if ((row*7 + col*3 + levelTheme) % 9 == 0) {
                            g.setColor(new Color(255, 105, 35, 95));
                            g.setStroke(new BasicStroke(Math.max(1f, (float)cell*.035f)));
                            Path2D crack = new Path2D.Double();
                            crack.moveTo(x+cell*.2, y+cell*.25); crack.lineTo(x+cell*.48, y+cell*.48); crack.lineTo(x+cell*.38, y+cell*.72); crack.lineTo(x+cell*.78, y+cell*.82);
                            g.draw(crack);
                        }
                        break;
                    default:
                        g.setColor(new Color(120, 105, 170, 28));
                        g.drawRoundRect((int)(x+cell*.1), (int)(y+cell*.1), (int)(cell*.8), (int)(cell*.8), 5, 5);
                        if (levelTheme >= 3 && (row+col)%5==0) {
                            g.setColor(new Color(130, 100, 175, 45));
                            g.fillOval((int)(x+cell*.42), (int)(y+cell*.42), Math.max(2,(int)(cell*.08)), Math.max(2,(int)(cell*.08)));
                        }
                }
            }
        }
    }

    private void drawTrail(Graphics2D g, double cell) {
        if (!trailVisible) {
            return;
        }

        g.setColor(new Color(202, 224, 213));

        for (int position : trail) {
            double x = (position % game.maze.n + .5) * cell;
            double y = (position / game.maze.n + .5) * cell;

            g.fill(new Ellipse2D.Double(x - 2, y - 2, 4, 4));
        }
    }

    private void drawSolution(Graphics2D g, double cell) {
        g.setColor(new Color(49, 146, 119));

        for (int i = 1; i < game.solution.size(); i++) {
            int a = game.solution.get(i - 1);
            int b = game.solution.get(i);

            double ax = (a % game.maze.n + .5) * cell;
            double ay = (a / game.maze.n + .5) * cell;
            double bx = (b % game.maze.n + .5) * cell;
            double by = (b / game.maze.n + .5) * cell;

            drawStar(
                g, (ax + bx) / 2, (ay + by) / 2,
                Math.max(2, cell * .10)
            );

            if (i < game.solution.size() - 1) {
                drawStar(g, bx, by, Math.max(2, cell * .13));
            }
        }
    }

    private void drawHint(Graphics2D g, double cell) {
        if (game.hintCell < 0) {
            return;
        }

        int position = game.hintCell;

        g.setColor(new Color(244, 194, 98, 170));
        g.fill(new RoundRectangle2D.Double(
            (position % game.maze.n) * cell + 3,
            (position / game.maze.n) * cell + 3,
            cell - 6, cell - 6, 6, 6
        ));
    }

    /** Draws collectible treasure and world-specific blocked hazard markers. */
    private void drawWorldObjects(Graphics2D g, double cell) {
        for (int id : game.maze.obstacleCells) {
            int row = id / game.maze.n;
            int col = id % game.maze.n;
            double cx = (col + .5) * cell;
            double cy = (row + .5) * cell;
            double r = Math.max(3, cell * .23);
            Graphics2D item = (Graphics2D) g.create();
            item.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            switch (worldTheme) {
                case "Forest":
                    item.setColor(new Color(35, 105, 55));
                    item.fill(new Polygon(new int[]{(int)cx, (int)(cx-r), (int)(cx+r)},
                        new int[]{(int)(cy-r), (int)(cy+r*.55), (int)(cy+r*.55)}, 3));
                    item.setColor(new Color(112, 76, 43));
                    item.fillRoundRect((int)(cx-r*.18), (int)(cy+r*.35), (int)(r*.36), (int)(r*.55), 3, 3);
                    break;
                case "Ice":
                    item.setColor(new Color(45, 145, 190));
                    Polygon crystal = new Polygon(new int[]{(int)cx, (int)(cx+r*.72), (int)cx, (int)(cx-r*.72)},
                        new int[]{(int)(cy-r), (int)cy, (int)(cy+r), (int)cy}, 4);
                    item.fillPolygon(crystal);
                    item.setColor(new Color(205, 246, 255));
                    item.drawLine((int)cx, (int)(cy-r*.65), (int)cx, (int)(cy+r*.65));
                    break;
                case "Volcano":
                    item.setColor(new Color(91, 48, 43));
                    item.fill(new Polygon(new int[]{(int)(cx-r), (int)(cx-r*.45), (int)(cx+r*.2), (int)(cx+r)},
                        new int[]{(int)(cy+r*.65), (int)(cy-r*.7), (int)(cy-r*.15), (int)(cy+r*.65)}, 4));
                    item.setColor(new Color(255, 116, 45));
                    item.fillOval((int)(cx-r*.22), (int)(cy-r*.15), (int)(r*.44), (int)(r*.44));
                    break;
                default:
                    item.setColor(new Color(118, 89, 170));
                    item.fillRoundRect((int)(cx-r*.72), (int)(cy-r*.72), (int)(r*1.44), (int)(r*1.44), 5, 5);
                    item.setColor(new Color(218, 195, 255));
                    item.drawRoundRect((int)(cx-r*.72), (int)(cy-r*.72), (int)(r*1.44), (int)(r*1.44), 5, 5);
            }
            item.dispose();
        }

        for (int id : game.maze.treasureCells) {
            if (game.maze.collectedTreasures.contains(id)) continue;
            int row = id / game.maze.n;
            int col = id % game.maze.n;
            double cx = (col + .5) * cell;
            double cy = (row + .5) * cell;
            double r = Math.max(3, cell * .22);
            g.setColor(new Color(255, 198, 55, 75));
            g.fillOval((int)(cx-r*1.35), (int)(cy-r*1.35), (int)(r*2.7), (int)(r*2.7));
            g.setColor(new Color(220, 145, 25));
            g.fillRoundRect((int)(cx-r), (int)(cy-r*.45), (int)(r*2), (int)(r*1.35), 4, 4);
            g.setColor(new Color(255, 226, 125));
            g.fillRoundRect((int)(cx-r), (int)(cy-r*.55), (int)(r*2), (int)(r*.48), 4, 4);
            g.setColor(new Color(130, 78, 20));
            g.drawLine((int)cx, (int)(cy-r*.35), (int)cx, (int)(cy+r*.7));
        }
    }

    /** World-specific wall materials: masonry, roots, ice ridges and volcanic basalt. */
    private void drawWalls(Graphics2D g, double cell) {
        int n = game.maze.n;
        float width = n > 19 ? 2.0f : 3.0f;
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Color main = wallColor();
        for (int row = 0; row <= n; row++) {
            for (int col = 0; col < n; col++) if (game.maze.horizontal[row][col]) {
                double x1=col*cell, x2=(col+1)*cell, y=row*cell;
                drawWorldWall(g, x1,y,x2,y, main, cell, row, col, true);
            }
        }
        for (int row = 0; row < n; row++) {
            for (int col = 0; col <= n; col++) if (game.maze.vertical[row][col]) {
                double x=col*cell, y1=row*cell, y2=(row+1)*cell;
                drawWorldWall(g, x,y1,x,y2, main, cell, row, col, false);
            }
        }
    }

    private void drawWorldWall(Graphics2D g, double x1, double y1, double x2, double y2,
                               Color base, double cell, int row, int col, boolean horizontal) {
        g.setColor(base);
        g.setStroke(new BasicStroke(Math.max(2f, (float)cell*.105f), BasicStroke.CAP_SQUARE, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(x1,y1,x2,y2));
        double mx=(x1+x2)/2, my=(y1+y2)/2;
        switch (worldTheme) {
            case "Forest":
                g.setColor(new Color(24, 67, 37));
                g.setStroke(new BasicStroke(Math.max(1f,(float)cell*.045f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(x1,y1+cell*.10,x2,y2+cell*.10));
                if ((row+col+levelTheme)%3==0) {
                    g.setColor(new Color(89, 151, 67));
                    g.draw(new QuadCurve2D.Double(mx-cell*.16,my-cell*.10,mx,my+cell*.16,mx+cell*.16,my-cell*.08));
                    g.fillOval((int)(mx-cell*.13),(int)(my-cell*.18),Math.max(2,(int)(cell*.16)),Math.max(2,(int)(cell*.13)));
                }
                break;
            case "Ice":
                g.setColor(new Color(225, 250, 255));
                g.setStroke(new BasicStroke(Math.max(1f,(float)cell*.045f)));
                g.draw(new Line2D.Double(x1,y1-cell*.07,x2,y2-cell*.07));
                g.setColor(new Color(65, 161, 207, 190));
                Path2D shard=new Path2D.Double();
                if(horizontal){shard.moveTo(mx-cell*.12,my);shard.lineTo(mx,my+cell*.24);shard.lineTo(mx+cell*.12,my);}
                else {shard.moveTo(mx,my-cell*.12);shard.lineTo(mx+cell*.24,my);shard.lineTo(mx,my+cell*.12);}
                shard.closePath(); g.fill(shard);
                break;
            case "Volcano":
                g.setColor(new Color(48, 24, 25));
                g.setStroke(new BasicStroke(Math.max(1f,(float)cell*.055f)));
                g.draw(new Line2D.Double(x1+cell*.04,y1+cell*.07,x2-cell*.04,y2+cell*.07));
                if ((row*5+col*3+levelTheme)%4==0) {
                    g.setColor(new Color(255, 104, 38, 210));
                    g.setStroke(new BasicStroke(Math.max(1f,(float)cell*.035f)));
                    if(horizontal) g.drawLine((int)(mx-cell*.12),(int)(my+cell*.02),(int)(mx+cell*.12),(int)(my-cell*.02));
                    else g.drawLine((int)(mx+cell*.02),(int)(my-cell*.12),(int)(mx-cell*.02),(int)(my+cell*.12));
                }
                break;
            default:
                g.setColor(new Color(224, 211, 255, 190));
                g.setStroke(new BasicStroke(Math.max(1f,(float)cell*.035f)));
                if(horizontal) {
                    g.drawLine((int)(x1+cell*.12),(int)(y1-cell*.07),(int)(x1+cell*.42),(int)(y1-cell*.07));
                    g.drawLine((int)(x1+cell*.58),(int)(y1-cell*.07),(int)(x2-cell*.12),(int)(y2-cell*.07));
                } else {
                    g.drawLine((int)(x1-cell*.07),(int)(y1+cell*.12),(int)(x1-cell*.07),(int)(y1+cell*.42));
                    g.drawLine((int)(x1-cell*.07),(int)(y1+cell*.58),(int)(x2-cell*.07),(int)(y2-cell*.12));
                }
        }
    }

    private void drawStar(
            Graphics2D g, double x, double y, double radius) {

        Path2D star = new Path2D.Double();

        for (int i = 0; i < 10; i++) {
            double angle = -Math.PI / 2 + i * Math.PI / 5;
            double length = i % 2 == 0 ? radius : radius * .43;

            double px = x + Math.cos(angle) * length;
            double py = y + Math.sin(angle) * length;

            if (i == 0) {
                star.moveTo(px, py);
            } else {
                star.lineTo(px, py);
            }
        }

        star.closePath();
        g.fill(star);
    }

    private void drawCheese(
            Graphics2D g, double x, double y, double size) {

        Graphics2D p = (Graphics2D) g.create();
        p.translate(x, y);
        p.scale(size, size);

        Path2D cheese = new Path2D.Double();
        cheese.moveTo(-.42, .32);
        cheese.lineTo(.40, .32);
        cheese.lineTo(.40, -.34);
        cheese.closePath();

        p.setColor(new Color(243, 184, 66));
        p.fill(cheese);

        p.setColor(new Color(202, 135, 38));
        p.fill(new Ellipse2D.Double(.15, -.09, .13, .13));
        p.fill(new Ellipse2D.Double(-.12, .14, .12, .12));
        p.fill(new Ellipse2D.Double(.25, .17, .08, .08));

        p.dispose();
    }


    private void drawMouse(
            Graphics2D g, double x, double y, double size) {

        Graphics2D p = (Graphics2D) g.create();
        p.translate(x, y);
        p.scale(size, size);

        p.setStroke(new BasicStroke(
            .07f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND
        ));

        // Tail.
        p.setColor(new Color(193, 133, 138));
        p.draw(new CubicCurve2D.Double(
            -.23, .15, -.60, .34, -.47, -.15, -.32, .04
        ));

        // Body and ears.
        p.setColor("Forest".equals(worldTheme) ? new Color(77, 125, 83) : "Ice".equals(worldTheme) ? new Color(85, 145, 175) : "Volcano".equals(worldTheme) ? new Color(166, 83, 63) : new Color(100, 126, 137));
        p.fill(new Ellipse2D.Double(-.27, -.21, .59, .52));
        p.fill(new Ellipse2D.Double(-.12, -.40, .32, .32));
        p.fill(new Ellipse2D.Double(.16, -.25, .28, .29));

        p.setColor(new Color(228, 165, 162));
        p.fill(new Ellipse2D.Double(-.04, -.32, .17, .17));
        p.fill(new Ellipse2D.Double(.24, -.18, .13, .13));

        // Eye and nose.
        p.setColor(new Color(26, 41, 49));
        p.fill(new Ellipse2D.Double(.21, -.01, .07, .07));

        p.setColor(new Color(218, 138, 144));
        p.fill(new Ellipse2D.Double(.31, .12, .09, .09));

        p.dispose();
    }
}