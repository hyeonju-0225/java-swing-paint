import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;

public abstract class BoxFigure extends Figure {

    private int x1, y1;      // 마우스를 누른 위치
    private int x2, y2;      // 마우스를 뗀 위치
    private boolean filled;  // true면 채우기, false면 테두리만

    protected BoxFigure(Color color, int strokeWidth, Point start, Point end, boolean filled) {
        super(color, strokeWidth);
        x1 = start.x;
        y1 = start.y;
        x2 = end.x;
        y2 = end.y;
        this.filled = filled;
    }

    public boolean isFilled() {
        return filled;
    }

    @Override
    public Rectangle getBounds() {
        int left = x1;
        int top = y1;
        if (x2 < left) left = x2;
        if (y2 < top) top = y2;

        int width = x2 - x1;
        int height = y2 - y1;
        if (width < 0) width = -width;    // 음수면 양수로 바꿔줌
        if (height < 0) height = -height;

        return new Rectangle(left, top, width, height);
    }

    // 채우기 모드인지 보고 fill이나 outline 중 하나를 부른다
    @Override
    protected void drawShape(Graphics2D g) {
        Rectangle box = getBounds();
        if (!filled) {
            outline(g, box);
            return;
        }
        fill(g, box);
    }

    protected abstract void fill(Graphics2D g, Rectangle r);

    protected abstract void outline(Graphics2D g, Rectangle r);

    // 저장할 때 채우기면 FILL, 아니면 LINE
    @Override
    protected String extraInfo() {
        if (filled) {
            return "FILL";
        }
        return "LINE";
    }

    // 두 점을 "10,10 50,50" 형태로 만든다
    @Override
    protected String coordsToText() {
        String startText = x1 + "," + y1;
        String endText = x2 + "," + y2;
        return startText + " " + endText;
    }
}
