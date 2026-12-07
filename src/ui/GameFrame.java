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
        } else if (CARD_THREE_LETTERS.equals(cardName)) {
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
        int[] answers = {1, 2, 0, 3}; // Q1: B(1), Q2: C(2), Q3: A(0), Q4: D(3)
        int correctCount = 0;
        for (int i = 0; i < answers.length && i < selectedIndices.size(); i++) {
            if (selectedIndices.get(i) == answers[i]) {
                correctCount++;
            }
        }

        int q3Choice = selectedIndices.size() > 2 ? selectedIndices.get(2) : -1;
        int truthScore = correctCount * 10;
        int totalScore = board.getInvestigationScore() + truthScore;
        updateStatus(currentDay, 4, totalScore);

        boolean hasCoreCluesAndCombos = hasRequiredCluesAndCombos();
        boolean isTrueEnding = (q3Choice != 1)
                && (totalScore >= 85)
                && (correctCount == 4)
                && hasCoreCluesAndCombos;

        boolean isNormalEnding = (q3Choice != 1)
                && !isTrueEnding
                && (totalScore >= 60)
                && (q3Choice == 0)
                && (correctCount >= 2);

        String title;
        String body;
        String caption = null;
        boolean showTrueImage = false;
        String endingId;

        if (q3Choice == 1) {
            title = "배드 엔딩 — 잘못된 범인";
            endingId = EndingCollection.BAD_WRONG;
            body = String.format(
                    "최종 추리 %d / 4 정답 (추리 +%d점, 총점 %d점)\n\n"
                            + "탐정: \"당신은 보물을 가로채려 했군요.\"\n"
                            + "에드먼드: \"보물을 기대한 건 맞습니다만, 그게 범죄라는 증거가 있습니까?\"\n"
                            + "단정에 불쾌감을 느낀 에드먼드가 의뢰를 철회하며 사진은 공개되지 않은 채 수사가 끝났습니다.",
                    correctCount, truthScore, totalScore
            );
        } else if (isTrueEnding) {
            title = "진엔딩 — 최고의 보물";
            endingId = EndingCollection.TRUE_END;
            body = String.format(
                    "최종 추리 %d / 4 정답 (추리 +%d점, 총점 %d점)\n\n"
                            + "엘리너의 정체와 사진이 지닌 진짜 의미, 그리고 이어져 온 약속의 끝까지 모두 밝혀냈습니다. "
                            + "오래전 극장의 무대 뒤에서 이어져 온 마음들이 마침내 제자리를 찾았습니다.",
                    correctCount, truthScore, totalScore
            );
            caption = "마지막 공연 <새가 떠난 자리> — 세 발신인, 전 주인, 그리고 엘리너가 함께한 단체사진";
            showTrueImage = true;
        } else if (isNormalEnding) {
            title = "노멀 엔딩 — 다섯 통의 편지";
            endingId = EndingCollection.NORMAL_END;
            body = String.format(
                    "최종 추리 %d / 4 정답 (추리 +%d점, 총점 %d점)\n\n"
                            + "에드먼드: \"적어도 편지가 왜 왔는지는 알게 됐군요.\"\n"
                            + "은폐의 동기와 편지가 이어져 온 큰 줄기는 밝혀졌지만, 새장은 진열대에 남고 사진의 의미까지는 온전히 닿지 못했습니다.",
                    correctCount, truthScore, totalScore
            );
        } else {
            title = "배드 엔딩 — 미완의 의뢰";
            endingId = EndingCollection.BAD_INCOMPLETE;
            body = String.format(
                    "최종 추리 %d / 4 정답 (추리 +%d점, 총점 %d점)\n\n"
                            + "아직 결론을 내릴 만큼의 증거와 추리가 충분하지 않습니다. "
                            + "단서와 키워드 조합을 다시 살펴보며 사건의 연결고리를 확인해 보세요.",
                    correctCount, truthScore, totalScore
            );
        }

        EndingCollection.unlock(endingId, body, showTrueImage);   // 제목·본문까지 저장 → 나중에 다시 볼 수 있음
        endingPanel.setRetryAvailable(true);    // 일반 엔딩에서는 '다시추리' 버튼 표시
        endingPanel.showEnding(title, body, showTrueImage, caption);
        appendLog("최종 추리 제출 완료: " + correctCount + "/4 정답, 총점 " + totalScore + "점 → " + title);
        showCard(CARD_ENDING);
    }

    /** 시작 화면에서 '수사를 시작하시겠습니까?'에 '아니오'를 골랐을 때의 엔딩 */
    public void showRefusalEnding() {
        String body = "의뢰인: \"…그렇습니까. \n 하긴, 모든 미스터리가 반드시 해답을 얻어야 하는 것은 아니겠지요. \n 그렇다면 이 사건은 영영 미궁 속에 남겨두도록 하겠습니다. \"\n\n"
                + "음... 당신은 매정한 탐정이군요.\n\n"
                + "— THE END. 무관심한 목격자 —";
        EndingCollection.unlock(EndingCollection.REFUSED, body, false);
        endingPanel.setRetryAvailable(false);   // 수사를 안 했으니 '다시추리'는 숨김
        endingPanel.showEnding(EndingCollection.titleOf(EndingCollection.REFUSED), body, false, null);
        appendLog("진실은 누군가 밝혀주기를 기다렸으나, 당신은 그 부름에 응답하지 않았습니다.");
        showCard(CARD_ENDING);
    }

    /** 시작 화면의 수집 목록에서 이미 본 엔딩을 눌렀을 때: 저장해 둔 내용을 엔딩 화면에 다시 띄운다. */
    public void showSavedEnding(String endingId) {
        EndingCollection.Record record = EndingCollection.get(endingId);
        if (record == null) {
            return;   // 아직 못 본 엔딩
        }
        endingPanel.setRetryAvailable(false);   // 다시 보기에서는 '다시추리' 숨김
        endingPanel.showEnding(record.title, record.body, record.trueEnding, null);
        showCard(CARD_ENDING);
    }

    /** 엔딩 화면의 '메인 화면으로': 게임을 처음 상태로 되돌리기 위해 새 창을 띄우고 현재 창을 닫는다. */
    public void restartToTitle() {
        GameFrame next = new GameFrame();   // 새 GameFrame = 모든 패널/점수/일차가 초기화된 새 게임
        next.setVisible(true);
        dispose();
    }

    private boolean hasRequiredCluesAndCombos() {
        for (int id = 8; id <= 14; id++) {
            if (!board.hasEvidence(id)) {
                return false;
            }
        }
        return board.hasSolved("C05")
                && board.hasSolved("C07")
                && board.hasSolved("C08");
    }


}