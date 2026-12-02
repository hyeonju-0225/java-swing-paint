import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.filechooser.FileNameExtensionFilter;

// 그림판 메인 창: 메뉴, 도구 모음, 그림 영역, 상태 표시줄로 구성
public class PaintFrame extends JFrame implements DrawPanel.Listener {
    private static final long serialVersionUID = 1L;

    private static final Integer[] WIDTHS = {1, 2, 3, 5, 8, 12, 20};
    private static final Color[] PALETTE = {
        Color.BLACK, new Color(0xE53935), new Color(0xFB8C00), new Color(0xFDD835),
        new Color(0x43A047), new Color(0x1E88E5), new Color(0x8E24AA), new Color(0x9E9E9E)
    };

    private final Drawing drawing = new Drawing();
    private final DrawPanel panel = new DrawPanel(drawing);
    private final Map<Tool, JToggleButton> toolButtons = new EnumMap<>(Tool.class);
    private final JButton colorButton = new JButton("색 선택");
    private final JLabel status = new JLabel(" ");
    private File currentFile; // 현재 열려 있는 파일 (없으면 null)
    private Point mousePos = new Point(0, 0);

    private Action undoAction;
    private Action redoAction;

    public PaintFrame() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exit();
            }
        });

        createActions();
        setJMenuBar(createMenuBar());
        add(createToolBar(), BorderLayout.NORTH);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        center.setBackground(new Color(0xDDDDDD));
        panel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        center.add(panel);
        add(center, BorderLayout.CENTER);

        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(status, BorderLayout.SOUTH);

        panel.setListener(this);
        selectTool(Tool.PEN);
        pack();
        setLocationRelativeTo(null);
        refresh();
    }

    // ---------- 메뉴 ----------

    private void createActions() {
        undoAction = new AbstractAction("되돌리기") {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawing.undo();
                refresh();
            }
        };
        undoAction.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));

        redoAction = new AbstractAction("다시하기") {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawing.redo();
                refresh();
            }
        };
        redoAction.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK));
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("파일");
        file.add(menuItem("새로 만들기", KeyEvent.VK_N, e -> newDrawing()));
        file.add(menuItem("열기...", KeyEvent.VK_O, e -> openFile()));
        file.add(menuItem("저장", KeyEvent.VK_S, e -> save()));
        file.add(menuItem("다른 이름으로 저장...", 0, e -> saveAs()));
        file.addSeparator();
        file.add(menuItem("PNG로 내보내기...", KeyEvent.VK_E, e -> exportPng()));
        file.addSeparator();
        file.add(menuItem("종료", 0, e -> exit()));

        JMenu edit = new JMenu("편집");
        edit.add(undoAction);
        edit.add(redoAction);
        edit.addSeparator();
        edit.add(menuItem("전체 지우기", 0, e -> {
            drawing.clear();
            refresh();
        }));

        bar.add(file);
        bar.add(edit);
        return bar;
    }

    private javax.swing.JMenuItem menuItem(String text, int key, java.awt.event.ActionListener l) {
        javax.swing.JMenuItem item = new javax.swing.JMenuItem(text);
        if (key != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK));
        }
        item.addActionListener(l);
        return item;
    }

    // ---------- 도구 모음 ----------

    private JToolBar createToolBar() {
        JToolBar bar = new JToolBar();
        bar.setFloatable(false);

        ButtonGroup group = new ButtonGroup();
        for (Tool t : Tool.values()) {
            JToggleButton b = new JToggleButton(t.getLabel());
            b.addActionListener(e -> selectTool(t));
            group.add(b);
            bar.add(b);
            toolButtons.put(t, b);
        }
        bar.addSeparator();

        // 자주 쓰는 색
        for (Color c : PALETTE) {
            JButton b = new JButton();
            b.setBackground(c);
            b.setOpaque(true);
            b.setBorderPainted(true);
            b.setPreferredSize(new Dimension(22, 22));
            b.setMaximumSize(new Dimension(22, 22));
            b.setToolTipText(Figure.colorToHex(c));
            b.addActionListener(e -> setColor(c));
            bar.add(b);
        }
        colorButton.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "색 선택", panel.getColor());
            if (c != null) {
                setColor(c);
            }
        });
        bar.add(colorButton);
        bar.addSeparator();

        bar.add(new JLabel("굵기 "));
        JComboBox<Integer> widthBox = new JComboBox<>(WIDTHS);
        widthBox.setSelectedItem(panel.getStrokeWidth());
        widthBox.setMaximumSize(new Dimension(70, 26));
        widthBox.addActionListener(e -> {
            panel.setStrokeWidth((Integer) widthBox.getSelectedItem());
            refresh();
        });
        bar.add(widthBox);
        bar.addSeparator();

        JCheckBox fillBox = new JCheckBox("채우기");
        fillBox.addActionListener(e -> {
            panel.setFilled(fillBox.isSelected());
            refresh();
        });
        bar.add(fillBox);
        bar.addSeparator();

        bar.add(new JButton(undoAction));
        bar.add(new JButton(redoAction));
        return bar;
    }

    private void selectTool(Tool t) {
        panel.setTool(t);
        toolButtons.get(t).setSelected(true);
        refresh();
    }

    private void setColor(Color c) {
        panel.setColor(c);
        refresh();
    }

    // ---------- 파일 ----------

    private void newDrawing() {
        if (!confirmDiscard()) {
            return;
        }
        drawing.replaceAll(List.of());
        currentFile = null;
        refresh();
    }

    private JFileChooser pntChooser() {
        JFileChooser fc = new JFileChooser(currentFile != null ? currentFile.getParentFile() : new File("."));
        fc.setFileFilter(new FileNameExtensionFilter("그림판 파일 (*.pnt)", DrawingFile.EXTENSION));
        return fc;
    }

    private void openFile() {
        if (!confirmDiscard()) {
            return;
        }
        JFileChooser fc = pntChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            open(fc.getSelectedFile());
        }
    }

    // 파일 열기. 실패하면 오류 창을 띄우고 지금 그림은 그대로 둠
    public boolean open(File file) {
        try {
            List<Figure> loaded = DrawingFile.load(file.toPath());
            drawing.replaceAll(loaded);
            currentFile = file;
            refresh();
            return true;
        } catch (NoSuchFileException e) {
            showError("파일을 찾을 수 없습니다.\n" + file);
        } catch (DrawingFormatException e) {
            showError("파일 형식이 올바르지 않아 열 수 없습니다.\n" + e.getMessage());
        } catch (IOException e) {
            showError("파일을 읽는 중 오류가 발생했습니다.\n" + e.getMessage());
        }
        return false;
    }

    private boolean save() {
        if (currentFile == null) {
            return saveAs();
        }
        return writeTo(currentFile);
    }

    private boolean saveAs() {
        JFileChooser fc = pntChooser();
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        File file = DrawingFile.withExtension(fc.getSelectedFile(), DrawingFile.EXTENSION);
        if (file.exists() && !confirm(file.getName() + " 파일이 이미 있습니다. 덮어쓸까요?")) {
            return false;
        }
        return writeTo(file);
    }

    private boolean writeTo(File file) {
        try {
            DrawingFile.save(drawing, file.toPath());
            drawing.setSaved();
            currentFile = file;
            refresh();
            return true;
        } catch (IOException e) {
            showError("저장하지 못했습니다.\n" + e.getMessage());
            return false;
        }
    }

    private void exportPng() {
        JFileChooser fc = new JFileChooser(currentFile != null ? currentFile.getParentFile() : new File("."));
        fc.setFileFilter(new FileNameExtensionFilter("PNG 이미지 (*.png)", "png"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = DrawingFile.withExtension(fc.getSelectedFile(), "png");
        try {
            DrawingFile.exportPng(drawing, file);
            JOptionPane.showMessageDialog(this, "PNG로 저장했습니다.\n" + file.getName());
        } catch (IOException e) {
            showError("PNG로 저장하지 못했습니다.\n" + e.getMessage());
        }
    }

    // 저장하지 않은 변경이 있으면 저장할지 물어봄. 계속 진행해도 되면 true
    private boolean confirmDiscard() {
        if (!drawing.isModified()) {
            return true;
        }
        int r = JOptionPane.showConfirmDialog(this, "저장하지 않은 변경 내용이 있습니다. 저장할까요?",
                "그림판", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            return save();
        }
        return r == JOptionPane.NO_OPTION;
    }

    private void exit() {
        if (confirmDiscard()) {
            dispose();
            System.exit(0);
        }
    }

    private boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "그림판", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "오류", JOptionPane.ERROR_MESSAGE);
    }

    // ---------- 화면 갱신 ----------

    // 그림, 버튼 상태, 제목, 상태 표시줄을 현재 상태에 맞게 다시 표시
    private void refresh() {
        panel.repaint();
        undoAction.setEnabled(drawing.canUndo());
        redoAction.setEnabled(drawing.canRedo());
        colorButton.setForeground(panel.getColor());

        String name = (currentFile == null) ? "제목 없음" : currentFile.getName();
        setTitle((drawing.isModified() ? "*" : "") + name + " - 그림판");
        updateStatus();
    }

    private void updateStatus() {
        status.setText(String.format("도구: %s   색: %s   굵기: %d   채우기: %s   도형: %d개   위치: (%d, %d)",
                panel.getTool().getLabel(), Figure.colorToHex(panel.getColor()), panel.getStrokeWidth(),
                panel.isFilled() ? "켬" : "끔", drawing.size(), mousePos.x, mousePos.y));
    }

    @Override
    public void drawingChanged() {
        refresh();
    }

    @Override
    public void mouseMoved(Point p) {
        mousePos = p;
        updateStatus();
    }
}
