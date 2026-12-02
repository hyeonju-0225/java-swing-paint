import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;

// 화면 없이 그림 데이터, 되돌리기, 파일 저장·불러오기를 확인하는 테스트
// 실행: java -cp out PaintTest
public class PaintTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("===== 그림판 테스트 =====");
        run("T01 도형 추가", PaintTest::testAdd);
        run("T02 되돌리기·다시하기", PaintTest::testUndoRedo);
        run("T03 되돌린 뒤 새로 그리면 다시하기 기록 삭제", PaintTest::testRedoCleared);
        run("T04 전체 지우기도 되돌리기 가능", PaintTest::testClearUndo);
        run("T05 되돌리기 최대 50번", PaintTest::testHistoryLimit);
        run("T06 거꾸로 드래그해도 사각형 크기 정상", PaintTest::testReverseDrag);
        run("T07 잘못된 굵기·색 거부", PaintTest::testInvalidFigure);
        run("T08 도구별로 맞는 도형 생성", PaintTest::testToolCreate);
        run("T09 저장 후 불러오기 (도형 종류·색·굵기·채우기 유지)", PaintTest::testSaveLoad);
        run("T10 그림판 파일이 아니면 오류", PaintTest::testBadHeader);
        run("T11 손상된 줄이 있으면 오류 + 줄 번호 표시", PaintTest::testCorruptedLines);
        run("T12 없는 파일 열기 오류", PaintTest::testMissingFile);
        run("T13 PNG 내보내기", PaintTest::testExportPng);
        run("T14 저장 여부(modified) 표시", PaintTest::testModifiedFlag);
        run("T15 확장자 자동 추가", PaintTest::testExtension);

        System.out.println("-------------------------");
        System.out.println("결과: 통과 " + passed + "개 / 실패 " + failed + "개");
        if (failed > 0) {
            System.exit(1);
        }
    }

    static void testAdd() {
        Drawing d = new Drawing();
        d.add(rect(false));
        d.add(new LineFigure(Color.BLUE, 2, p(0, 0), p(50, 50)));
        check(d.size() == 2, "2개");
    }

    static void testUndoRedo() {
        Drawing d = new Drawing();
        d.add(rect(false));
        d.add(rect(true));
        check(d.undo() && d.size() == 1, "되돌리기 후 1개");
        check(d.undo() && d.size() == 0, "되돌리기 후 0개");
        check(!d.undo(), "더 이상 되돌릴 수 없음");
        check(d.redo() && d.redo() && d.size() == 2, "다시하기 2번 후 2개");
        check(!d.redo(), "더 이상 다시할 수 없음");
    }

    static void testRedoCleared() {
        Drawing d = new Drawing();
        d.add(rect(false));
        d.undo();
        d.add(rect(true));
        check(!d.canRedo(), "다시하기 기록 없음");
    }

    static void testClearUndo() {
        Drawing d = new Drawing();
        d.add(rect(false));
        d.add(rect(true));
        d.clear();
        check(d.size() == 0, "지운 뒤 0개");
        d.undo();
        check(d.size() == 2, "되돌리면 2개 복구");
    }

    static void testHistoryLimit() {
        Drawing d = new Drawing();
        for (int i = 0; i < 60; i++) {
            d.add(rect(false));
        }
        int count = 0;
        while (d.undo()) {
            count++;
        }
        check(count == Drawing.MAX_HISTORY, "50번만 되돌려짐 (실제 " + count + ")");
        check(d.size() == 10, "60개 중 10개 남음");
    }

    static void testReverseDrag() {
        RectFigure r = new RectFigure(Color.RED, 1, p(100, 80), p(20, 30), false);
        check(r.getBounds().equals(new Rectangle(20, 30, 80, 50)), "x=20,y=30,w=80,h=50");
    }

    static void testInvalidFigure() {
        expectIAE(() -> new LineFigure(Color.RED, 0, p(0, 0), p(1, 1)), "굵기 0");
        expectIAE(() -> new LineFigure(Color.RED, 51, p(0, 0), p(1, 1)), "굵기 51");
        expectIAE(() -> new LineFigure(null, 3, p(0, 0), p(1, 1)), "색 null");
        expectIAE(() -> new PenFigure(Color.RED, 3, List.of()), "점 없는 펜");
    }

    static void testToolCreate() {
        check(Tool.PEN.create(Color.RED, 2, false, p(0, 0), p(0, 0)) instanceof PenFigure, "펜");
        check(Tool.LINE.create(Color.RED, 2, false, p(0, 0), p(5, 5)) instanceof LineFigure, "직선");
        check(Tool.RECT.create(Color.RED, 2, true, p(0, 0), p(5, 5)) instanceof RectFigure, "사각형");
        check(Tool.OVAL.create(Color.RED, 2, false, p(0, 0), p(5, 5)) instanceof OvalFigure, "원");
        Figure e = Tool.ERASER.create(Color.RED, 10, false, p(0, 0), p(0, 0));
        check(e instanceof EraserFigure && e.getColor().equals(Color.WHITE), "지우개는 흰색");
    }

    static void testSaveLoad() throws Exception {
        Path tmp = Files.createTempFile("paint", ".pnt");
        try {
            Drawing d = new Drawing();
            PenFigure pen = new PenFigure(Color.BLACK, 3, p(1, 1));
            pen.addPoint(p(5, 6));
            pen.addPoint(p(9, 12));
            d.add(pen);
            d.add(new LineFigure(new Color(0x1E88E5), 5, p(10, 10), p(200, 40)));
            d.add(new RectFigure(new Color(0xE53935), 2, p(30, 30), p(130, 90), true));
            d.add(new OvalFigure(new Color(0x43A047), 8, p(300, 100), p(400, 220), false));
            d.add(new EraserFigure(12, List.of(p(50, 50), p(60, 60))));
            DrawingFile.save(d, tmp);

            List<Figure> loaded = DrawingFile.load(tmp);
            check(loaded.size() == 5, "5개 불러옴");
            for (int i = 0; i < 5; i++) {
                check(loaded.get(i).toFileLine().equals(d.getFigures().get(i).toFileLine()),
                        (i + 1) + "번째 도형 내용 동일");
            }
            check(((PenFigure) loaded.get(0)).getPoints().size() == 3, "펜 점 3개");
            check(((RectFigure) loaded.get(2)).isFilled(), "사각형 채우기 유지");
            check(loaded.get(4) instanceof EraserFigure, "지우개 유지");
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    static void testBadHeader() throws Exception {
        Path tmp = write("hello world\nRECT;#000000;3;LINE;0,0 10,10\n");
        try {
            DrawingFile.load(tmp);
            check(false, "예외가 나야 함");
        } catch (DrawingFormatException e) {
            check(e.getLineNumber() == 1, "1번째 줄 오류");
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    static void testCorruptedLines() throws Exception {
        String[] bad = {
            "RECT;#000000;3;LINE",              // 항목 부족
            "STAR;#000000;3;-;0,0 10,10",        // 없는 종류
            "RECT;black;3;LINE;0,0 10,10",       // 색 형식
            "RECT;#000000;abc;LINE;0,0 10,10",   // 굵기 숫자 아님
            "RECT;#000000;99;LINE;0,0 10,10",    // 굵기 범위
            "LINE;#000000;3;-;0,0",              // 좌표 1개
            "PEN;#000000;3;-;1,2,3",             // 좌표 형식
        };
        for (String line : bad) {
            Path tmp = write(DrawingFile.HEADER + "\nOVAL;#000000;3;LINE;0,0 10,10\n" + line + "\n");
            try {
                DrawingFile.load(tmp);
                check(false, "예외가 나야 함: " + line);
            } catch (DrawingFormatException e) {
                check(e.getLineNumber() == 3, "3번째 줄로 표시: " + line + " → " + e.getMessage());
            } finally {
                Files.deleteIfExists(tmp);
            }
        }
    }

    static void testMissingFile() throws Exception {
        try {
            DrawingFile.load(Path.of("없는파일_" + System.nanoTime() + ".pnt"));
            check(false, "예외가 나야 함");
        } catch (NoSuchFileException e) {
            // 정상
        }
    }

    static void testExportPng() throws Exception {
        File tmp = File.createTempFile("paint", ".png");
        try {
            Drawing d = new Drawing();
            d.add(new RectFigure(Color.RED, 1, p(0, 0), p(100, 100), true));
            DrawingFile.exportPng(d, tmp);
            BufferedImage img = ImageIO.read(tmp);
            check(img.getWidth() == Drawing.WIDTH && img.getHeight() == Drawing.HEIGHT, "크기 900x560");
            check((img.getRGB(50, 50) & 0xFFFFFF) == 0xFF0000, "채운 사각형 안은 빨강");
            check((img.getRGB(500, 400) & 0xFFFFFF) == 0xFFFFFF, "바깥은 흰색");
        } finally {
            tmp.delete();
        }
    }

    static void testModifiedFlag() {
        Drawing d = new Drawing();
        check(!d.isModified(), "처음엔 변경 없음");
        d.add(rect(false));
        check(d.isModified(), "추가하면 변경됨");
        d.setSaved();
        check(!d.isModified(), "저장하면 변경 없음");
    }

    static void testExtension() {
        check(DrawingFile.withExtension(new File("a"), "pnt").getName().equals("a.pnt"), "a → a.pnt");
        check(DrawingFile.withExtension(new File("b.pnt"), "pnt").getName().equals("b.pnt"), "b.pnt 그대로");
        check(DrawingFile.withExtension(new File("c.PNG"), "png").getName().equals("c.PNG"), "대문자 확장자 인정");
    }

    // ---------- 도우미 ----------

    static Point p(int x, int y) {
        return new Point(x, y);
    }

    static RectFigure rect(boolean filled) {
        return new RectFigure(Color.RED, 2, p(10, 10), p(60, 40), filled);
    }

    static Path write(String text) throws Exception {
        Path tmp = Files.createTempFile("paint", ".pnt");
        Files.writeString(tmp, text, StandardCharsets.UTF_8);
        return tmp;
    }

    static void expectIAE(Runnable r, String name) {
        try {
            r.run();
            check(false, name + " 거부되어야 함");
        } catch (IllegalArgumentException e) {
            // 정상
        }
    }

    static void check(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }

    interface TestCase {
        void run() throws Exception;
    }

    static void run(String name, TestCase t) {
        try {
            t.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable e) {
            failed++;
            System.out.println("[FAIL] " + name + " → " + e);
        }
    }
}
