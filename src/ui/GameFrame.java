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

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

    private final InvestigationBoard board = new InvestigationBoard(30);

    private final MainRoomPanel roomPanel = new MainRoomPanel(this);
    private final InspectPanel inspectPanel = new InspectPanel(this);
    private final BoardPanel boardPanel = new BoardPanel(this);
    private final TruthPanel truthPanel = new TruthPanel(this);
    private final EndingPanel endingPanel = new EndingPanel(this);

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

        add(createTopBar(), BorderLayout.NORTH);
        add(createCenterCards(), BorderLayout.CENTER);
        add(createBottomLogPanel(), BorderLayout.SOUTH);

        boardPanel.setBoard(board);
        refreshAllAfterAction();
        showCard(CARD_ROOM);
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        top.add(statusLabel, BorderLayout.WEST);

        JPanel navButtons = new JPanel();
        JButton btnRoom = new JButton("메인");
        JButton btnBoard = new JButton("추리 보드");
        JButton btnTruth = new JButton("최종 추리");
        JButton btnEnding = new JButton("엔딩");

        btnRoom.addActionListener(e -> showCard(CARD_ROOM));
        btnBoard.addActionListener(e -> showCard(CARD_BOARD));
        btnTruth.addActionListener(e -> showCard(CARD_TRUTH));
        btnEnding.addActionListener(e -> showCard(CARD_ENDING));

        navButtons.add(btnRoom);
        navButtons.add(btnBoard);
        navButtons.add(btnTruth);
        navButtons.add(btnEnding);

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
        return cardPanel;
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
        cardLayout.show(cardPanel, cardName);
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
}