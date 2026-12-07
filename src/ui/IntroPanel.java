package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

public class IntroPanel extends JPanel {
    // 팝업(브리핑)에 보여줄 안내문. 기존 시작 화면에 있던 내용 그대로.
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
    private final JButton btnIntro = new JButton("게임 시작하기");      // 1단계: 브리핑 팝업을 띄움
    private final JButton btnStart = new JButton("수사 시작하기 →");    // 2단계: 팝업을 닫은 뒤에만 보임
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

        // 안내문이 팝업으로 빠진 자리: 분위기용 문구 (필요 없으면 이 라벨과 add(quote...)를 지우면 됨)
        JLabel quote = new JLabel("\"그 물건은 아직 그곳에 있습니까?\"", SwingConstants.CENTER);
        quote.setFont(new Font("Serif", Font.ITALIC, 24));
        quote.setForeground(new Color(238, 220, 180));

        styleMainButton(btnIntro);
        styleMainButton(btnStart);
        btnStart.setVisible(false);   // 브리핑을 읽기 전에는 숨김

        // FlowLayout은 보이지 않는 버튼은 자리를 차지하지 않아서, 두 버튼이 같은 자리에 번갈아 나온다.
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        bottom.setOpaque(false);
        bottom.add(btnIntro);
        bottom.add(btnStart);

        add(header, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(quote, BorderLayout.CENTER);
        center.add(createCollectionPanel(), BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnIntro.addActionListener(e -> {
            BriefingDialog.show(this, BRIEFING_TEXT);   // 확인 버튼을 누를 때까지 여기서 멈춤
            btnIntro.setVisible(false);
            btnStart.setVisible(true);
            bottom.revalidate();
            bottom.repaint();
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
    }

    /** 지금까지 본 엔딩 목록. 못 본 엔딩은 ???로 가린다. */
    private JPanel createCollectionPanel() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : EndingCollection.titles().entrySet()) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            if (EndingCollection.isUnlocked(entry.getKey())) {
                sb.append("✔  ").append(entry.getValue());
            } else {
                sb.append("? (아직 수집하지 못한 엔딩)");
            }
        }

        JTextArea list = new JTextArea(sb.toString());
        list.setEditable(false);
        list.setFocusable(false);
        list.setOpaque(false);
        list.setFont(new Font("SansSerif", Font.PLAIN, 13));
        list.setForeground(new Color(238, 220, 180));
        list.setMargin(new Insets(6, 14, 6, 14));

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