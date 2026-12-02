import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

// 그림판에 그려지는 모든 도형의 부모 클래스
public abstract class Figure {

    private final Color color;
    private final int strokeWidth;

    protected Figure(Color color, int strokeWidth) {
        if (color == null) {
            throw new IllegalArgumentException("색이 지정되지 않음");
        }
        if (strokeWidth < 1 || strokeWidth > 50) {
            throw new IllegalArgumentException("굵기는 1~50 사이여야 함: " + strokeWidth);
        }
        this.color = color;
        this.strokeWidth = strokeWidth;
    }

    public Color getColor() { return color; }
    public int getStrokeWidth() { return strokeWidth; }

    // 도형별로 그리는 방법이 다르므로 자식 클래스에서 구현
    protected abstract void drawShape(Graphics2D g);

    // 파일 저장용 종류 이름 (PEN, LINE, RECT, OVAL, ERASER)
    public abstract String getType();

    // 파일 저장용 좌표 문자열
    protected abstract String coordsToText();

    // 도형이 차지하는 영역
    public abstract Rectangle getBounds();

    public final void draw(Graphics2D g) {
        g.setColor(getDrawColor());
        g.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        drawShape(g);
    }

    // 지우개는 배경색으로 그리기 위해 재정의함
    protected Color getDrawColor() {
        return color;
    }

    // 저장 형식: 종류;색;굵기;추가정보;좌표
    public String toFileLine() {
        return getType() + ";" + colorToHex(color) + ";" + strokeWidth + ";" + extraInfo() + ";" + coordsToText();
    }

    // 채우기 여부 등 도형별 추가 정보 (없으면 "-")
    protected String extraInfo() {
        return "-";
    }

    public static String colorToHex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }
}
