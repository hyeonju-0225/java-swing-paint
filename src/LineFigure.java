import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;

// 직선
public class LineFigure extends Figure {

    private final Point start;
    private final Point end;

    public LineFigure(Color color, int strokeWidth, Point start, Point end) {
        super(color, strokeWidth);
        this.start = new Point(start);
        this.end = new Point(end);
    }

    public Point getStart() { return new Point(start); }
    public Point getEnd() { return new Point(end); }

    @Override
    protected void drawShape(Graphics2D g) {
        g.drawLine(start.x, start.y, end.x, end.y);
    }

    @Override
    public String getType() { return "LINE"; }

    @Override
    protected String coordsToText() {
        return start.x + "," + start.y + " " + end.x + "," + end.y;
    }

    @Override
    public Rectangle getBounds() {
        Rectangle r = new Rectangle(start);
        r.add(end);
        return r;
    }
}
