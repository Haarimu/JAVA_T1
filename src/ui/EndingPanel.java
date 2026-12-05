package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

public class EndingPanel extends JPanel {
    private final GameFrame gameFrame;

    private final JLabel endingTitleLabel = new JLabel("엔딩 대기 중", SwingConstants.LEFT);
    private final JTextArea endingBodyArea = new JTextArea(12, 50);
    private final JPanel photoPanel = new JPanel(new BorderLayout());
    private final JLabel photoLabel = new JLabel("진엔딩 단체사진/설명 영역 (진엔딩 시 표시)", SwingConstants.CENTER);

    private final JButton btnBackToDay = new JButton("조사 화면 보기");
    private final JButton btnRestart = new JButton("처음부터 다시 하기");

    public EndingPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        photoPanel.setVisible(false);
        //bindEvents();
        showEnding("결말 판정 전", "최종 추리를 제출하면 엔딩 결과가 이곳에 표시됩니다.", false, null);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        endingTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.add(endingTitleLabel, BorderLayout.WEST);
        return header;
    }

    private JPanel createCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(8, 8));

        endingBodyArea.setEditable(false);
        endingBodyArea.setLineWrap(true);
        endingBodyArea.setWrapStyleWord(true);
        JScrollPane textScroll = new JScrollPane(endingBodyArea);
        textScroll.setBorder(BorderFactory.createTitledBorder("결말 이야기 및 점수 요약"));

        photoPanel.setBorder(BorderFactory.createTitledBorder("마지막 공연 <새가 떠난 자리> 단체사진"));
        photoPanel.add(photoLabel, BorderLayout.CENTER);

        center.add(textScroll, BorderLayout.CENTER);
        center.add(photoPanel, BorderLayout.SOUTH);
        return center;
    }

    private JPanel createBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        bottom.add(btnBackToDay);
        bottom.add(btnRestart);
        return bottom;
    }

    /*private void bindEvents() {
        btnBackToDay.addActionListener(e -> gameFrame.showCard(GameFrame.CARD_DAY));

        // TODO: 추후 엔진 초기화/재시작 메서드와 연결
        btnRestart.addActionListener(e -> {
            gameFrame.appendLog("새 수사를 시작하도록 초기화가 요청되었습니다. (엔진 연동 예정)");
            gameFrame.showCard(GameFrame.CARD_DAY);
        });
    }*/

    public void showEnding(String title, String body, boolean isTrueEnding, String photoCaption) {
        endingTitleLabel.setText(title != null ? title : "엔딩");
        endingBodyArea.setText(body != null ? body : "");
        photoPanel.setVisible(isTrueEnding);
        if (isTrueEnding) {
            photoLabel.setText(photoCaption != null && !photoCaption.isEmpty()
                    ? photoCaption
                    : "단체사진: 세 발신인, 전 가게 주인, 그리고 어린 시절의 엘리너가 함께 찍은 사진");
        }
        revalidate();
        repaint();
    }
}