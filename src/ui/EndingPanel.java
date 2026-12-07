package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;

public class EndingPanel extends JPanel {
    private static final Color PAPER_BG = new Color(246, 232, 202);
    private static final Color SELECTED_BG = new Color(224, 174, 82);
    private static final Color DARK_PANEL_BG = new Color(28, 17, 10, 215);
    private static final Color INK_DARK = new Color(42, 26, 14);
    private static final Color BRASS_BORDER = new Color(184, 136, 72);

    private final GameFrame gameFrame;

    private final JLabel endingTitleLabel = new JLabel("엔딩 대기 중", SwingConstants.CENTER);
    private final JTextArea endingBodyArea = new JTextArea(3, 50);
    private final JButton btnRetryTruth = new JButton("다시추리");
    private final JButton btnBackToTitle = new JButton("메인 화면으로");

    private Image panelBgImage;

    public EndingPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));

        ImageIcon bgIcon = new ImageIcon("resources/ending_bg.png");
        if (bgIcon.getIconWidth() <= 0) {
            bgIcon = new ImageIcon("resources/office_bg.png");
        }
        if (bgIcon.getIconWidth() > 0) {
            this.panelBgImage = bgIcon.getImage();
        }

        styleRetryButton(btnRetryTruth);
        styleRetryButton(btnBackToTitle);
        btnBackToTitle.setBackground(PAPER_BG);   // 주 버튼(다시추리)과 구분되도록 종이색

        // 제목은 맨 위가 아니라 설명창 위쪽 빈 공간의 가운데에 둔다
        JPanel centerTitle = new JPanel(new GridBagLayout());
        centerTitle.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        centerTitle.add(createTopTitle(), gbc);

        add(centerTitle, BorderLayout.CENTER);
        add(createLowerSection(), BorderLayout.SOUTH);

        bindEvents();
        showEnding("결말 판정 전", "최종 추리를 제출하면 엔딩 결과가 이곳에 표시됩니다.", false, null);
    }

    private TitledBorder createBrassTitle(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BRASS_BORDER, 1),
                title
        );
        border.setTitleFont(new Font("SansSerif", Font.BOLD, 12));
        border.setTitleColor(new Color(242, 212, 156));
        return border;
    }

    private void styleRetryButton(JButton btn) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBackground(SELECTED_BG);
        btn.setForeground(INK_DARK);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 226, 150), 2),
                BorderFactory.createEmptyBorder(8, 22, 8, 22)
        ));
    }

    private JPanel createTopTitle() {
        // 배경을 살짝 비치게(반투명) 직접 칠한다. 투명도는 아래 Color의 마지막 값(0~255, 작을수록 투명)
        JPanel top = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        top.setOpaque(false);
        top.setBackground(new Color(28, 17, 10, 140));
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BRASS_BORDER, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        endingTitleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        endingTitleLabel.setForeground(new Color(248, 232, 198));
        top.add(endingTitleLabel, BorderLayout.CENTER);
        return top;
    }

    private JPanel createLowerSection() {
        JPanel lower = new JPanel(new BorderLayout(0, 8));
        lower.setOpaque(false);

        endingBodyArea.setEditable(false);
        endingBodyArea.setLineWrap(true);
        endingBodyArea.setWrapStyleWord(true);
        endingBodyArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        endingBodyArea.setMargin(new Insets(10, 16, 10, 16));
        endingBodyArea.setOpaque(true);
        endingBodyArea.setBackground(PAPER_BG);
        endingBodyArea.setForeground(INK_DARK);

        JScrollPane descScroll = new JScrollPane(endingBodyArea);
        descScroll.setPreferredSize(new Dimension(0, 145));
        descScroll.setOpaque(false);
        descScroll.getViewport().setOpaque(false);
        descScroll.setBorder(createBrassTitle("엔딩 설명"));

        JPanel rightBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        rightBtnPanel.setOpaque(false);
        rightBtnPanel.add(btnBackToTitle);
        rightBtnPanel.add(Box.createHorizontalStrut(8));
        rightBtnPanel.add(btnRetryTruth);

        lower.add(descScroll, BorderLayout.CENTER);
        lower.add(rightBtnPanel, BorderLayout.SOUTH);
        return lower;
    }

    private void bindEvents() {
        btnRetryTruth.addActionListener(e -> gameFrame.retryFinalTruth());
        btnBackToTitle.addActionListener(e -> gameFrame.restartToTitle());
    }

    /** '다시추리' 버튼을 보이거나 숨긴다 (의뢰 거절 엔딩에서는 숨김). */
    public void setRetryAvailable(boolean available) {
        btnRetryTruth.setVisible(available);
    }

    public void showEnding(String title, String body, boolean isTrueEnding, String photoCaption) {
        endingTitleLabel.setText(title != null ? title : "엔딩");
        endingBodyArea.setText(body != null ? body : "");
        endingBodyArea.setCaretPosition(0);

        String imagePath = isTrueEnding
                ? "resources/true_ed.png"
                : (title != null && title.contains("노멀"))
                ? "resources/truth_bg.png"
                : "resources/bad_ed.png";

        ImageIcon icon = new ImageIcon(imagePath);
        if (icon.getIconWidth() > 0) {
            panelBgImage = icon.getImage();
        }

        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int w = getWidth();
        int h = getHeight();

        if (panelBgImage != null) {
            g2.drawImage(panelBgImage, 0, 0, w, h, this);
            g2.setColor(new Color(14, 9, 5, 75));
            g2.fillRect(0, 0, w, h);
        } else {
            g2.setColor(new Color(34, 22, 14));
            g2.fillRect(0, 0, w, h);
        }

        g2.dispose();
    }
}