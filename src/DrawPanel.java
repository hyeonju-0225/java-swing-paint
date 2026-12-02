import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

// 실제로 그림을 그리는 영역. 마우스 입력을 받아 도형을 만들고 Drawing에 추가함
public class DrawPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    // 그림이 바뀌거나 마우스가 움직일 때 PaintFrame에 알려 주기 위한 인터페이스
    public interface Listener {
        void drawingChanged();
        void mouseMoved(Point p);
    }

    private final Drawing drawing;
    private Listener listener;

    private Tool tool = Tool.PEN;
    private Color color = Color.BLACK;
    private int strokeWidth = 3;
    private boolean filled = false;

    private Figure preview; // 드래그 중인 도형 (마우스를 놓으면 Drawing에 추가)
    private Point start;

    public DrawPanel(Drawing drawing) {
        this.drawing = drawing;
        setPreferredSize(new Dimension(Drawing.WIDTH, Drawing.HEIGHT));
        setBackground(EraserFigure.BACKGROUND);
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                start = clamp(e.getPoint());
                preview = tool.create(color, strokeWidth, filled, start, start);
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                Point p = clamp(e.getPoint());
                notifyMove(p);
                if (preview == null) {
                    return;
                }
                if (tool.isFreehand()) {
                    ((PenFigure) preview).addPoint(p);
                } else {
                    preview = tool.create(color, strokeWidth, filled, start, p);
                }
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (preview == null) {
                    return;
                }
                Point end = clamp(e.getPoint());
                // 직선·사각형·원은 드래그 없이 클릭만 하면 추가하지 않음
                if (tool.isFreehand() || !end.equals(start)) {
                    drawing.add(preview);
                }
                preview = null;
                repaint();
                if (listener != null) {
                    listener.drawingChanged();
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                notifyMove(e.getPoint());
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    // 그림 영역 밖으로 드래그해도 좌표가 영역 안에 머물도록 함
    private Point clamp(Point p) {
        int x = Math.max(0, Math.min(Drawing.WIDTH - 1, p.x));
        int y = Math.max(0, Math.min(Drawing.HEIGHT - 1, p.y));
        return new Point(x, y);
    }

    private void notifyMove(Point p) {
        if (listener != null) {
            listener.mouseMoved(p);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        drawing.paintAll(g2);
        if (preview != null) {
            preview.draw(g2);
        }
        g2.dispose();
    }

    public void setListener(Listener listener) { this.listener = listener; }
    public Tool getTool() { return tool; }
    public void setTool(Tool tool) { this.tool = tool; }
    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }
    public int getStrokeWidth() { return strokeWidth; }
    public void setStrokeWidth(int w) { this.strokeWidth = w; }
    public boolean isFilled() { return filled; }
    public void setFilled(boolean filled) { this.filled = filled; }
}
