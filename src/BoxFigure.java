import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;

// 사각형과 원처럼 두 점(시작점, 끝점)으로 만드는 도형의 공통 부분
public abstract class BoxFigure extends Figure {

    private final Point start;
    private final Point end;
    private final boolean filled;

    protected BoxFigure(Color color, int strokeWidth, Point start, Point end, boolean filled) {
        super(color, strokeWidth);
        this.start = new Point(start);
        this.end = new Point(end);
        this.filled = filled;
    }

    public boolean isFilled() { return filled; }

    // 어느 방향으로 드래그해도 양수 크기의 사각형이 되도록 계산
    @Override
    public Rectangle getBounds() {
        int x = Math.min(start.x, end.x);
        int y = Math.min(start.y, end.y);
        int w = Math.abs(end.x - start.x);
        int h = Math.abs(end.y - start.y);
        return new Rectangle(x, y, w, h);
    }

    @Override
    protected void drawShape(Graphics2D g) {
        Rectangle r = getBounds();
        if (filled) {
            fill(g, r);
        } else {
            outline(g, r);
        }
    }

    protected abstract void fill(Graphics2D g, Rectangle r);

    protected abstract void outline(Graphics2D g, Rectangle r);

    @Override
    protected String extraInfo() {
        return filled ? "FILL" : "LINE";
    }

    @Override
    protected String coordsToText() {
        return start.x + "," + start.y + " " + end.x + "," + end.y;
    }
}
