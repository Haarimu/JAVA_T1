package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * 시작 화면. 두 가지 모드로 동작한다.
 *  - 최초 실행(GameSession.hasSeenIntro() == false):
 *      게임 시작하기 → 사건 브리핑 팝업 → 수사 시작하기 → "수사를 시작하시겠습니까?" (수락/거절)
 *  - 재시작(이미 사건 소개를 본 뒤):
 *      [새로운 수사] 바로 수사 시작 / [이전 사건 기록] 본 엔딩 목록 보기 / [의뢰 거절하기] 거절 엔딩
 */
public class IntroPanel extends JPanel {
    // 팝업(브리핑)에 보여줄 안내문.
    private static final String BRIEFING_TEXT =
            "[사건 배경]\n"
                    + "안개가 자주 내려앉는 오래된 항구 도시, 그 골목 안쪽에는 세월의 흔적이 쌓인 작은 골동품 가게가 있습니다.\n"
                    + "가게 주인 '에드먼드'는 최근 몇 년간 매년 10월 14일마다 정체불명의 편지를 받아왔다고 말합니다.\n"
                    + "기묘한 점은 매년 발신인 이름과 필체가 모두 다른데도, 봉투 속 문장만큼은 똑같다는 것입니다.\n\n"
                    + "  \"그 물건은 아직 그곳에 있습니까?\"\n\n"
                    + "단순한 장난이라기엔 너무나 규칙적이었던 편지의 행방.\n"
                    + "그리고 올해, 어째서인지 네 번째 편지는 도착하지 않았습니다.\n"
                    + "결국 이 기묘한 편지들의 정체에 의문을 품은 에드먼드는 탐정인 당신에게 사건을 의뢰했습니다.\n\n"
                    + "------------------------------------------------------------\n"
                    + "[수사 진행 안내]\n"
                    + "1. 현장 조사 (1~4일차): 메인 화면에서 단서 항목을 클릭해 편지와 기록을 살펴보세요.\n"
                    + "2. 단서 수집: 문서 속 핵심 구절에 마우스를 올리면 밑줄이 생깁니다. 클릭해서 증거와 키워드를 모으세요.\n"
                    + "3. 추리 보드: 모은 키워드를 조합해 사건의 숨은 연결고리를 밝혀내세요.\n"
                    + "4. 최종 추리: 4일차 수사를 마친 뒤 네 가지 질문에 답해 진실에 도달하세요.";

    private final GameFrame gameFrame;

    // 최초 실행용 버튼
    private final JButton btnIntro = new JButton("게임 시작하기");      // 1단계: 브리핑 팝업을 띄움
    private final JButton btnStart = new JButton("수사 시작하기 →");    // 2단계: 팝업을 닫은 뒤에만 보임
    // 재시작용 버튼
    private final JButton btnNew = new JButton("새로운 수사");
    private final JButton btnRecords = new JButton("이전 사건 기록");
    private final JButton btnRefuse = new JButton("의뢰 거절하기");     // 재시작 후에도 거절 엔딩을 볼 수 있게
    private final JButton btnBack = new JButton("돌아가기");           // 기록 화면에서 메뉴로

    private final JPanel collectionPanel;
    private Image backgroundImage;

    public IntroPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));

        ImageIcon icon = new ImageIcon("resources/intro_bg.png");
        if (icon.getIconWidth() > 0) {
            this.backgroundImage = icon.getImage();
        }

        JLabel titleLabel = new JLabel("사건 파일 #01 — 네 번째 편지는 도착하지 않았다", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 22));
        titleLabel.setForeground(new Color(248, 232, 198));

        JLabel subTitleLabel = new JLabel("항구 도시 골목의 오래된 골동품 가게에서 온 의뢰", SwingConstants.CENTER);
        subTitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subTitleLabel.setForeground(new Color(214, 192, 152));

        JPanel header = new JPanel(new BorderLayout(4, 6));
        header.setOpaque(false);
        header.add(titleLabel, BorderLayout.NORTH);
        header.add(subTitleLabel, BorderLayout.SOUTH);

        JLabel quote = new JLabel("\"그 물건은 아직 그곳에 있습니까?\"", SwingConstants.CENTER);
        quote.setFont(new Font("Serif", Font.ITALIC, 24));
        quote.setForeground(new Color(238, 220, 180));

        // 본 엔딩 목록은 '이전 사건 기록'을 눌렀을 때만 보인다.
        collectionPanel = createCollectionPanel();

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(quote, BorderLayout.CENTER);
        center.add(collectionPanel, BorderLayout.SOUTH);

        for (JButton b : new JButton[]{btnIntro, btnStart, btnNew, btnRecords, btnRefuse, btnBack}) {
            styleMainButton(b);
        }

        // FlowLayout은 보이지 않는 버튼은 자리를 차지하지 않아서, 모드에 맞는 버튼만 보인다.
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        bottom.setOpaque(false);
        bottom.add(btnIntro);
        bottom.add(btnStart);
        bottom.add(btnNew);
        bottom.add(btnRecords);
        bottom.add(btnRefuse);
        bottom.add(btnBack);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // 최초 실행인지, 재시작인지에 따라 처음 보이는 버튼이 다르다.
        boolean returning = GameSession.hasSeenIntro();
        btnIntro.setVisible(!returning);
        btnStart.setVisible(false);
        btnNew.setVisible(returning);
        btnRecords.setVisible(returning);
        btnRefuse.setVisible(returning);
        btnBack.setVisible(false);
        collectionPanel.setVisible(false);

        bindEvents(bottom);
    }

    private void bindEvents(JPanel bottom) {
        // ── 최초 실행 흐름 ──
        btnIntro.addActionListener(e -> {
            BriefingDialog.show(this, BRIEFING_TEXT);   // 확인 버튼을 누를 때까지 여기서 멈춤
            GameSession.markIntroSeen();                // 사건 소개를 읽었음을 기억
            btnIntro.setVisible(false);
            btnStart.setVisible(true);
            refresh(bottom);
        });

        btnStart.addActionListener(e -> {
            Object[] opts = {"예", "아니오"};
            int choice = JOptionPane.showOptionDialog(
                    this, "수사를 시작하시겠습니까?", "의뢰 수락",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, opts, opts[0]);

            if (choice == 0) {                       // 예
                gameFrame.appendLog("의뢰서를 확인하고 1일차 현장 수사를 시작합니다.");
                gameFrame.showCard(GameFrame.CARD_ROOM);
            } else if (choice == 1) {                // 아니오
                gameFrame.showRefusalEnding();
            }
            // choice == -1 (창을 X로 닫음)은 아무것도 안 함
        });

        // ── 재시작 흐름 ──
        btnNew.addActionListener(e -> {
            gameFrame.appendLog("새로운 수사를 시작합니다.");
            gameFrame.showCard(GameFrame.CARD_ROOM);     // 사건 소개/수락 확인 없이 바로 수사
        });

        btnRefuse.addActionListener(e -> gameFrame.showRefusalEnding());   // 확인창 없이 바로 거절 엔딩

        btnRecords.addActionListener(e -> {
            btnNew.setVisible(false);
            btnRecords.setVisible(false);
            btnRefuse.setVisible(false);
            btnBack.setVisible(true);
            collectionPanel.setVisible(true);
            refresh(bottom);
        });

        btnBack.addActionListener(e -> {
            btnBack.setVisible(false);
            collectionPanel.setVisible(false);
            btnNew.setVisible(true);
            btnRecords.setVisible(true);
            btnRefuse.setVisible(true);
            refresh(bottom);
        });
    }

    private void refresh(JPanel bottom) {
        bottom.revalidate();
        bottom.repaint();
        revalidate();
        repaint();
    }

    /** 지금까지 본 엔딩 목록. 본 엔딩은 눌러서 다시 볼 수 있고, 못 본 엔딩은 ???로 가린다. */
    private JPanel createCollectionPanel() {
        JPanel list = new JPanel(new GridLayout(0, 1, 0, 2));
        list.setOpaque(false);
        list.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));

        for (Map.Entry<String, String> entry : EndingCollection.titles().entrySet()) {
            final String endingId = entry.getKey();

            if (EndingCollection.isUnlocked(endingId)) {
                JButton row = new JButton("✔  " + entry.getValue() + "   (클릭하면 다시 보기)");
                row.setHorizontalAlignment(SwingConstants.LEFT);
                row.setContentAreaFilled(false);
                row.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
                row.setMargin(new java.awt.Insets(0, 0, 0, 0));
                row.setFocusPainted(false);
                row.setFont(new Font("SansSerif", Font.BOLD, 13));
                row.setForeground(new Color(255, 232, 178));
                row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                row.addActionListener(e -> gameFrame.showSavedEnding(endingId));
                list.add(row);
            } else {
                JLabel row = new JLabel("?  ??? (아직 보지 못한 엔딩)");
                row.setFont(new Font("SansSerif", Font.PLAIN, 13));
                row.setForeground(new Color(150, 135, 108));
                row.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
                list.add(row);
            }
        }

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(176, 132, 72), 1),
                "수집한 엔딩 (" + EndingCollection.unlockedCount() + " / " + EndingCollection.total() + ")",
                0, 0,
                new Font("SansSerif", Font.BOLD, 12),
                new Color(238, 208, 152)));
        panel.add(list, BorderLayout.CENTER);
        return panel;
    }

    private void styleMainButton(JButton btn) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
        btn.setBackground(new Color(246, 228, 192));
        btn.setForeground(new Color(42, 25, 13));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(196, 148, 72), 2),
                BorderFactory.createEmptyBorder(8, 24, 8, 24)
        ));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int w = getWidth();
        int h = getHeight();

        if (backgroundImage != null) {
            g2.drawImage(backgroundImage, 0, 0, w, h, this);
            g2.setColor(new Color(16, 10, 6, 145));
            g2.fillRect(0, 0, w, h);
        } else {
            g2.setColor(new Color(34, 22, 14));
            g2.fillRect(0, 0, w, h);
        }

        g2.dispose();
    }
}