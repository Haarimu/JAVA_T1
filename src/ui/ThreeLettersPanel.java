package ui;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.*;

public class ThreeLettersPanel extends JPanel {
    private final GameFrame gameFrame;
    private int currentDay = 1;
    private Image bgImage;

    private final JButton btnLetter1 = createHotspotButton("첫 번째 편지");
    private final JButton btnLetter2 = createHotspotButton("두 번째 편지");
    private final JButton btnLetter3 = createHotspotButton("세 번째 편지");
    private final JButton btnBackRoom = new JButton("현장으로 돌아가기");

    public ThreeLettersPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(null);

        ImageIcon icon = new ImageIcon("resources/threeLetter.png");
        if (icon.getIconWidth() > 0) {
            this.bgImage = icon.getImage();
        }

        styleBackButton(btnBackRoom);

        btnLetter1.addActionListener(e -> gameFrame.openInspect("E01_1 - 첫 번째 편지", currentDay));
        btnLetter2.addActionListener(e -> gameFrame.openInspect("E01_2 - 두 번째 편지", currentDay));
        btnLetter3.addActionListener(e -> gameFrame.openInspect("E01_3 - 세 번째 편지", currentDay));
        btnBackRoom.addActionListener(e -> gameFrame.showCard(GameFrame.CARD_ROOM));

        add(btnLetter1);
        add(btnLetter2);
        add(btnLetter3);
        add(btnBackRoom);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutHotspots();
            }
        });
    }

    public void setCurrentDay(int day) {
        this.currentDay = day;
    }

    private JButton createHotspotButton(String tooltip) {
        JButton btn = new JButton();
        btn.setToolTipText(tooltip);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createLineBorder(new Color(245, 214, 140, 140), 2));
        return btn;
    }

    private void styleBackButton(JButton btn) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBackground(new Color(246, 232, 202));
        btn.setForeground(new Color(42, 26, 14));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(184, 136, 72), 2),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
    }

    private void layoutHotspots() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        // threeLetter.png 상의 세 영역 비율 좌표 (필요시 눈대중으로 미세 조정)
        btnLetter1.setBounds((int) (w * 0.08), (int) (h * 0.11), (int) (w * 0.39), (int) (h * 0.37));
        btnLetter2.setBounds((int) (w * 0.53), (int) (h * 0.11), (int) (w * 0.40), (int) (h * 0.27));
        btnLetter3.setBounds((int) (w * 0.72), (int) (h * 0.50), (int) (w * 0.24), (int) (h * 0.36));

        int backW = 155;
        int backH = 38;
        btnBackRoom.setBounds(w - backW - 24, h - backH - 20, backW, backH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        if (bgImage != null) {
            g2.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g2.setColor(new Color(28, 22, 18));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        g2.dispose();
    }
}