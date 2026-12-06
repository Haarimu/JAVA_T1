package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

public class IntroPanel extends JPanel {
    private final GameFrame gameFrame;
    private final JButton btnStart = new JButton("수사 시작하기 →");

    public IntroPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JLabel titleLabel = new JLabel("사건 파일 #01 — 네 번째 편지는 도착하지 않았다", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel subTitleLabel = new JLabel("항구 도시 골목의 오래된 골동품 가게에서 온 의뢰", SwingConstants.CENTER);
        subTitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subTitleLabel.setForeground(new Color(90, 90, 90));

        JPanel header = new JPanel(new BorderLayout(4, 6));
        header.add(titleLabel, BorderLayout.NORTH);
        header.add(subTitleLabel, BorderLayout.SOUTH);

        JTextArea storyArea = new JTextArea();
        storyArea.setEditable(false);
        storyArea.setLineWrap(true);
        storyArea.setWrapStyleWord(true);
        storyArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        storyArea.setMargin(new java.awt.Insets(14, 16, 14, 16));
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
        scrollPane.setBorder(BorderFactory.createTitledBorder("사건 의뢰서 및 수사 가이드"));

        btnStart.setFont(new Font("SansSerif", Font.BOLD, 14));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        bottom.add(btnStart);

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnStart.addActionListener(e -> {
            gameFrame.appendLog("의뢰서를 확인하고 1일차 현장 수사를 시작합니다.");
            gameFrame.showCard(GameFrame.CARD_ROOM);
        });
    }
}