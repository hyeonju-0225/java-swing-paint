import java.awt.Color;
import java.awt.Point;

// 그리기 도구 종류
public enum Tool {
    PEN("펜"),
    LINE("직선"),
    RECT("사각형"),
    OVAL("원"),
    ERASER("지우개");

    private final String label;

    Tool(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    // 마우스를 누른 순간 도구에 맞는 도형 생성 (end는 처음엔 start와 같음)
    public Figure create(Color color, int width, boolean filled, Point start, Point end) {
        switch (this) {
            case PEN:
                return new PenFigure(color, width, start);
            case LINE:
                return new LineFigure(color, width, start, end);
            case RECT:
                return new RectFigure(color, width, start, end, filled);
            case OVAL:
                return new OvalFigure(color, width, start, end, filled);
            case ERASER:
                return new EraserFigure(width, start);
            default:
                throw new IllegalStateException("알 수 없는 도구: " + this);
        }
    }

    // 펜, 지우개는 드래그하는 동안 점을 계속 추가함
    public boolean isFreehand() {
        return this == PEN || this == ERASER;
    }
}
