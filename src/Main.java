import java.io.File;
import javax.swing.SwingUtilities;

// 프로그램 시작
// 실행 예) java -cp out Main                     → 빈 그림판
//         java -cp out Main samples/house.pnt   → 파일을 열면서 시작
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PaintFrame frame = new PaintFrame();
            frame.setVisible(true);
            if (args.length > 0) {
                frame.open(new File(args[0]));
            }
        });
    }
}
