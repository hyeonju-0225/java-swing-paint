import java.awt.Color;
import java.awt.Point;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

// 그림 파일(.pnt) 저장·불러오기, PNG 내보내기
//
// .pnt 형식 (텍스트, UTF-8)
//   1번째 줄: PAINT 1
//   2번째 줄부터 도형 한 개당 한 줄: 종류;색;굵기;채우기;좌표
//   예) RECT;#FF0000;3;FILL;10,10 120,80
//       PEN;#000000;2;-;5,5 6,7 8,9
public class DrawingFile {

    public static final String HEADER = "PAINT 1";
    public static final String EXTENSION = "pnt";

    private DrawingFile() { }

    public static void save(Drawing drawing, Path path) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            w.write(HEADER);
            w.newLine();
            for (Figure f : drawing.getFigures()) {
                w.write(f.toFileLine());
                w.newLine();
            }
        }
    }

    // 형식 오류가 하나라도 있으면 아무것도 불러오지 않고 예외 발생 (그리던 그림이 망가지지 않게)
    public static List<Figure> load(Path path) throws IOException, DrawingFormatException {
        List<Figure> result = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = r.readLine();
            if (header == null || !header.trim().equals(HEADER)) {
                throw new DrawingFormatException(1, "그림판 파일이 아님 (첫 줄이 '" + HEADER + "'가 아님)");
            }
            String line;
            int lineNo = 1;
            while ((line = r.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) {
                    continue;
                }
                result.add(parseLine(line.trim(), lineNo));
            }
        }
        return result;
    }

    static Figure parseLine(String line, int lineNo) throws DrawingFormatException {
        String[] f = line.split(";", -1);
        if (f.length != 5) {
            throw new DrawingFormatException(lineNo, "항목이 5개가 아님");
        }
        try {
            String type = f[0];
            Color color = Color.decode(f[1]);
            int width = Integer.parseInt(f[2]);
            boolean filled = f[3].equals("FILL");
            List<Point> pts = parsePoints(f[4]);

            switch (type) {
                case "PEN":
                    return new PenFigure(color, width, pts);
                case "ERASER":
                    return new EraserFigure(width, pts);
                case "LINE":
                    checkTwoPoints(pts, lineNo);
                    return new LineFigure(color, width, pts.get(0), pts.get(1));
                case "RECT":
                    checkTwoPoints(pts, lineNo);
                    return new RectFigure(color, width, pts.get(0), pts.get(1), filled);
                case "OVAL":
                    checkTwoPoints(pts, lineNo);
                    return new OvalFigure(color, width, pts.get(0), pts.get(1), filled);
                default:
                    throw new DrawingFormatException(lineNo, "알 수 없는 도형 종류: " + type);
            }
        } catch (NumberFormatException e) {
            // Color.decode, Integer.parseInt에서 발생
            throw new DrawingFormatException(lineNo, "숫자 또는 색 형식 오류");
        } catch (IllegalArgumentException e) {
            // 굵기 범위 오류, 점 없음 등 (Figure 생성자에서 발생)
            throw new DrawingFormatException(lineNo, e.getMessage());
        }
    }

    private static List<Point> parsePoints(String text) {
        List<Point> pts = new ArrayList<>();
        for (String token : text.trim().split(" +")) {
            if (token.isEmpty()) {
                continue;
            }
            String[] xy = token.split(",");
            if (xy.length != 2) {
                throw new NumberFormatException("좌표 형식 오류: " + token);
            }
            pts.add(new Point(Integer.parseInt(xy[0]), Integer.parseInt(xy[1])));
        }
        return pts;
    }

    private static void checkTwoPoints(List<Point> pts, int lineNo) throws DrawingFormatException {
        if (pts.size() != 2) {
            throw new DrawingFormatException(lineNo, "좌표가 2개여야 함");
        }
    }

    public static void exportPng(Drawing drawing, File file) throws IOException {
        if (!ImageIO.write(drawing.toImage(), "png", file)) {
            throw new IOException("PNG 저장을 지원하지 않음");
        }
    }

    // 확장자가 없으면 붙여 줌
    public static File withExtension(File file, String ext) {
        String name = file.getName().toLowerCase();
        if (name.endsWith("." + ext)) {
            return file;
        }
        return new File(file.getParentFile(), file.getName() + "." + ext);
    }
}
