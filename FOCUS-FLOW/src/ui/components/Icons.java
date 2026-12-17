package ui.components;

import java.awt.*;
import java.awt.geom.*;

/** Vector icons drawn with Graphics2D (no image assets needed). */
public final class Icons {
    public enum Type { DASHBOARD, GARDEN, PLANNER, CALENDAR, SETTINGS, CLOCK, CHECK, FLAG, PLUS, EDIT, TRASH, LEAF }

    private Icons() { }

    public static void draw(Graphics2D g0, Type type, double x, double y, double s, Color c) {
        Graphics2D g = (Graphics2D) g0.create();
        Fx.aa(g);
        g.translate(x, y);
        g.setColor(c);
        g.setStroke(new BasicStroke((float) Math.max(1.6, s / 11), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (type) {
            case DASHBOARD:
                double q = s * .38;
                for (int i = 0; i < 4; i++)
                    g.draw(new RoundRectangle2D.Double(s * .08 + (i % 2) * s * .46, s * .08 + (i / 2) * s * .46, q, q, s * .12, s * .12));
                break;
            case GARDEN:
            case LEAF: {
                Path2D p = new Path2D.Double();
                p.moveTo(s * .15, s * .85);
                p.curveTo(s * .08, s * .30, s * .50, s * .08, s * .90, s * .12);
                p.curveTo(s * .94, s * .60, s * .60, s * .92, s * .15, s * .85);
                p.closePath();
                g.draw(p);
                g.draw(new Line2D.Double(s * .15, s * .85, s * .62, s * .40));
                break;
            }
            case PLANNER:
                g.draw(new RoundRectangle2D.Double(s * .18, s * .08, s * .64, s * .84, s * .14, s * .14));
                for (int i = 0; i < 3; i++) g.draw(new Line2D.Double(s * .33, s * (.32 + i * .17), s * .67, s * (.32 + i * .17)));
                break;
            case CALENDAR:
                g.draw(new RoundRectangle2D.Double(s * .1, s * .18, s * .8, s * .72, s * .14, s * .14));
                g.draw(new Line2D.Double(s * .1, s * .40, s * .9, s * .40));
                g.draw(new Line2D.Double(s * .32, s * .08, s * .32, s * .26));
                g.draw(new Line2D.Double(s * .68, s * .08, s * .68, s * .26));
                for (int i = 0; i < 3; i++) g.fill(new Ellipse2D.Double(s * (.26 + i * .2), s * .56, s * .09, s * .09));
                break;
            case SETTINGS: {
                double[] ys = {.25, .5, .75}, xs = {.35, .65, .45};
                for (int i = 0; i < 3; i++) {
                    g.draw(new Line2D.Double(s * .1, s * ys[i], s * .9, s * ys[i]));
                    g.fill(new Ellipse2D.Double(s * xs[i] - s * .09, s * ys[i] - s * .09, s * .18, s * .18));
                }
                break;
            }
            case CLOCK:
                g.draw(new Ellipse2D.Double(s * .1, s * .1, s * .8, s * .8));
                g.draw(new Line2D.Double(s * .5, s * .5, s * .5, s * .28));
                g.draw(new Line2D.Double(s * .5, s * .5, s * .68, s * .6));
                break;
            case CHECK: {
                Path2D p = new Path2D.Double();
                p.moveTo(s * .2, s * .55); p.lineTo(s * .42, s * .75); p.lineTo(s * .8, s * .28);
                g.draw(p);
                break;
            }
            case FLAG: {
                g.draw(new Line2D.Double(s * .25, s * .1, s * .25, s * .92));
                Path2D p = new Path2D.Double();
                p.moveTo(s * .25, s * .15); p.lineTo(s * .82, s * .15); p.lineTo(s * .66, s * .38);
                p.lineTo(s * .82, s * .6); p.lineTo(s * .25, s * .6);
                g.draw(p);
                break;
            }
            case PLUS:
                g.draw(new Line2D.Double(s * .5, s * .15, s * .5, s * .85));
                g.draw(new Line2D.Double(s * .15, s * .5, s * .85, s * .5));
                break;
            case EDIT:
                g.draw(new Line2D.Double(s * .22, s * .78, s * .74, s * .26));
                g.draw(new Line2D.Double(s * .66, s * .18, s * .82, s * .34));
                g.draw(new Line2D.Double(s * .15, s * .9, s * .45, s * .9));
                break;
            case TRASH: {
                g.draw(new Line2D.Double(s * .18, s * .27, s * .82, s * .27));
                Path2D h = new Path2D.Double();
                h.moveTo(s * .4, s * .27); h.lineTo(s * .4, s * .13); h.lineTo(s * .6, s * .13); h.lineTo(s * .6, s * .27);
                g.draw(h);
                Path2D b = new Path2D.Double();
                b.moveTo(s * .27, s * .34); b.lineTo(s * .32, s * .88); b.lineTo(s * .68, s * .88); b.lineTo(s * .73, s * .34);
                g.draw(b);
                break;
            }
            default:
                break;
        }
        g.dispose();
    }
}
