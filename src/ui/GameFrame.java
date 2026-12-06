package ui;

import java.awt.*;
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

    public static class InspectedClueRecord {
        public final String code;
        public final String itemLabel;
        public final int day;
        public final String fullText;
        public final java.util.Set<String> collectedPhrases = new java.util.LinkedHashSet<>();

        public InspectedClueRecord(String code, String itemLabel, int day, String fullText) {
            this.code = code;
            this.itemLabel = itemLabel;
            this.day = day;
            this.fullText = fullText;
        }
    }

    private final java.util.List<InspectedClueRecord> inspectedClueHistory = new java.util.ArrayList<>();

    public void recordInspectedClue(String code, String itemLabel, int day, String fullText) {
        InspectedClueRecord existing = null;
        for (InspectedClueRecord r : inspectedClueHistory) {
            if ((code != null && !code.isBlank() && code.equals(r.code))
                    || (itemLabel != null && itemLabel.equals(r.itemLabel))) {
                existing = r;
                break;
            }
        }
        if (existing != null) {
            inspectedClueHistory.remove(existing);
        }
        InspectedClueRecord updated = new InspectedClueRecord(code, itemLabel, day, fullText);
        if (existing != null) {
            updated.collectedPhrases.addAll(existing.collectedPhrases);
        }
        inspectedClueHistory.add(updated);
    }

    public void recordCollectedPhrase(String code, String phrase) {
        if (code == null || code.isBlank() || phrase == null || phrase.isBlank()) {
            return;
        }
        for (InspectedClueRecord r : inspectedClueHistory) {
            if (code.equals(r.code)) {
                r.collectedPhrases.add(phrase);
            }
        }
    }

    public void openClueNotebookDialog() {
        javax.swing.JDialog dialog = new javax.swing.JDialog(this, "탐정 수첩 — 확인한 단서", true);
        dialog.setSize(780, 500);
        dialog.setLocationRelativeTo(this);

        javax.swing.ImageIcon bgIcon = new javax.swing.ImageIcon("resources/memo.png");
        java.awt.Image notebookBg = bgIcon.getIconWidth() > 0 ? bgIcon.getImage() : null;

        JPanel root = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                        java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                int w = getWidth();
                int h = getHeight();
                if (notebookBg != null) {
                    g2.drawImage(notebookBg, 0, 0, w, h, this);
                    g2.setColor(new java.awt.Color(16, 10, 6, 205));
                    g2.fillRect(0, 0, w, h);
                } else {
                    g2.setColor(new java.awt.Color(34, 22, 14));
                    g2.fillRect(0, 0, w, h);
                }
                g2.dispose();
            }
        };
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        javax.swing.DefaultListModel<InspectedClueRecord> listModel = new javax.swing.DefaultListModel<>();
        for (InspectedClueRecord rec : inspectedClueHistory) {
            listModel.addElement(rec);
        }

        javax.swing.JList<InspectedClueRecord> clueList = new javax.swing.JList<>(listModel);
        clueList.setBackground(new java.awt.Color(246, 232, 202));
        clueList.setForeground(new java.awt.Color(42, 26, 14));
        clueList.setSelectionBackground(new java.awt.Color(224, 174, 82));
        clueList.setSelectionForeground(new java.awt.Color(28, 17, 10));
        clueList.setFont(new Font("SansSerif", Font.BOLD, 13));
        clueList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
            String mark = value.collectedPhrases.isEmpty() ? "" : " ★";
            JLabel lbl = new JLabel("  [" + value.day + "일차] " + value.itemLabel + mark);
            lbl.setOpaque(true);
            lbl.setFont(new Font("SansSerif", isSelected ? Font.BOLD : Font.PLAIN, 13));
            lbl.setBackground(isSelected ? new java.awt.Color(224, 174, 82) : new java.awt.Color(246, 232, 202));
            lbl.setForeground(new java.awt.Color(42, 26, 14));
            lbl.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            return lbl;
        });

        javax.swing.JTextPane detailPane = new javax.swing.JTextPane();
        detailPane.setEditable(false);
        detailPane.setFont(new Font("SansSerif", Font.PLAIN, 14));
        detailPane.setMargin(new java.awt.Insets(14, 16, 14, 16));
        detailPane.setOpaque(false);
        detailPane.setBackground(new java.awt.Color(0, 0, 0, 0));

        javax.swing.JViewport detailViewport = new javax.swing.JViewport() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setColor(new java.awt.Color(255, 252, 245, 205));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        detailViewport.setOpaque(false);
        detailViewport.setView(detailPane);

        java.lang.Runnable renderSelected = () -> {
            InspectedClueRecord selected = clueList.getSelectedValue();
            if (selected == null) {
                detailPane.setText("아직 확인한 단서가 없습니다.\n현장에서 단서를 조사해 보세요.");
                return;
            }
            String displayText = "<" + selected.itemLabel + ">\n\n" + selected.fullText;
            detailPane.setText(displayText);

            javax.swing.text.StyledDocument doc = detailPane.getStyledDocument();
            detailPane.getHighlighter().removeAllHighlights();

            javax.swing.text.SimpleAttributeSet baseAttr = new javax.swing.text.SimpleAttributeSet();
            javax.swing.text.StyleConstants.setForeground(baseAttr, new java.awt.Color(28, 18, 10));
            javax.swing.text.StyleConstants.setUnderline(baseAttr, false);
            javax.swing.text.StyleConstants.setBold(baseAttr, false);
            doc.setCharacterAttributes(0, doc.getLength(), baseAttr, true);

            javax.swing.text.SimpleAttributeSet highlightAttr = new javax.swing.text.SimpleAttributeSet();
            javax.swing.text.StyleConstants.setBackground(highlightAttr, new java.awt.Color(214, 238, 212));
            javax.swing.text.StyleConstants.setForeground(highlightAttr, new java.awt.Color(24, 58, 28));
            javax.swing.text.StyleConstants.setBold(highlightAttr, true);
            javax.swing.text.StyleConstants.setUnderline(highlightAttr, true);

            for (String phrase : selected.collectedPhrases) {
                if (phrase == null || phrase.isEmpty()) {
                    continue;
                }
                int from = 0;
                while (from < displayText.length()) {
                    int idx = displayText.indexOf(phrase, from);
                    if (idx == -1) {
                        break;
                    }
                    doc.setCharacterAttributes(idx, phrase.length(), highlightAttr, false);
                    from = idx + phrase.length();
                }
            }
            detailPane.setCaretPosition(0);
            detailViewport.repaint();
        };

        clueList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                renderSelected.run();
            }
        });

        if (!listModel.isEmpty()) {
            clueList.setSelectedIndex(0);
        } else {
            renderSelected.run();
        }

        JScrollPane leftScroll = new JScrollPane(clueList);
        leftScroll.setPreferredSize(new java.awt.Dimension(250, 0));
        leftScroll.setBorder(BorderFactory.createLineBorder(new java.awt.Color(178, 132, 68), 1));

        JScrollPane rightScroll = new JScrollPane();
        rightScroll.setViewport(detailViewport);
        rightScroll.setOpaque(false);
        rightScroll.setBorder(BorderFactory.createLineBorder(new java.awt.Color(178, 132, 68), 1));

        javax.swing.JSplitPane splitPane = new javax.swing.JSplitPane(
                javax.swing.JSplitPane.HORIZONTAL_SPLIT, leftScroll, rightScroll
        );
        splitPane.setOpaque(false);
        splitPane.setDividerLocation(255);

        JButton btnClose = new JButton("닫기");
        btnClose.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnClose.setBackground(new java.awt.Color(246, 232, 202));
        btnClose.setForeground(new java.awt.Color(42, 26, 14));
        btnClose.setFocusPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setOpaque(true);
        btnClose.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(178, 132, 68), 2),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)
        ));
        btnClose.addActionListener(e -> dialog.dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(btnClose);

        root.add(splitPane, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.setVisible(true);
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