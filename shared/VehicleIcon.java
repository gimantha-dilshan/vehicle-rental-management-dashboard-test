import java.awt.*;
import java.awt.geom.*;
import javax.swing.Icon;

// Interface: implements Swing's Icon to draw a side view of each vehicle type
public class VehicleIcon implements Icon {
    private final String type;
    private final int width;

    public VehicleIcon(String type, int width) {
        this.type = type;
        this.width = width;
    }

    @Override
    public int getIconWidth() {
        return width;
    }

    @Override
    public int getIconHeight() {
        return width / 2;
    }

    // Drawn on a 200 x 100 grid, then scaled to the requested width
    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        g.scale(width / 200.0, width / 200.0);
        switch (type) {
            case "Car":
                drawCar(g);
                break;
            case "Van":
                drawVan(g);
                break;
            case "Motorbike":
                drawMotorbike(g);
                break;
            default:
                drawLorry(g);
        }
        g.dispose();
    }

    private void drawCar(Graphics2D g) {
        Path2D body = new Path2D.Double();
        body.moveTo(14, 78);
        body.lineTo(14, 60);
        body.quadTo(16, 50, 34, 49);
        body.lineTo(52, 47);
        body.quadTo(70, 24, 92, 24);
        body.lineTo(112, 24);
        body.quadTo(130, 25, 148, 47);
        body.quadTo(182, 49, 186, 62);
        body.lineTo(186, 78);
        body.closePath();
        g.setColor(Theme.BLUE);
        g.fill(body);
        g.setColor(Color.WHITE);
        g.fill(polygon(64, 47, 80, 31, 98, 31, 98, 47));
        g.fill(polygon(104, 47, 104, 31, 114, 31, 134, 47));
        wheel(g, 52, 78, 15);
        wheel(g, 150, 78, 15);
    }

    private void drawVan(Graphics2D g) {
        Path2D body = new Path2D.Double();
        body.moveTo(12, 78);
        body.lineTo(12, 26);
        body.quadTo(12, 16, 22, 16);
        body.lineTo(138, 16);
        body.quadTo(150, 16, 158, 28);
        body.lineTo(174, 50);
        body.quadTo(188, 54, 188, 66);
        body.lineTo(188, 78);
        body.closePath();
        g.setColor(Theme.BLUE);
        g.fill(body);
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Double(24, 26, 30, 22, 4, 4));
        g.fill(new RoundRectangle2D.Double(61, 26, 30, 22, 4, 4));
        g.fill(new RoundRectangle2D.Double(98, 26, 30, 22, 4, 4));
        g.fill(polygon(135, 26, 147, 26, 162, 48, 135, 48));
        wheel(g, 48, 78, 15);
        wheel(g, 152, 78, 15);
    }

    private void drawLorry(Graphics2D g) {
        g.setColor(Theme.BLUE);
        g.fill(new RoundRectangle2D.Double(10, 12, 118, 56, 6, 6));
        Path2D cab = new Path2D.Double();
        cab.moveTo(133, 78);
        cab.lineTo(133, 28);
        cab.lineTo(162, 28);
        cab.quadTo(168, 28, 172, 36);
        cab.lineTo(184, 56);
        cab.quadTo(188, 60, 188, 66);
        cab.lineTo(188, 78);
        cab.closePath();
        g.fill(cab);
        g.setColor(Theme.NAVY);
        g.fill(new Rectangle2D.Double(10, 70, 178, 9));
        g.setColor(Color.WHITE);
        g.fill(polygon(142, 36, 161, 36, 173, 55, 142, 55));
        wheel(g, 40, 80, 14);
        wheel(g, 74, 80, 14);
        wheel(g, 158, 80, 14);
    }

    private void drawMotorbike(Graphics2D g) {
        g.setColor(Theme.NAVY);
        g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(26, 48, 44, 44));
        g.draw(new Ellipse2D.Double(130, 48, 44, 44));
        g.setColor(Theme.MUTED);
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(48, 70, 92, 72)); // swing arm
        g.draw(new Line2D.Double(152, 70, 130, 24)); // front fork
        g.draw(new Line2D.Double(130, 24, 116, 20)); // handlebar
        g.fill(new RoundRectangle2D.Double(82, 54, 34, 24, 8, 8)); // engine
        Path2D body = new Path2D.Double();
        body.moveTo(38, 36);
        body.lineTo(78, 42);
        body.quadTo(92, 26, 112, 27);
        body.lineTo(133, 30);
        body.lineTo(138, 44);
        body.lineTo(112, 56);
        body.lineTo(80, 56);
        body.closePath();
        g.setColor(Theme.BLUE);
        g.fill(body);
        g.setColor(Theme.NAVY);
        g.fill(new RoundRectangle2D.Double(46, 33, 38, 8, 8, 8)); // seat
    }

    private void wheel(Graphics2D g, double x, double y, double radius) {
        g.setColor(Theme.NAVY);
        g.fill(new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2));
        g.setColor(Theme.LINE);
        g.fill(new Ellipse2D.Double(x - radius / 2, y - radius / 2, radius, radius));
    }

    private Shape polygon(double... points) {
        Path2D path = new Path2D.Double();
        path.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) {
            path.lineTo(points[i], points[i + 1]);
        }
        path.closePath();
        return path;
    }
}
