package ui;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.*;

public class ThreeLettersPanel extends JPanel {
    private final GameFrame gameFrame;
    private int currentDay = 1;
    private Image bgImage;

    private final JButton btnLetter1 = createLetterButton("첫 번째 편지");
    private final JButton btnLetter2 = createLetterButton("두 번째 편지");
    private final JButton btnLetter3 = createLetterButton("세 번째 편지");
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
        layoutHotspots();
        repaint();
    }
    private JButton createLetterButton(String text) {
        Color fillNormal = new Color(246, 232, 202);
        Color fillHover = new Color(255, 242, 210);
        Color borderNormal = new Color(184, 136, 72);
        Color borderHover = new Color(255, 224, 140);

        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                boolean hovered = getModel().isRollover();
                g2.setColor(hovered ? fillHover : fillNormal);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(new Color(42, 26, 14));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderNormal, 2),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        btn.addChangeListener(e -> {
            boolean hovered = btn.getModel().isRollover();
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(hovered ? borderHover : borderNormal, 2),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)
            ));
            btn.repaint();
        });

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
    private void placeCentered(JButton btn, double centerXRatio, double centerYRatio, int w, int h) {
        int cx = (int) (getWidth() * centerXRatio);
        int cy = (int) (getHeight() * centerYRatio);
        btn.setBounds(cx - w / 2, cy - h / 2, w, h);
    }

    private void layoutHotspots() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        int btnW = 126;
        int btnH = 34;

        placeCentered(btnLetter1, 0.275, 0.295, btnW, btnH);
        placeCentered(btnLetter2, 0.730, 0.245, btnW, btnH);
        placeCentered(btnLetter3, 0.845, 0.660, btnW, btnH);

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