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

public class GameFrame extends JFrame {
    public static final String CARD_DAY = "DAY";
    public static final String CARD_BOARD = "BOARD";
    public static final String CARD_TRUTH = "TRUTH";
    public static final String CARD_ENDING = "ENDING";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final DayPanel dayPanel = new DayPanel(this);
    private final BoardPanel boardPanel = new BoardPanel(this);
    private final TruthPanel truthPanel = new TruthPanel(this);
    private final EndingPanel endingPanel = new EndingPanel(this);
    private final logic.InvestigationBoard board = new logic.InvestigationBoard(30);

    private final JLabel statusLabel = new JLabel("DAY 1 / 4  |  점수: 0점", SwingConstants.LEFT);
    private final JTextArea logArea = new JTextArea(6, 50);

    public GameFrame() {
        setTitle("네 번째 편지는 도착하지 않았다");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        boardPanel.setBoard(board);

        add(createTopBar(), BorderLayout.NORTH);
        add(createCenterCards(), BorderLayout.CENTER);
        add(createBottomLogPanel(), BorderLayout.SOUTH);

        showCard(CARD_DAY);
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        top.add(statusLabel, BorderLayout.WEST);

        JPanel navButtons = new JPanel();
        JButton btnDay = new JButton("조사");
        JButton btnBoard = new JButton("추리 보드");
        JButton btnTruth = new JButton("최종 추리");
        JButton btnEnding = new JButton("엔딩");

        btnDay.addActionListener(e -> showCard(CARD_DAY));
        btnBoard.addActionListener(e -> showCard(CARD_BOARD));
        btnTruth.addActionListener(e -> showCard(CARD_TRUTH));
        btnEnding.addActionListener(e -> showCard(CARD_ENDING));

        navButtons.add(btnDay);
        navButtons.add(btnBoard);
        navButtons.add(btnTruth);
        navButtons.add(btnEnding);

        top.add(navButtons, BorderLayout.EAST);
        return top;
    }

    private JPanel createCenterCards() {
        cardPanel.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        cardPanel.add(dayPanel, CARD_DAY);
        cardPanel.add(boardPanel, CARD_BOARD);
        cardPanel.add(truthPanel, CARD_TRUTH);
        cardPanel.add(endingPanel, CARD_ENDING);

        return cardPanel;
    }

    private JPanel createPlaceholderPanel(String text) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("화면 영역"));
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.PLAIN, 15));
        panel.add(label, BorderLayout.CENTER);
        return panel;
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
        cardLayout.show(cardPanel, cardName);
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
    public logic.InvestigationBoard getBoard() {
        return board;
    }

    public void refreshAllAfterAction(int currentDay) {
        updateStatus(currentDay, 4, board.getInvestigationScore());
        boardPanel.refreshFromBoard();
    }
}