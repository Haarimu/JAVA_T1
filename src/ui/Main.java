package ui;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameFrame frame = new GameFrame();
            frame.appendLog("사건 [네 번째 편지는 도착하지 않았다] GUI가 시작되었습니다.");
            frame.setVisible(true);
        });
    }
}