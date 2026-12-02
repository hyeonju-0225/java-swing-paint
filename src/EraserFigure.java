import java.awt.Color;
import java.awt.Point;
import java.util.List;

// 지우개: 펜과 같은 방식이지만 배경색(흰색)으로 그림
public class EraserFigure extends PenFigure {

    public static final Color BACKGROUND = Color.WHITE;

    public EraserFigure(int strokeWidth, Point start) {
        super(BACKGROUND, strokeWidth, start);
    }

    public EraserFigure(int strokeWidth, List<Point> pts) {
        super(BACKGROUND, strokeWidth, pts);
    }

    @Override
    protected Color getDrawColor() {
        return BACKGROUND;
    }

    @Override
    public String getType() { return "ERASER"; }
}
