// 그림 파일(.pnt) 내용이 형식에 맞지 않을 때 발생시키는 예외
public class DrawingFormatException extends Exception {
    private static final long serialVersionUID = 1L;

    private final int lineNumber;

    public DrawingFormatException(int lineNumber, String message) {
        super(lineNumber > 0 ? lineNumber + "번째 줄: " + message : message);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
