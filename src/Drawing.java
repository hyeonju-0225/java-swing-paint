import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

// 그림 데이터(도형 목록)와 되돌리기/다시하기 기록을 관리하는 클래스
// 화면(Swing)과 분리해 두어서 테스트 코드에서 바로 확인할 수 있음
public class Drawing {

    public static final int WIDTH = 900;
    public static final int HEIGHT = 560;
    public static final int MAX_HISTORY = 50; // 되돌리기 최대 횟수

    private List<Figure> figures = new ArrayList<>();
    private final Deque<List<Figure>> undoStack = new ArrayDeque<>();
    private final Deque<List<Figure>> redoStack = new ArrayDeque<>();
    private boolean modified = false; // 저장 후 변경 여부

    public List<Figure> getFigures() {
        return Collections.unmodifiableList(figures);
    }

    public int size() {
        return figures.size();
    }

    // 변경 직전 상태를 되돌리기 기록에 저장
    private void saveHistory() {
        undoStack.push(new ArrayList<>(figures));
        if (undoStack.size() > MAX_HISTORY) {
            undoStack.removeLast(); // 가장 오래된 기록 삭제
        }
        redoStack.clear(); // 새 작업을 하면 다시하기 기록은 사라짐
        modified = true;
    }

    public void add(Figure f) {
        if (f == null) {
            throw new IllegalArgumentException("도형이 null임");
        }
        saveHistory();
        figures.add(f);
    }

    public void clear() {
        if (figures.isEmpty()) {
            return;
        }
        saveHistory();
        figures.clear();
    }

    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }

    public boolean undo() {
        if (!canUndo()) {
            return false;
        }
        redoStack.push(figures);
        figures = undoStack.pop();
        modified = true;
        return true;
    }

    public boolean redo() {
        if (!canRedo()) {
            return false;
        }
        undoStack.push(figures);
        figures = redoStack.pop();
        modified = true;
        return true;
    }

    // 파일에서 불러온 도형으로 교체 (기록 초기화)
    public void replaceAll(List<Figure> loaded) {
        figures = new ArrayList<>(loaded);
        undoStack.clear();
        redoStack.clear();
        modified = false;
    }

    public boolean isModified() { return modified; }
    public void setSaved() { modified = false; }

    // 흰 배경 위에 모든 도형을 그림 (화면 출력, PNG 내보내기에서 같이 사용)
    public void paintAll(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(EraserFigure.BACKGROUND);
        g.fillRect(0, 0, WIDTH, HEIGHT);
        for (Figure f : figures) {
            f.draw(g); // 도형마다 자기 방식대로 그림 (다형성)
        }
    }

    public BufferedImage toImage() {
        BufferedImage img = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        paintAll(g);
        g.dispose();
        return img;
    }
}
