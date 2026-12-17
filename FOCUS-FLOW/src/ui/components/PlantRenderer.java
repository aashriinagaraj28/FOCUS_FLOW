package ui.components;

import java.awt.*;
import java.awt.geom.*;
import model.PlantType;

/**
 * Original Graphics2D plant illustrations. Every plant is drawn in a 200 x 240 virtual box
 * and scaled to fit. Stage 0 = seed ... 5 = fully grown.
 */
public final class PlantRenderer {
    private static final double VW = 200, VH = 240, BASE = 172;
    private static final double[] S = {0, .25, .45, .65, .85, 1.0};
    private static final Color LEAF = new Color(84, 160, 90), LEAF_D = new Color(52, 118, 68), LEAF_L = new Color(134, 198, 106);
    private static final Color STEM = new Color(70, 140, 80), SOIL = new Color(96, 68, 50), BROWN = new Color(110, 78, 52);

    private PlantRenderer() { }

    public static void paint(Graphics2D g0, PlantType type, int stage, double x, double y, double w, double h, double swayDeg) {
        Graphics2D g = (Graphics2D) g0.create();
        Fx.aa(g);
        double sc = Math.min(w / VW, h / VH);
        g.translate(x + (w - VW * sc) / 2, y + (h - VH * sc) / 2);
        g.scale(sc, sc);
        stage = Math.max(0, Math.min(5, stage));

        Graphics2D p = (Graphics2D) g.create();
        p.rotate(Math.toRadians(swayDeg), 100, BASE);
        if (stage == 1) sprout(p);
        else if (stage >= 2) {
            switch (type) {
                case SUNFLOWER: sunflower(p, stage); break;
                case ROSE: rose(p, stage); break;
                case CACTUS: cactus(p, stage); break;
                case BAMBOO: bamboo(p, stage); break;
                case OAK_TREE: oak(p, stage); break;
                case CHERRY_BLOSSOM: cherry(p, stage); break;
                case TULIP: tulip(p, stage); break;
                default: pine(p, stage); break;
            }
        }
        p.dispose();
        pot(g, type.potColor());
        soil(g, stage);
        g.dispose();
    }

    // ---- pot & soil --------------------------------------------------------------------
    private static void pot(Graphics2D g, Color c) {
        g.setColor(new Color(0, 0, 0, 38));
        g.fill(new Ellipse2D.Double(54, 232, 92, 10));
        Path2D body = new Path2D.Double();
        body.moveTo(56, 184); body.lineTo(144, 184); body.lineTo(134, 232);
        body.quadTo(133, 238, 127, 238); body.lineTo(73, 238); body.quadTo(67, 238, 66, 232); body.closePath();
        g.setPaint(new GradientPaint(56, 0, Fx.shade(c, .10f), 144, 0, Fx.shade(c, -.14f)));
        g.fill(body);
        g.setColor(Fx.shade(c, .14f));
        g.fill(new RoundRectangle2D.Double(48, 170, 104, 18, 12, 12));
        g.setColor(new Color(255, 255, 255, 70));
        g.fill(new RoundRectangle2D.Double(55, 174, 90, 4, 4, 4));
        g.setColor(new Color(0, 0, 0, 30));
        g.fill(new RoundRectangle2D.Double(48, 183, 104, 4, 3, 3));
    }

    private static void soil(Graphics2D g, int stage) {
        g.setColor(SOIL);
        g.fill(new Ellipse2D.Double(54, 163, 92, 16));
        g.setColor(new Color(130, 96, 70));
        g.fill(new Ellipse2D.Double(64, 166, 18, 5));
        g.fill(new Ellipse2D.Double(112, 169, 20, 5));
        if (stage == 0) {
            Graphics2D s = (Graphics2D) g.create();
            s.translate(100, 164);
            s.rotate(Math.toRadians(-18));
            s.setColor(new Color(176, 130, 72));
            s.fill(new Ellipse2D.Double(-9, -6, 18, 12));
            s.setColor(new Color(120, 84, 44));
            s.setStroke(new BasicStroke(1.6f));
            s.draw(new Ellipse2D.Double(-9, -6, 18, 12));
            s.setColor(new Color(236, 206, 150));
            s.draw(new Line2D.Double(-5, -2, 3, -3));
            s.dispose();
        }
    }

    // ---- primitives --------------------------------------------------------------------
    private static void stem(Graphics2D g, double x1, double y1, double cx, double cy, double x2, double y2, float w, Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new QuadCurve2D.Double(x1, y1, cx, cy, x2, y2));
    }

    private static void leaf(Graphics2D g, double x, double y, double ang, double len, double wid, Color c) {
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        g.rotate(Math.toRadians(ang));
        Path2D p = new Path2D.Double();
        p.moveTo(0, 0);
        p.curveTo(len * .25, -wid, len * .75, -wid * .8, len, 0);
        p.curveTo(len * .75, wid * .8, len * .25, wid, 0, 0);
        g.setColor(c);
        g.fill(p);
        g.setColor(new Color(0, 0, 0, 40));
        g.setStroke(new BasicStroke(1f));
        g.draw(new Line2D.Double(0, 0, len * .85, 0));
        g.setTransform(old);
    }

    private static void radial(Graphics2D g, double cx, double cy, int n, double offDeg, double r0, double len, double wid, Color c) {
        for (int i = 0; i < n; i++) {
            double a = offDeg + i * 360.0 / n;
            leaf(g, cx + Math.cos(Math.toRadians(a)) * r0, cy + Math.sin(Math.toRadians(a)) * r0, a, len, wid, c);
        }
    }

    private static void dot(Graphics2D g, double cx, double cy, double r, Color c) {
        g.setColor(c);
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
    }

    private static void star(Graphics2D g, double cx, double cy, double r, Color c) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double rr = i % 2 == 0 ? r : r * .45, a = Math.toRadians(-90 + i * 36);
            double px = cx + Math.cos(a) * rr, py = cy + Math.sin(a) * rr;
            if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
        }
        p.closePath();
        g.setColor(c);
        g.fill(p);
    }

    private static void sprout(Graphics2D g) {
        stem(g, 100, BASE, 99, 160, 100, 146, 4, STEM);
        leaf(g, 100, 148, -28, 24, 9, LEAF_L);
        leaf(g, 100, 150, -152, 24, 9, LEAF);
        dot(g, 100, 146, 2.5, LEAF_L);
    }

    // ---- individual plants -------------------------------------------------------------
    private static void sunflower(Graphics2D g, int st) {
        double s = S[st], top = BASE - 135 * s, hgt = BASE - top;
        stem(g, 100, BASE, 102, BASE - hgt / 2, 100, top, 6 + 2 * s > 7 ? 7 : 6, STEM);
        leaf(g, 100, BASE - hgt * .3, -160, 40 * s + 14, 13 * s + 5, LEAF);
        leaf(g, 100, BASE - hgt * .34, -20, 40 * s + 14, 13 * s + 5, LEAF_D);
        if (st >= 3) {
            leaf(g, 100, BASE - hgt * .62, -145, 32 * s + 8, 10 * s + 4, LEAF_D);
            leaf(g, 100, BASE - hgt * .66, -35, 32 * s + 8, 10 * s + 4, LEAF);
        }
        if (st == 2) {
            dot(g, 100, top, 7, LEAF_D);
        } else if (st == 3) {
            radial(g, 100, top, 10, 0, 6, 11, 4, new Color(250, 205, 50));
            dot(g, 100, top, 10, LEAF);
        } else if (st == 4) {
            radial(g, 100, top, 12, 0, 10, 20, 6, new Color(248, 196, 40));
            dot(g, 100, top, 12, new Color(112, 72, 32));
        } else {
            radial(g, 100, top, 16, 0, 14, 30, 8, new Color(236, 160, 28));
            radial(g, 100, top, 16, 11, 14, 26, 8, new Color(252, 206, 52));
            dot(g, 100, top, 18, new Color(88, 56, 28));
            dot(g, 100, top, 13, new Color(120, 78, 36));
            for (int i = 0; i < 14; i++) {
                double a = i * 2.4, rr = 2 + 9.5 * Math.sqrt(i / 14.0);
                dot(g, 100 + Math.cos(a) * rr, top + Math.sin(a) * rr, 1.6, new Color(70, 44, 22));
            }
        }
    }

    private static void roseBloom(Graphics2D g, double cx, double cy, double r) {
        dot(g, cx, cy, r, new Color(196, 40, 72));
        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(i * 60 + 15);
            dot(g, cx + Math.cos(a) * r * .5, cy + Math.sin(a) * r * .5, r * .55, new Color(226, 66, 98));
        }
        for (int i = 0; i < 4; i++) {
            double a = Math.toRadians(i * 90 + 45);
            dot(g, cx + Math.cos(a) * r * .3, cy + Math.sin(a) * r * .3, r * .42, new Color(206, 48, 82));
        }
        dot(g, cx, cy, r * .26, new Color(240, 100, 130));
        g.setColor(new Color(150, 20, 52));
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(cx - r * .38, cy - r * .38, r * .76, r * .76, 30, 250, Arc2D.OPEN));
        g.draw(new Arc2D.Double(cx - r * .2, cy - r * .2, r * .4, r * .4, 200, 240, Arc2D.OPEN));
        g.draw(new Arc2D.Double(cx - r * .85, cy - r * .85, r * 1.7, r * 1.7, 20, 120, Arc2D.OPEN));
    }

    private static void rose(Graphics2D g, int st) {
        double s = S[st], top = BASE - 118 * s, hgt = BASE - top;
        stem(g, 100, BASE, 90, BASE - hgt / 2, 100, top, 5, new Color(64, 128, 74));
        if (st >= 3) {
            for (int i = 0; i < 4; i++) {
                double y = BASE - hgt * (.2 + i * .18);
                g.setColor(new Color(60, 110, 66));
                Path2D th = new Path2D.Double();
                th.moveTo(95 + i % 2 * 5 - 2, y); th.lineTo(95 + (i % 2 == 0 ? -7 : 11), y - 4); th.lineTo(95 + i % 2 * 5 + 1, y - 5); th.closePath();
                g.fill(th);
            }
        }
        leaf(g, 96, BASE - hgt * .3, -160, 26 * s + 10, 9 * s + 4, LEAF_D);
        leaf(g, 96, BASE - hgt * .34, -30, 26 * s + 10, 9 * s + 4, LEAF);
        if (st >= 3) {
            leaf(g, 99, BASE - hgt * .62, -145, 22 * s + 8, 8 * s + 3, LEAF);
            leaf(g, 99, BASE - hgt * .66, -40, 22 * s + 8, 8 * s + 3, LEAF_D);
        }
        if (st == 2) {
            dot(g, 100, top, 5, LEAF_D);
        } else if (st == 3) {
            g.setColor(new Color(214, 52, 84));
            g.fill(new Ellipse2D.Double(92, top - 16, 16, 22));
            g.setColor(new Color(255, 255, 255, 70));
            g.fill(new Ellipse2D.Double(95, top - 12, 4, 10));
            leaf(g, 100, top + 4, -125, 15, 4, LEAF_D);
            leaf(g, 100, top + 4, -55, 15, 4, LEAF_D);
        } else if (st == 4) {
            leaf(g, 100, top + 6, -130, 18, 5, LEAF_D);
            leaf(g, 100, top + 6, -50, 18, 5, LEAF_D);
            roseBloom(g, 100, top - 6, 14);
        } else {
            leaf(g, 100, top + 10, -135, 22, 6, LEAF_D);
            leaf(g, 100, top + 10, -45, 22, 6, LEAF_D);
            roseBloom(g, 100, top - 8, 24);
        }
    }

    private static void cactus(Graphics2D g, int st) {
        double s = S[st], h = 36 + 92 * s, topY = BASE - h;
        Color body = new Color(92, 168, 108), arm = new Color(100, 176, 114);
        g.setStroke(new BasicStroke(18, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (st >= 3) {
            double yA = BASE - 52 * s - 8;
            Path2D l = new Path2D.Double();
            l.moveTo(90, yA); l.lineTo(66, yA); l.lineTo(66, yA - 24 * s - 6);
            g.setColor(arm); g.draw(l);
        }
        if (st >= 4) {
            double yB = BASE - 70 * s - 8;
            Path2D r = new Path2D.Double();
            r.moveTo(110, yB); r.lineTo(134, yB); r.lineTo(134, yB - 24 * s - 4);
            g.setColor(arm); g.draw(r);
        }
        g.setStroke(new BasicStroke(44, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(body);
        g.draw(new Line2D.Double(100, BASE, 100, topY + 22));
        g.setColor(new Color(255, 255, 255, 40));
        g.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(89, BASE - 6, 89, topY + 22));
        g.setColor(new Color(40, 110, 70, 120));
        g.setStroke(new BasicStroke(2f));
        for (int x : new int[]{92, 100, 108}) g.draw(new Line2D.Double(x, BASE, x, topY + 14));
        g.setColor(new Color(250, 244, 210));
        for (double y = topY + 22; y < BASE - 6; y += 16)
            for (int x : new int[]{86, 100, 114}) {
                g.draw(new Line2D.Double(x, y, x - 4, y - 4));
                g.draw(new Line2D.Double(x, y, x + 4, y - 4));
            }
        if (st == 4) {
            dot(g, 100, topY + 2, 5, new Color(244, 130, 170));
        } else if (st == 5) {
            radial(g, 100, topY + 2, 8, 0, 3, 12, 5, new Color(246, 120, 168));
            radial(g, 100, topY + 2, 8, 22, 3, 9, 4, new Color(255, 170, 200));
            dot(g, 100, topY + 2, 4, new Color(255, 214, 80));
        }
    }

    private static void bamboo(Graphics2D g, int st) {
        double s = S[st];
        double[] xs = {88, 112, 100}, hs = {96, 112, 142};
        for (int i = 0; i < 3; i++) {
            double top = BASE - hs[i] * s;
            g.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(116, 176, 90));
            g.draw(new Line2D.Double(xs[i], BASE, xs[i], top));
            g.setColor(new Color(255, 255, 255, 55));
            g.setStroke(new BasicStroke(2.5f));
            g.draw(new Line2D.Double(xs[i] - 2.5, BASE, xs[i] - 2.5, top));
            g.setColor(new Color(70, 120, 58));
            g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (double y = BASE - 26; y > top + 6; y -= 28) g.draw(new Line2D.Double(xs[i] - 5, y, xs[i] + 5, y));
            if (st >= 3) {
                double n1 = top + 10, n2 = top + 38;
                leaf(g, xs[i], n1, -35, 30, 5, LEAF);
                leaf(g, xs[i], n1, -145, 30, 5, LEAF_D);
                if (st >= 4) {
                    leaf(g, xs[i], n2, -20, 26, 4.5, LEAF_D);
                    leaf(g, xs[i], n2, -160, 26, 4.5, LEAF);
                }
                if (st == 5) leaf(g, xs[i], n1 - 4, -90, 26, 4.5, LEAF_L);
            } else {
                leaf(g, xs[i], top + 4, -40, 16, 4, LEAF);
                leaf(g, xs[i], top + 4, -140, 16, 4, LEAF_D);
            }
        }
    }

    private static void canopy(Graphics2D g, double cx, double cy, double sc, double[][] blobs, Color dark, Color mid, Color light) {
        for (double[] b : blobs) dot(g, cx + b[0] * sc, cy + b[1] * sc, b[2] * sc, dark);
        for (double[] b : blobs) dot(g, cx + b[0] * sc - 3 * sc, cy + b[1] * sc - 3 * sc, b[2] * sc * .78, mid);
        for (int i = 0; i < blobs.length; i += 2) dot(g, cx + blobs[i][0] * sc - 7 * sc, cy + blobs[i][1] * sc - 8 * sc, blobs[i][2] * sc * .32, light);
    }

    private static void oak(Graphics2D g, int st) {
        double s = S[st], trunkTop = BASE - 70 * s, tw = 7 + 3 * s;
        Path2D tr = new Path2D.Double();
        tr.moveTo(100 - tw - 3, BASE); tr.lineTo(100 + tw + 3, BASE); tr.lineTo(100 + tw * .6, trunkTop); tr.lineTo(100 - tw * .6, trunkTop); tr.closePath();
        g.setPaint(new GradientPaint(90, 0, new Color(132, 94, 62), 110, 0, new Color(92, 64, 42)));
        g.fill(tr);
        if (st >= 3) {
            stem(g, 100, trunkTop + 18 * s, 88, trunkTop + 8, 78, trunkTop - 8 * s, 5, BROWN);
            stem(g, 100, trunkTop + 24 * s, 114, trunkTop + 10, 124, trunkTop - 6 * s, 5, BROWN);
        }
        double[][] blobs = {{-26, 12, 24}, {26, 12, 24}, {0, -4, 32}, {-18, -26, 22}, {18, -26, 22}, {0, -42, 19}};
        double sc = 0.32 + 0.68 * s;
        double cy = trunkTop - 8 * sc;
        canopy(g, 100, cy, sc, blobs, new Color(50, 118, 62), new Color(82, 156, 82), new Color(140, 204, 120));
        if (st == 5) {
            double[][] ac = {{-30, 22}, {28, 26}, {2, 4}, {-10, -30}};
            for (double[] a : ac) {
                double ax = 100 + a[0], ay = cy + a[1];
                g.setColor(new Color(176, 124, 60)); g.fill(new Ellipse2D.Double(ax - 5, ay - 3, 10, 13));
                g.setColor(new Color(110, 78, 44)); g.fill(new Arc2D.Double(ax - 6, ay - 6, 12, 10, 0, 180, Arc2D.CHORD));
            }
        }
    }

    private static void cherry(Graphics2D g, int st) {
        double s = S[st], trunkTop = BASE - 76 * s;
        Color bark = new Color(112, 80, 70);
        stem(g, 98, BASE, 88, BASE - 40 * s, 102, trunkTop, 7 + 3 * s > 9 ? 9 : 8, bark);
        if (st >= 3) {
            stem(g, 98, trunkTop + 24, 80, trunkTop + 10, 66, trunkTop - 4, 4, bark);
            stem(g, 102, trunkTop + 30, 120, trunkTop + 14, 136, trunkTop - 2, 4, bark);
        }
        double[][] blobs = {{-36, 8, 22}, {36, 10, 22}, {0, -4, 30}, {-20, -24, 22}, {22, -24, 22}, {0, -40, 18}, {-48, -10, 14}, {48, -8, 14}};
        double sc = 0.32 + 0.68 * s;
        double cy = trunkTop - 8 * sc;
        canopy(g, 100, cy, sc, blobs, new Color(238, 150, 176), new Color(248, 186, 204), new Color(255, 226, 234));
        if (st >= 4) {
            double[][] fl = {{-30, 6}, {32, 8}, {0, -12}, {-14, -30}, {18, -26}, {-46, -12}, {46, -10}, {2, 20}};
            for (double[] f : fl) {
                radial(g, 100 + f[0] * sc, cy + f[1] * sc, 5, st == 5 ? 0 : 20, 1, 6, 3.2, new Color(255, 244, 248));
                dot(g, 100 + f[0] * sc, cy + f[1] * sc, 1.6, new Color(236, 130, 160));
            }
        }
        if (st == 5) {
            double[][] pt = {{58, 132, 30}, {146, 150, -20}, {76, 108, 60}, {132, 118, -40}, {50, 158, 10}};
            for (double[] p : pt) {
                Graphics2D q = (Graphics2D) g.create();
                q.translate(p[0], p[1]); q.rotate(Math.toRadians(p[2]));
                q.setColor(new Color(250, 176, 198, 220)); q.fill(new Ellipse2D.Double(-4, -2.5, 8, 5));
                q.dispose();
            }
        }
    }

    private static void tulipPetal(Graphics2D g, double cx, double cy, double w, double h, double rot, Color c) {
        Graphics2D q = (Graphics2D) g.create();
        q.translate(cx, cy);
        q.rotate(Math.toRadians(rot));
        Path2D p = new Path2D.Double();
        p.moveTo(-w / 2, 0);
        p.curveTo(-w * .7, -h * .5, -w * .3, -h * .95, 0, -h);
        p.curveTo(w * .3, -h * .95, w * .7, -h * .5, w / 2, 0);
        p.closePath();
        q.setPaint(new GradientPaint(0f, (float) -h, Fx.shade(c, .22f), 0f, 0f, c));
        q.fill(p);
        q.dispose();
    }

    private static void tulip(Graphics2D g, int st) {
        double s = S[st], top = BASE - 100 * s, hgt = BASE - top;
        leaf(g, 99, BASE, -118, 84 * s + 10, 15 * s + 4, LEAF);
        leaf(g, 101, BASE, -62, 84 * s + 10, 15 * s + 4, LEAF_D);
        stem(g, 100, BASE, 106, BASE - hgt / 2, 100, top, 5, STEM);
        if (st == 2) {
            dot(g, 100, top, 5, LEAF_D);
        } else if (st == 3) {
            tulipPetal(g, 100, top + 4, 18, 26, 0, new Color(232, 84, 120));
        } else if (st == 4) {
            tulipPetal(g, 100, top + 4, 18, 28, -10, new Color(212, 62, 104));
            tulipPetal(g, 100, top + 4, 18, 28, 10, new Color(212, 62, 104));
            tulipPetal(g, 100, top + 4, 18, 30, 0, new Color(240, 100, 136));
        } else {
            tulipPetal(g, 100, top + 4, 20, 32, -28, new Color(210, 60, 102));
            tulipPetal(g, 100, top + 4, 20, 32, 28, new Color(210, 60, 102));
            tulipPetal(g, 100, top + 4, 22, 34, 0, new Color(242, 104, 140));
        }
    }

    private static void pine(Graphics2D g, int st) {
        double s = S[st];
        int n = st;
        g.setColor(new Color(108, 76, 50));
        g.fill(new RoundRectangle2D.Double(94, BASE - 38 * s - 4, 12, 44 * s + 4, 4, 4));
        double k = .55 + .45 * s;
        double step = 26 * k, hh = 50 * k;
        double lastTop = 0;
        for (int i = 0; i < n; i++) {
            double yb = 164 - i * step, w = (86 - i * (58.0 / n)) * (.5 + .5 * s);
            Path2D tri = new Path2D.Double();
            tri.moveTo(100 - w / 2, yb); tri.quadTo(100, yb + 8, 100 + w / 2, yb); tri.lineTo(100, yb - hh); tri.closePath();
            g.setColor(i % 2 == 0 ? new Color(44, 108, 72) : new Color(58, 130, 86));
            g.fill(tri);
            Path2D sh = new Path2D.Double();
            sh.moveTo(100, yb - hh); sh.lineTo(100 + w / 2, yb); sh.lineTo(100, yb + 4); sh.closePath();
            g.setColor(new Color(0, 0, 0, 36));
            g.fill(sh);
            lastTop = yb - hh;
        }
        if (st == 5) {
            star(g, 100, lastTop - 3, 9, new Color(255, 214, 70));
            for (int i = 0; i < n; i++)
                dot(g, 100 + (i % 2 == 0 ? -9 : 10) * (1 - i / 6.0), 156 - i * step, 3, i % 2 == 0 ? new Color(236, 90, 90) : new Color(250, 214, 90));
        }
    }
}
