import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;

// 원(타원)
public class OvalFigure extends BoxFigure {

    public OvalFigure(Color color, int strokeWidth, Point start, Point end, boolean filled) {
        super(color, strokeWidth, start, end, filled);
    }

    @Override
    protected void fill(Graphics2D g, Rectangle r) {
        g.fillOval(r.x, r.y, r.width, r.height);
    }

    @Override
    protected void outline(Graphics2D g, Rectangle r) {
        g.drawOval(r.x, r.y, r.width, r.height);
    }

    @Override
    public String getType() { return "OVAL"; }
}
