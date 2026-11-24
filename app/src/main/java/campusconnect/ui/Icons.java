package campusconnect.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Simple line icons drawn in code, so no image files are needed and they stay sharp at any size. */
final class Icons {
    private Icons() { }

    enum Kind { MENU, SETTINGS, CAMPUS, REQUESTS, NEW_REQUEST, SUMMARY }

    /** Draws the icon inside a square of the given size whose top-left corner is (x, y). */
    static void paint(Graphics2D target, Kind kind, int x, int y, int size, Color color) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        double scale = size / 24.0;
        g.scale(scale, scale);
        g.setColor(color);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (kind) {
            case SETTINGS -> {
                // a gear: a ring, eight teeth and a centre hole
                g.draw(new Ellipse2D.Double(6.2, 6.2, 11.6, 11.6));
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    g.draw(new Line2D.Double(12 + Math.cos(a) * 5.8, 12 + Math.sin(a) * 5.8,
                            12 + Math.cos(a) * 9.4, 12 + Math.sin(a) * 9.4));
                }
                g.draw(new Ellipse2D.Double(9.4, 9.4, 5.2, 5.2));
            }
            case MENU -> {
                g.draw(new Line2D.Double(4, 6.5, 20, 6.5));
                g.draw(new Line2D.Double(4, 12, 20, 12));
                g.draw(new Line2D.Double(4, 17.5, 20, 17.5));
            }
            case CAMPUS -> {
                // a graduation cap
                Path2D top = new Path2D.Double();
                top.moveTo(12, 4.5);
                top.lineTo(22, 9.5);
                top.lineTo(12, 14.5);
                top.lineTo(2, 9.5);
                top.closePath();
                g.draw(top);
                Path2D base = new Path2D.Double();
                base.moveTo(6, 12);
                base.lineTo(6, 16.2);
                base.curveTo(8.5, 18.6, 15.5, 18.6, 18, 16.2);
                base.lineTo(18, 12);
                g.draw(base);
                g.draw(new Line2D.Double(22, 9.5, 22, 15.5));
            }
            case REQUESTS -> {
                // a clipboard with lines
                g.draw(new RoundRectangle2D.Double(4.5, 4.5, 15, 16.5, 3, 3));
                g.draw(new RoundRectangle2D.Double(8.5, 2.5, 7, 4, 2, 2));
                g.draw(new Line2D.Double(8.5, 11.5, 15.5, 11.5));
                g.draw(new Line2D.Double(8.5, 15.5, 13.5, 15.5));
            }
            case NEW_REQUEST -> {
                // a circle with a plus sign
                g.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                g.draw(new Line2D.Double(12, 8, 12, 16));
                g.draw(new Line2D.Double(8, 12, 16, 12));
            }
            case SUMMARY -> {
                g.fill(new RoundRectangle2D.Double(4, 12, 4.4, 8, 2, 2));
                g.fill(new RoundRectangle2D.Double(9.8, 5, 4.4, 15, 2, 2));
                g.fill(new RoundRectangle2D.Double(15.6, 9, 4.4, 11, 2, 2));
            }
            default -> { }
        }
        g.dispose();
    }
}
