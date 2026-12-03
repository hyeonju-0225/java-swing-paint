import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;

// 도형의 공통부분
public abstract class BoxFigure extends Figure {

    private final Point start; // 마우스를 누른 점
    private final Point end;  // 마우스를 뗸 점
    private final boolean filled; // 채우기 여부

    protected BoxFigure(Color color, int strokeWidth, Point start, Point end, boolean filled) {
        super(color, strokeWidth);
        this.start = new Point(start);
        this.end = new Point(end);
        this.filled = filled;
    }

    public boolean isFilled() { return filled; }

    // 위치와 크기 계산 절댓값을 써야 음수로 해도 그려짐
    @Override
    public Rectangle getBounds() {
        int x = Math.min(start.x, end.x);
        int y = Math.min(start.y, end.y);
        int w = Math.abs(end.x - start.x);
        int h = Math.abs(end.y - start.y);
        return new Rectangle(x, y, w, h);
    }

    @Override // 그리기
    protected void drawShape(Graphics2D g) {
        Rectangle r = getBounds(); // 채우기면 fill 아니면 outline을 부른다.
        if (filled) {
            fill(g, r);
        } else {
            outline(g, r);
        }
    }

    protected abstract void fill(Graphics2D g, Rectangle r);

    protected abstract void outline(Graphics2D g, Rectangle r);

    @Override // 채우기면 FILL을 적고 아니면 LINE을 적는다.
    protected String extraInfo() {
        return filled ? "FILL" : "LINE";
    }

    @Override // 두 점을 ex) 10,10 형태로 적는다
    protected String coordsToText() {
        return start.x + "," + start.y + " " + end.x + "," + end.y;
    }
}
