import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// 마우스를 따라 자유롭게 그리는 선
public class PenFigure extends Figure {

    private final List<Point> points = new ArrayList<>();

    public PenFigure(Color color, int strokeWidth, Point start) {
        super(color, strokeWidth);
        points.add(new Point(start));
    }

    // 파일에서 불러올 때 사용
    public PenFigure(Color color, int strokeWidth, List<Point> pts) {
        super(color, strokeWidth);
        if (pts == null || pts.isEmpty()) {
            throw new IllegalArgumentException("점이 하나도 없음");
        }
        for (Point p : pts) {
            points.add(new Point(p));
        }
    }

    // 드래그 중에 점 추가
    public void addPoint(Point p) {
        points.add(new Point(p));
    }

    public List<Point> getPoints() {
        return Collections.unmodifiableList(points);
    }

    @Override
    protected void drawShape(Graphics2D g) {
        if (points.size() == 1) { // 클릭만 한 경우 점 하나
            Point p = points.get(0);
            g.drawLine(p.x, p.y, p.x, p.y);
            return;
        }
        for (int i = 1; i < points.size(); i++) {
            Point a = points.get(i - 1);
            Point b = points.get(i);
            g.drawLine(a.x, a.y, b.x, b.y);
        }
    }

    @Override
    public String getType() { return "PEN"; }

    @Override
    protected String coordsToText() {
        StringBuilder sb = new StringBuilder();
        for (Point p : points) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(p.x).append(',').append(p.y);
        }
        return sb.toString();
    }

    @Override
    public Rectangle getBounds() {
        Rectangle r = new Rectangle(points.get(0));
        for (Point p : points) {
            r.add(p);
        }
        return r;
    }
}
