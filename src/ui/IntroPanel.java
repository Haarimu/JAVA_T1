package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.*;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public class IntroPanel extends JPanel {
    private final GameFrame gameFrame;
    private final JButton btnStart = new JButton("수사 시작하기 →");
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

        JTextArea storyArea = new JTextArea();
        storyArea.setEditable(false);
        storyArea.setLineWrap(true);
        storyArea.setWrapStyleWord(true);
        storyArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        storyArea.setMargin(new java.awt.Insets(16, 20, 16, 20));
        storyArea.setOpaque(true);
        storyArea.setBackground(new Color(34, 21, 12, 220));
        storyArea.setForeground(new Color(244, 231, 204));
        storyArea.setCaretColor(new Color(244, 231, 204));
        storyArea.setText(
                "[사건 배경]\n"
                        + "안개가 자주 내려앉는 오래된 항구 도시, 그 골목 안쪽에는 세월의 흔적이 쌓인 작은 골동품 가게가 있습니다.\n"
                        + "가게 주인 '에드먼드'는 최근 몇 년간 매년 10월 14일마다 정체불명의 편지를 받아왔다고 말합니다.\n"
                        + "기묘한 점은 매년 발신인 이름과 필체가 모두 다른데도, 봉투 속 문장만큼은 똑같다는 것입니다.\n\n"
                        + "  \"그 물건은 아직 그곳에 있습니까?\"\n\n"
                        + "단순한 장난이라기엔 너무나 규칙적이었던 편지의 행방.\n"
                        + "그리고 올해, 어째서인지 네 번째 편지는 도착하지 않았습니다.\n"
                        + "결국 이 기묘한 편지들의 정체에 의문을 품은 에드먼드는 탐정인 당신에게 사건을 의뢰했습니다.\n "
                        + "------------------------------------------------------------\n"
                        + "[수사 진행 안내]\n"
                        + "1. 현장 조사 (1~4일차): 메인 화면에서 단서 항목을 클릭해 편지와 기록을 살펴보세요.\n"
                        + "2. 단서 수집: 문서 속 핵심 구절에 마우스를 올리면 밑줄이 생깁니다. 클릭해서 증거와 키워드를 모으세요.\n"
                        + "3. 추리 보드: 모은 키워드를 조합해 사건의 숨은 연결고리를 밝혀내세요.\n"
                        + "4. 최종 추리: 4일차 수사를 마친 뒤 네 가지 질문에 답해 진실에 도달하세요."
        );

        JScrollPane scrollPane = new JScrollPane(storyArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(176, 132, 72), 1),
                "사건 의뢰서 및 수사 가이드",
                0,
                0,
                new Font("SansSerif", Font.BOLD, 12),
                new Color(238, 208, 152)
        ));

        btnStart.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnStart.setBackground(new Color(246, 228, 192));
        btnStart.setForeground(new Color(42, 25, 13));
        btnStart.setFocusPainted(false);
        btnStart.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(196, 148, 72), 2),
                BorderFactory.createEmptyBorder(8, 24, 8, 24)
        ));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        bottom.setOpaque(false);
        bottom.add(btnStart);

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnStart.addActionListener(e -> {
            gameFrame.appendLog("의뢰서를 확인하고 1일차 현장 수사를 시작합니다.");
            gameFrame.showCard(GameFrame.CARD_ROOM);
        });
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