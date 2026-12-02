import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;

// 사각형
public class RectFigure extends BoxFigure {

    public RectFigure(Color color, int strokeWidth, Point start, Point end, boolean filled) {
        super(color, strokeWidth, start, end, filled);
    }

    @Override
    protected void fill(Graphics2D g, Rectangle r) {
        g.fillRect(r.x, r.y, r.width, r.height);
    }

    @Override
    protected void outline(Graphics2D g, Rectangle r) {
        g.drawRect(r.x, r.y, r.width, r.height);
    }

    @Override
    public String getType() { return "RECT"; }
}
