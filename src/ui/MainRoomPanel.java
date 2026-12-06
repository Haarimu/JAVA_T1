package ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JOptionPane;

public class MainRoomPanel extends JPanel {
    private final GameFrame gameFrame;
    private Image backgroundImage; // 추후 1~3번 스타일 배경 이미지 연결용

    private final JLabel dayBadgeLabel = new JLabel("1일차");
    private final JButton btnBoard = createRoomButton("추리보드", true);
    private final JButton btnNextDay = createRoomButton("다음날로", true);

    private final List<JButton> clueButtons = new ArrayList<>();
    private final JTextArea logArea = new JTextArea(4, 40);
    private final JScrollPane logScrollPane;

    // 4일차 기준 단서 라벨 예시 (실제 일차별 단서 목록과 연동 가능)
    private static final List<List<String>> DAY_CLUES = List.of(
            List.of("E01 - 편지 세 통", "E02 - 최초 진술", "E03 - 우편 기록"),
            List.of("E04 - 소품 담당자", "E05 - 시계 수리공", "E06 - 전직 교사"),
            List.of("E07 - 10/14 신문 기사", "E08 - 가게 수령 장부", "E09 - 숨겨진 네 번째 편지", "E10 - 숨겨진 다섯 번째 편지"),
            List.of("E11 - 소품 인수 기록", "E12 - 전 주인 메모", "E13 - 새장 받침대 장치", "E14 - 은제 새장 관찰")
    );

    private int currentDay = 1;

    private final Set<String> inspectedClues = new HashSet<>();

    private boolean confirmNextDay() {
        List<String> clues = DAY_CLUES.get(currentDay - 1);
        int remaining = 0;
        for (String clue : clues) {
            if (!inspectedClues.contains(clue)) {
                remaining++;
            }
        }
        if (remaining == 0) {
            return true;
        }
        Object[] opts = {"예", "아니오"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "아직 확인하지 않은 단서가 " + remaining + "개 있습니다.\n정말 넘어가시겠습니까?",
                "확인",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null, opts, opts[1]);   // 기본 선택은 "아니오"
        return choice == 0;
    }
    public MainRoomPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(null); // 손그림의 공간 좌표 비율에 맞춰 배치

        // 선택적 배경 이미지 로드 (파일이 있으면 배경으로 사용, 없으면 클래식 사무실 드로잉)
        ImageIcon icon = new ImageIcon("resources/office_bg.png");
        if (icon.getIconWidth() > 0) {
            this.backgroundImage = icon.getImage();
        }

        dayBadgeLabel.setFont(new Font("Serif", Font.BOLD, 16));
        dayBadgeLabel.setForeground(new Color(245, 226, 184));
        dayBadgeLabel.setBackground(new Color(38, 24, 15, 210));
        dayBadgeLabel.setOpaque(true);
        dayBadgeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        dayBadgeLabel.setBorder(BorderFactory.createLineBorder(new Color(165, 125, 68), 1));
        add(dayBadgeLabel);

        add(btnBoard);
        add(btnNextDay);

        for (int i = 0; i < 4; i++) {
            JButton btn = createCluePaperButton("단서 " + (i + 1));
            clueButtons.add(btn);
            add(btn);
        }

        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        logArea.setBackground(new Color(24, 15, 9));
        logArea.setForeground(new Color(238, 224, 196));
        logArea.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        logScrollPane = new JScrollPane(logArea);
        logScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(140, 102, 54)),
                "사건 로그",
                0,
                0,
                new Font("SansSerif", Font.BOLD, 12),
                new Color(235, 205, 150)
        ));
        logScrollPane.setOpaque(false);
        logScrollPane.getViewport().setOpaque(false);
        add(logScrollPane);

        bindActions();
        setDay(1);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutSceneComponents();
            }
        });
    }

    private JButton createRoomButton(String text, boolean highlightBorder) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBackground(new Color(246, 232, 202));
        btn.setForeground(new Color(42, 26, 14));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        highlightBorder ? new Color(196, 148, 72) : new Color(90, 65, 40),
                        2
                ),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        return btn;
    }

    private JButton createCluePaperButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBackground(new Color(248, 224, 192));
        btn.setForeground(new Color(48, 28, 14));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120, 82, 46), 2),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return btn;
    }

    private void bindActions() {
        btnBoard.addActionListener(e -> gameFrame.showCard(GameFrame.CARD_BOARD));

        btnNextDay.addActionListener(e -> {
            if (!confirmNextDay()) {
                return;
            }
            if (currentDay < 4) {
                setDay(currentDay + 1);
                gameFrame.appendLog(currentDay + "일차가 시작되었습니다.");
            } else {
                gameFrame.appendLog("4일차 조사가 마무리되었습니다. 최종 추리를 진행하세요.");
                gameFrame.showCard(GameFrame.CARD_TRUTH);
            }
            refreshRoom();
        });

        for (int i = 0; i < clueButtons.size(); i++) {
            final int slotIndex = i;
            clueButtons.get(i).addActionListener(e -> {
                String label = clueButtons.get(slotIndex).getText();
                inspectedClues.add(label);
                gameFrame.openInspect(label, currentDay);
            });
        }
    }

    public void setDay(int day) {
        this.currentDay = Math.max(1, Math.min(4, day));
        dayBadgeLabel.setText(currentDay + "일차");
        btnNextDay.setText(currentDay >= 4 ? "최종 추리하기" : "다음날로");

        List<String> clues = DAY_CLUES.get(currentDay - 1);
        for (int i = 0; i < clueButtons.size(); i++) {
            if (i < clues.size()) {
                clueButtons.get(i).setText(clues.get(i));
                clueButtons.get(i).setVisible(true);
            } else {
                clueButtons.get(i).setVisible(false);
            }
        }
        layoutSceneComponents();
        repaint();
    }

    public void refreshRoom() {
        logArea.setText(gameFrame.getLogText());
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void layoutSceneComponents() {
        int w = Math.max(getWidth(), 800);
        int h = Math.max(getHeight(), 560);

        // 좌측 상단 일차 배지
        dayBadgeLabel.setBounds((int) (w * 0.03), (int) (h * 0.03), 90, 32);

        // 중앙 상단 사건 보드 위 '추리보드' 버튼 (4번 손그림 위치)
        btnBoard.setBounds((int) (w * 0.34), (int) (h * 0.17), (int) (w * 0.16), 40);

        // 우측 상단 캐비닛/문 위 '다음날로' 버튼 (4번 손그림 위치)
        btnNextDay.setBounds((int) (w * 0.67), (int) (h * 0.25), (int) (w * 0.15), 40);

        // 전면 책상 위 단서 3개 (4번 손그림 위치)
        int deskTopY = (int) (h * 0.56);
        int clueH = 44;

        int visibleCount = 0;
        for (JButton btn : clueButtons) {
            if (btn.isVisible()) {
                visibleCount++;
            }
        }

        if (visibleCount > 0) {
            int marginX = (int) (w * 0.08);
            int gap = (int) (w * 0.02);
            int usableW = w - (marginX * 2) - (gap * (visibleCount - 1));
            int clueW = usableW / visibleCount;

            // 남는 픽셀만큼 양쪽 여백에 더해 완전 가운데 정렬
            int totalUsedW = (clueW * visibleCount) + (gap * (visibleCount - 1));
            int startX = (w - totalUsedW) / 2;

            int visibleIndex = 0;
            for (int i = 0; i < clueButtons.size(); i++) {
                JButton btn = clueButtons.get(i);
                if (!btn.isVisible()) {
                    continue;
                }
                int x = startX + visibleIndex * (clueW + gap);
                btn.setBounds(x, deskTopY, clueW, clueH);
                visibleIndex++;
            }
        }

        // 하단 사건 로그 영역 (4번 손그림의 책상 앞부분 위치)
        int logH = Math.max(88, Math.min(130, (int) (h * 0.16)));
        int logY = Math.max(deskTopY + clueH + 16, h - logH - 18);
        logScrollPane.setBounds((int) (w * 0.04), logY, (int) (w * 0.92), logH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (backgroundImage != null) {
            g2.drawImage(backgroundImage, 0, 0, w, h, this);
        } else {
            drawClassicDetectiveOffice(g2, w, h);
        }

        g2.dispose();
    }

    private void drawClassicDetectiveOffice(Graphics2D g2, int w, int h) {
        int wallBottomY = (int) (h * 0.52);

        // 1. 벽면 (어두운 호두나무/올리브 브라운 톤)
        GradientPaint wallGrad = new GradientPaint(
                0, 0, new Color(46, 31, 20),
                0, wallBottomY, new Color(84, 53, 30)
        );
        g2.setPaint(wallGrad);
        g2.fillRect(0, 0, w, wallBottomY);

        // 2. 좌측 소파 (4번 손그림 위치)
        g2.setColor(new Color(128, 52, 74));
        Polygon sofa = new Polygon(
                new int[]{0, (int) (w * 0.22), (int) (w * 0.16), 0},
                new int[]{(int) (h * 0.26), (int) (h * 0.34), wallBottomY, wallBottomY},
                4
        );
        g2.fillPolygon(sofa);
        g2.setColor(new Color(62, 24, 36));
        g2.setStroke(new BasicStroke(2f));
        g2.drawPolygon(sofa);

        // 3. 중앙 상단 사건 보드
        int boardX = (int) (w * 0.28);
        int boardY = (int) (h * 0.06);
        int boardW = (int) (w * 0.28);
        int boardH = (int) (h * 0.27);
        g2.setColor(new Color(22, 18, 16));
        g2.fillRoundRect(boardX, boardY, boardW, boardH, 12, 12);
        g2.setColor(new Color(148, 108, 58));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(boardX, boardY, boardW, boardH, 12, 12);

        // 보드 위 핀/메모 카드 장식
        g2.setColor(new Color(238, 224, 190));
        g2.fillRect(boardX + 24, boardY + 20, 34, 26);
        g2.fillRect(boardX + boardW - 60, boardY + 24, 34, 26);
        g2.fillRect(boardX + boardW / 2 - 18, boardY + 16, 36, 24);

        // 4. 우측 상단 캐비닛/문장
        int cabX = (int) (w * 0.62);
        int cabY = (int) (h * 0.06);
        int cabW = (int) (w * 0.25);
        int cabH = (int) (h * 0.34);
        g2.setColor(new Color(68, 42, 24));
        g2.fillRect(cabX, cabY, cabW, cabH);
        g2.setColor(new Color(115, 76, 44));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(cabX + 12, cabY + 14, cabW / 2 - 18, cabH - 28);
        g2.drawRect(cabX + cabW / 2 + 6, cabY + 14, cabW / 2 - 18, cabH - 28);

        // 5. 우측 창문 & 블라인드 빛줄기 (1~3번 분위기 포인트)
        int winX = (int) (w * 0.89);
        int winY = (int) (h * 0.14);
        int winW = (int) (w * 0.11);
        int winH = (int) (h * 0.30);
        g2.setColor(new Color(246, 222, 166));
        g2.fillRect(winX, winY, winW, winH);
        g2.setColor(new Color(120, 82, 46));
        g2.drawRect(winX, winY, winW, winH);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.14f));
        g2.setColor(new Color(255, 226, 150));
        Polygon lightBeam = new Polygon(
                new int[]{winX, w, (int) (w * 0.55), (int) (w * 0.25)},
                new int[]{winY, winY + winH, h, (int) (h * 0.55)},
                4
        );
        g2.fillPolygon(lightBeam);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

        // 6. 전면 책상 상판 (4번 손그림의 단서 1~3과 사건 로그가 놓이는 영역)
        GradientPaint deskGrad = new GradientPaint(
                0, wallBottomY, new Color(56, 33, 18),
                0, h, new Color(32, 18, 9)
        );
        g2.setPaint(deskGrad);
        g2.fillRect(0, wallBottomY, w, h - wallBottomY);

        // 책상 위 단서 종이/메모 카드 밑그림
        int[] clueX = {(int) (w * 0.17), (int) (w * 0.40), (int) (w * 0.63)};
        int clueW = (int) (w * 0.20);
        int paperY = (int) (h * 0.52);
        for (int x : clueX) {
            g2.setColor(new Color(245, 214, 178));
            g2.fillRoundRect(x - 8, paperY, clueW + 16, 86, 10, 10);
            g2.setColor(new Color(156, 114, 68));
            g2.drawRoundRect(x - 8, paperY, clueW + 16, 86, 10, 10);
        }
    }

    public Point getBadgeLocation() {
        return dayBadgeLabel.getLocation();
    }
}