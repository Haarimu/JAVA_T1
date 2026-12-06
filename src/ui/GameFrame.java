package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import logic.InvestigationBoard;

public class GameFrame extends JFrame {
    public static final String CARD_ROOM = "ROOM";
    public static final String CARD_INSPECT = "INSPECT";
    public static final String CARD_BOARD = "BOARD";
    public static final String CARD_TRUTH = "TRUTH";
    public static final String CARD_ENDING = "ENDING";
    public static final String CARD_INTRO = "INTRO";
    public static final String CARD_THREE_LETTERS = "THREE_LETTERS";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

    private final InvestigationBoard board = new InvestigationBoard(30);

    private final MainRoomPanel roomPanel = new MainRoomPanel(this);
    private final InspectPanel inspectPanel = new InspectPanel(this);
    private final BoardPanel boardPanel = new BoardPanel(this);
    private final TruthPanel truthPanel = new TruthPanel(this);
    private final EndingPanel endingPanel = new EndingPanel(this);
    private final ThreeLettersPanel threeLettersPanel = new ThreeLettersPanel(this);

    private final JLabel statusLabel = new JLabel("DAY 1 / 4  |  점수: 0점", SwingConstants.LEFT);
    private final JTextArea logArea = new JTextArea(6, 50);

    private int currentDay = 1;

    public GameFrame() {
        setTitle("네 번째 편지는 도착하지 않았다");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        //add(createTopBar(), BorderLayout.NORTH);
        add(createCenterCards(), BorderLayout.CENTER);
        add(createBottomLogPanel(), BorderLayout.SOUTH);

        boardPanel.setBoard(board);
        refreshAllAfterAction();
        showCard(CARD_INTRO);
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        top.add(statusLabel, BorderLayout.WEST);

        JPanel navButtons = new JPanel();
        JButton btnRoom = new JButton("메인");
        //JButton btnBoard = new JButton("추리 보드");
        //JButton btnTruth = new JButton("최종 추리");
        //JButton btnEnding = new JButton("엔딩");

        btnRoom.addActionListener(e -> showCard(CARD_ROOM));
        //btnBoard.addActionListener(e -> showCard(CARD_BOARD));
        //btnTruth.addActionListener(e -> showCard(CARD_TRUTH));
        //btnEnding.addActionListener(e -> showCard(CARD_ENDING));

        navButtons.add(btnRoom);
        //navButtons.add(btnBoard);
        //navButtons.add(btnTruth);
        //navButtons.add(btnEnding);

        top.add(navButtons, BorderLayout.EAST);
        return top;
    }


    private JPanel createCenterCards() {
        cardPanel.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        cardPanel.add(roomPanel, CARD_ROOM);
        cardPanel.add(inspectPanel, CARD_INSPECT);
        cardPanel.add(boardPanel, CARD_BOARD);
        cardPanel.add(truthPanel, CARD_TRUTH);
        cardPanel.add(endingPanel, CARD_ENDING);
        cardPanel.add(threeLettersPanel, CARD_THREE_LETTERS);
        cardPanel.add(new IntroPanel(this), CARD_INTRO);
        return cardPanel;
    }

    public void openInspect(String clueLabel, int day) {
        if (clueLabel != null && clueLabel.startsWith("E01 - 편지 세 통")) {
            threeLettersPanel.setCurrentDay(day);
            showCard(CARD_THREE_LETTERS);
            return;
        }
        inspectPanel.openItem(clueLabel, day);
        showCard(CARD_INSPECT);
    }

    public String getLogText() {
        if (logArea != null) { // 실제 로그 JTextArea 필드명으로 맞춰주세요.
            return logArea.getText();
        }
        return "";
    }

    private JPanel createBottomLogPanel() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createTitledBorder("사건 로그"));
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        bottom.add(new JScrollPane(logArea), BorderLayout.CENTER);
        return bottom;
    }

    public void showCard(String cardName) {
        if (CARD_ROOM.equals(cardName)) {
            roomPanel.refreshRoom();
        } else if (CARD_BOARD.equals(cardName)) {
            boardPanel.refreshFromBoard();
        }
        else if (CARD_THREE_LETTERS.equals(cardName)) {
            threeLettersPanel.setCurrentDay(currentDay);
        }

        cardLayout.show(cardPanel, cardName);
        cardPanel.revalidate();
        cardPanel.repaint();
        repaint();
    }
    public void openDayInvestigation(String itemLabel) {
        inspectPanel.openItem(itemLabel, currentDay);
        showCard(CARD_INSPECT);
        appendLog(currentDay + "일차 단서 화면 진입: " + itemLabel);
    }

    public InvestigationBoard getBoard() {
        return board;
    }

    public int getCurrentDay() {
        return currentDay;
    }

    public void setCurrentDay(int currentDay) {
        this.currentDay = currentDay;
    }

    public void refreshAllAfterAction() {
        updateStatus(currentDay, 4, board.getInvestigationScore());
        boardPanel.refreshFromBoard();
    }

    public void updateStatus(int day, int totalDays, int score) {
        statusLabel.setText(String.format("DAY %d / %d  |  점수: %d점", day, totalDays, score));
    }

    public void appendLog(String message) {
        if (logArea.getText().isEmpty()) {
            logArea.setText(message);
        } else {
            logArea.append("\n" + message);
        }
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public void retryFinalTruth() {
        truthPanel.resetForNewGame();
        updateStatus(currentDay, 4, board.getInvestigationScore());
        appendLog("최종 추리 답안을 초기화하고 다시 추리 화면으로 돌아갑니다.");
        showCard(CARD_ROOM);
    }
    public void submitFinalTruth(java.util.List<Integer> selectedIndices) {
        int[] answers = {1, 2, 0, 3}; // Q1: B, Q2: C, Q3: A, Q4: D
        int correctCount = 0;
        for (int i = 0; i < answers.length && i < selectedIndices.size(); i++) {
            if (selectedIndices.get(i) == answers[i]) {
                correctCount++;
            }
        }

        int truthScore = correctCount * 10;
        int totalScore = board.getInvestigationScore() + truthScore;
        updateStatus(currentDay, 4, totalScore);

        boolean isTrueEnding = (correctCount == 4 && totalScore >= 30);
        boolean isGoodEnding = (correctCount >= 3);

        String title;
        String body;
        String caption = null;

        if (isTrueEnding) {
            title = "진엔딩 — 도착하지 못한 마지막 편지";
            body = String.format(
                    "최종 추리 %d / 4 정답 (추리 +%d점, 총점 %d점)\n\n"
                            + "편지 뒤에 숨겨진 시간과 약속의 의미를 온전히 밝혀냈습니다. "
                            + "오래전 극장의 무대 뒤에서 이어져 온 마음들이 마침내 제자리를 찾았습니다.",
                    correctCount, truthScore, totalScore
            );
            caption = "마지막 공연 <새가 떠난 자리> — 세 발신인, 전 주인, 그리고 엘리너가 함께한 단체사진";
        } else if (isGoodEnding) {
            title = "노멀 엔딩 — 실마리 너머의 여운";
            body = String.format(
                    "최종 추리 %d / 4 정답 (추리 +%d점, 총점 %d점)\n\n"
                            + "사건의 큰 윤곽은 드러났지만, 아직 완전히 이어지지 못한 작은 조각들이 남아 있습니다.",
                    correctCount, truthScore, totalScore
            );
        } else {
            title = "배드 엔딩 — 풀리지 않은 매듭";
            body = String.format(
                    "최종 추리 %d / 4 정답 (추리 +%d점, 총점 %d점)\n\n"
                            + "단서들의 의미를 놓친 채 수사가 마무리되었습니다. 다른 조합과 단서를 다시 살펴보세요.",
                    correctCount, truthScore, totalScore
            );
        }

        endingPanel.showEnding(title, body, isTrueEnding, caption);
        appendLog("최종 추리 제출 완료: " + correctCount + "/4 정답, 총점 " + totalScore + "점 → " + title);
        showCard(CARD_ENDING);
    }
}