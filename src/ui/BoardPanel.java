package ui;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.ImageIcon;
import javax.swing.border.TitledBorder;
import javax.swing.JOptionPane;
import logic.InvestigationBoard;

public class BoardPanel extends JPanel {

    private static final Map<String, String> KEYWORD_LABELS = new LinkedHashMap<>();
    static {
        KEYWORD_LABELS.put("K01", "같은 문장이 적힌 세 통의 편지");
        KEYWORD_LABELS.put("K02", "해마다 달라진 발신인 이름과 필체");
        KEYWORD_LABELS.put("K03", "편지 뒤에 보물이 있다고 믿는 에드먼드");
        KEYWORD_LABELS.put("K04", "매년 어김없이 찍힌 '10월 14일' 날짜");
        KEYWORD_LABELS.put("K05", "10월 14일마다 접수된 우체국 발송 원부");
        KEYWORD_LABELS.put("K06", "소품 담당자: \"정해진 차례대로 부쳤다\"");
        KEYWORD_LABELS.put("K07", "시계 수리공: \"그 시절을 기억하는 약속\"");
        KEYWORD_LABELS.put("K08", "전직 교사: \"서로 무사한지 확인하려 했다\"");
        KEYWORD_LABELS.put("K09", "백조좌 극장의 마지막 공연일 (10월 14일)");
        KEYWORD_LABELS.put("K10", "가게 장부에 기록된 편지는 총 5통");
        KEYWORD_LABELS.put("K11", "네 번째 편지: \"보물 지도는 없다\"");
        KEYWORD_LABELS.put("K12", "다섯 번째 편지: \"이제 약속을 마무리하자\"");
        KEYWORD_LABELS.put("K13", "폐관 당시 은제 새장을 인수한 전 주인");
        KEYWORD_LABELS.put("K14", "전 주인의 메모: \"돌아가며 편지를 띄우기로\"");
        KEYWORD_LABELS.put("K15", "은제 새장 받침대 밑면의 숨겨진 서랍 장치");
        KEYWORD_LABELS.put("K16", "새장 서랍 속 마지막 공연 단체사진");
    }

    private static final Map<String, String> RULE_LABELS = new LinkedHashMap<>();
    static {
        RULE_LABELS.put("C01","① 에드먼드가 제시한 편지들의 특이점은 무엇인가?" );
        RULE_LABELS.put("C02","② 에드먼드가 두 통의 편지를 숨겼다고 생각하는 근거는 무엇인가?" );
        RULE_LABELS.put("C03","③ 발송인들이 편지를 보낸 이유를 숨긴다고 생각하는 까닭은 무엇인가?" );
        RULE_LABELS.put("C04","④ 편지가 백조좌 극장과 관련이 있다고 생각하는 이유는 무엇인가?");
        RULE_LABELS.put("C05","⑤ 가게 장부가 말해주는 사실은?");
        RULE_LABELS.put("C06","⑥ 옛 극장의 은제 새장이 편지와 관련된다고 생각하는 이유는 무엇인가?" );
        RULE_LABELS.put("C07","⑦ 은제 새장에는 어떠한 비밀이 숨겨져 있는가?");
        RULE_LABELS.put("C08","⑧ 다섯 번째 편지와 새장 속 물건이 가리키는 진실은?" );
    }

    private static final Map<String, Integer> KEYWORD_MAX_USES = new LinkedHashMap<>();
    static {
        KEYWORD_MAX_USES.put("K01", 1);
        KEYWORD_MAX_USES.put("K02", 1);
        KEYWORD_MAX_USES.put("K03", 1);
        KEYWORD_MAX_USES.put("K04", 3);
        KEYWORD_MAX_USES.put("K05", 1);
        KEYWORD_MAX_USES.put("K06", 1);
        KEYWORD_MAX_USES.put("K07", 1);
        KEYWORD_MAX_USES.put("K08", 1);
        KEYWORD_MAX_USES.put("K09", 1);
        KEYWORD_MAX_USES.put("K10", 1);
        KEYWORD_MAX_USES.put("K11", 1);
        KEYWORD_MAX_USES.put("K12", 1);
        KEYWORD_MAX_USES.put("K13", 2);
        KEYWORD_MAX_USES.put("K14", 1);
        KEYWORD_MAX_USES.put("K15", 2);
        KEYWORD_MAX_USES.put("K16", 1);
    }
    private static final Color PAPER_BG = new Color(246, 232, 202);
    private static final Color SELECTED_BG = new Color(224, 174, 82);
    private static final Color DARK_PANEL_BG = new Color(28, 17, 10, 215);
    private static final Color INK_DARK = new Color(42, 26, 14);
    private static final Color INK_LIGHT = new Color(246, 234, 208);
    private static final Color BRASS_BORDER = new Color(178, 132, 68);

    // 키워드별 현재 사용 횟수 기록
    private final Map<String, Integer> keywordUsedCount = new HashMap<>();

    // 문제별 오답 횟수 기록
    private final Map<String, Integer> wrongAnswerCount = new HashMap<>();

    // 힌트를 이미 출력한 문제 기록
    private final Set<String> hintShown = new HashSet<>();

    private final GameFrame gameFrame;
    private InvestigationBoard board;

    private final JComboBox<String> ruleComboBox = new JComboBox<>(RULE_LABELS.values().toArray(new String[0]));
    private final JPanel keywordChipsPanel = new JPanel(new GridLayout(0, 3, 8, 8));
    private final JTextArea resultArea = new JTextArea(4, 40);
    private Image boardBgImage;

    private final JButton btnThatIsIt = new JButton("이거다!");
    private final JButton btnBackToRoom = new JButton("현장으로 돌아가기");
    private final JButton btnOpenNotebook = new JButton("수집한 단서 확인");
    private final List<String> selectedKeywordIds = new ArrayList<>();

    public BoardPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        ImageIcon icon = new ImageIcon("resources/board_bg.png");
        if (icon.getIconWidth() > 0) {
            this.boardBgImage = icon.getImage();
        }

        styleActionButton(btnThatIsIt, true);
        styleActionButton(btnBackToRoom, false);
        styleActionButton(btnOpenNotebook, false);

        add(createTopRuleSelector(), BorderLayout.NORTH);
        add(createCenterKeywordArea(), BorderLayout.CENTER);
        add(createSouthResultAndActions(), BorderLayout.SOUTH);

        bindEvents();
    }

    private JPanel createTopRuleSelector() {
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        top.setBorder(createBrassTitle("탐정 수첩 — 파헤칠 의문 선택"));

        ruleComboBox.setFont(new Font("SansSerif", Font.BOLD, 13));
        ruleComboBox.setBackground(PAPER_BG);
        ruleComboBox.setForeground(INK_DARK);
        top.add(ruleComboBox, BorderLayout.CENTER);
        return top;
    }

    private JPanel createCenterKeywordArea() {
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(createBrassTitle("정리된 단서 메모 (서로 연결되는 단서를 모두 클릭하세요)"));

        keywordChipsPanel.setOpaque(true);
        keywordChipsPanel.setBackground(DARK_PANEL_BG);
        keywordChipsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(keywordChipsPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        center.add(scrollPane, BorderLayout.CENTER);
        return center;
    }
    private TitledBorder createBrassTitle(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BRASS_BORDER, 1),
                title
        );
        border.setTitleFont(new Font("SansSerif", Font.BOLD, 12));
        border.setTitleColor(new Color(242, 212, 156));
        return border;
    }

    private void styleActionButton(JButton btn, boolean primary) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBackground(primary ? SELECTED_BG : PAPER_BG);
        btn.setForeground(INK_DARK);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? new Color(248, 224, 156) : new Color(110, 76, 42), 2),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
    }

    private JPanel createSouthResultAndActions() {
        JPanel south = new JPanel(new BorderLayout(8, 8));
        south.setOpaque(false);

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        resultArea.setOpaque(true);
        resultArea.setBackground(new Color(28, 17, 10));
        resultArea.setForeground(new Color(246, 234, 208));
        resultArea.setBackground(DARK_PANEL_BG);
        resultArea.setForeground(INK_LIGHT);
        resultArea.setCaretColor(INK_LIGHT);
        resultArea.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setOpaque(false);
        resultScroll.getViewport().setOpaque(false);
        resultScroll.setBorder(createBrassTitle("추리 검증 결과"));

        JPanel leftBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        leftBar.setOpaque(false);
        leftBar.add(btnOpenNotebook);

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        rightBar.setOpaque(false);
        rightBar.add(btnThatIsIt);
        rightBar.add(btnBackToRoom);

        JPanel actionBar = new JPanel(new BorderLayout());
        actionBar.setOpaque(false);
        actionBar.add(leftBar, BorderLayout.WEST);
        actionBar.add(rightBar, BorderLayout.EAST);

        south.add(resultScroll, BorderLayout.CENTER);
        south.add(actionBar, BorderLayout.SOUTH);

        return south;

    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int w = getWidth();
        int h = getHeight();

        if (boardBgImage != null) {
            g2.drawImage(boardBgImage, 0, 0, w, h, this);
            g2.setColor(new Color(14, 9, 5, 95));
            g2.fillRect(0, 0, w, h);
        } else {
            g2.setColor(new Color(44, 28, 17));
            g2.fillRect(0, 0, w, h);
        }

        g2.dispose();
    }

    private void bindEvents() {
        btnBackToRoom.addActionListener(e -> gameFrame.showCard(GameFrame.CARD_ROOM));
        btnOpenNotebook.addActionListener(e -> gameFrame.openClueNotebookDialog());
        btnThatIsIt.addActionListener(e -> {
            if (board == null) {
                resultArea.setText("추리 보드 엔진이 연결되지 않았습니다.");
                return;
            }
            String selectedRuleLabel = (String) ruleComboBox.getSelectedItem();
            if (selectedRuleLabel == null) {
                resultArea.setText("먼저 조합 문제를 선택해 주세요.");
                return;
            }
            if (selectedKeywordIds.isEmpty()) {
                resultArea.setText("연결할 단서(키워드)를 하나 이상 선택해 주세요.");
                return;
            }
            String ruleId = RULE_LABELS.entrySet().stream()
                    .filter(entry -> entry.getValue().equals(selectedRuleLabel))
                    .map(Map.Entry::getKey)
                    .findFirst()
                    .orElse("");
            String outcome = String.valueOf(board.connect(ruleId, new HashSet<>(selectedKeywordIds)));

            String readableSelected = selectedKeywordIds.stream()
                    .map(this::formatKeyword)
                    .toList()
                    .toString();

            if (outcome.contains("SUCCESS")) {
                for (String usedId : selectedKeywordIds) {
                    keywordUsedCount.put(usedId, keywordUsedCount.getOrDefault(usedId, 0) + 1);
                }
                resultArea.setText("[추리 성공!] 의문의 실마리가 연결되었습니다.\n"
                        + "• 주제: " + selectedRuleLabel + "\n"
                        + "• 연결한 단서: " + readableSelected);
                gameFrame.appendLog("추리 연결 성공 (+4점): " + selectedRuleLabel);
            } else if (outcome.contains("ALREADY")) {
                resultArea.setText("[이미 해결된 의문] 이미 밝혀낸 연결고리입니다.\n• 주제: " + selectedRuleLabel);
                gameFrame.appendLog("이미 해결한 추리 주제입니다: " + selectedRuleLabel);
            } else if (outcome.contains("NOT_COLLECTED")) {
                resultArea.setText("[단서 부족] 아직 확보하지 못한 단서가 포함되어 있습니다.");
                gameFrame.appendLog("미수집 단서가 포함된 추리 시도");
            } else {
                resultArea.setText("[연결 실패] 선택한 단서들만으로는 이 의문이 풀리지 않습니다. 다른 단서를 조합해 보세요.\n"
                        + "• 시도한 단서: " + readableSelected);
                gameFrame.appendLog("추리 연결 실패: " + selectedRuleLabel);

                // 오답 횟수를 기록하고, 3회째에 힌트 출력
                handleWrongAnswer(ruleId);
            }

            selectedKeywordIds.clear();
            gameFrame.refreshAllAfterAction();
            rebuildKeywordButtons();
        });
    }

    // 문제별 오답 횟수를 계산하고 3회째에 힌트를 한 번 출력
    private void handleWrongAnswer(String ruleId) {
        int count = wrongAnswerCount.getOrDefault(ruleId, 0) + 1;
        wrongAnswerCount.put(ruleId, count);

        if (count >= 3 && !hintShown.contains(ruleId)) {
            hintShown.add(ruleId);

            JOptionPane.showMessageDialog(
                    this,
                    getHintMessage(ruleId),
                    "힌트",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // 추리 문제 ID에 맞는 힌트 문장을 반환
    private String getHintMessage(String ruleId) {
        switch (ruleId) {
            case "C01":
                return "첫 번째 힌트: 지금까지 살펴보았던 편지들을 떠올려 보자.";
            case "C02":
                return "두 번째 힌트: 숨겨진 편지의 내용에 무어라 적혀있을까?";
            case "C03":
                return "세 번째 힌트: 발송인들의 증언을 떠올려 보자.";
            case "C04":
                return "네 번째 힌트: 편지에 백조좌 극장과 관련된 정보가 있을까?";
            case "C05":
                return "다섯 번째 힌트: 누군가 무언가를 숨기고 있다.";
            case "C06":
                return "여섯 번째 힌트: 은제 새장은 왜 가게에 있었을까?";
            case "C07":
                return "일곱 번째 힌트: 새장은 예로부터 무언가를 묶어두기 위해 존재했다.";
            case "C08":
                return "여덟 번째 힌트: 새장 안에 무엇이 있는지 궁금하지 않나?";
            default:
                return "아직 준비된 힌트가 없습니다.";
        }
    }
    private boolean isKeywordExhausted(String keywordId) {
        int maxUses = KEYWORD_MAX_USES.getOrDefault(keywordId, 1);
        int used = keywordUsedCount.getOrDefault(keywordId, 0);
        return used >= maxUses;
    }

    public String formatKeyword(String keywordId) {
        if (keywordId == null) {
            return "";
        }
        String name = KEYWORD_LABELS.get(keywordId);
        return name != null ?  name  : keywordId;
    }

    public void setBoard(InvestigationBoard board) {
        this.board = board;
        refreshFromBoard();
    }

    public void refreshFromBoard() {
        rebuildKeywordButtons();
    }

    private void rebuildKeywordButtons() {
        keywordChipsPanel.removeAll();

        if (board != null) {
            Set<String> collected = board.getKeywords();
            selectedKeywordIds.removeIf(id -> collected == null || !collected.contains(id) || isKeywordExhausted(id));

            List<String> collectedCodes = new ArrayList<>();
            if (collected != null) {
                for (String code : KEYWORD_LABELS.keySet()) {
                    if (collected.contains(code) && !isKeywordExhausted(code)) {
                        collectedCodes.add(code);
                    }
                }
            }

            if (collectedCodes.isEmpty()) {
                keywordChipsPanel.setLayout(new BorderLayout());
                keywordChipsPanel.add(
                        new JLabel("아직 수집한 단서 키워드가 없습니다. 메인에서 단서를 조사해 보세요.", SwingConstants.CENTER),
                        BorderLayout.CENTER
                );
            } else {
                keywordChipsPanel.setLayout(new GridLayout(0, 3, 8, 8));
                for (String code : collectedCodes) {
                    boolean isSelected = selectedKeywordIds.contains(code);
                    JButton btn = new JButton((isSelected ? "✔ " : "") + formatKeyword(code));
                    btn.setFont(new Font("SansSerif", Font.BOLD, 12));
                    btn.setFocusPainted(false);
                    btn.setContentAreaFilled(false);
                    btn.setOpaque(true);
                    btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    btn.setBackground(isSelected ? new Color(224, 174, 82) : new Color(246, 232, 202));
                    btn.setForeground(new Color(42, 26, 14));
                    btn.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    isSelected ? new Color(255, 232, 166) : new Color(120, 82, 46),
                                    2
                            ),
                            BorderFactory.createEmptyBorder(6, 10, 6, 10)
                    ));
                    btn.addActionListener(e -> {
                        if (selectedKeywordIds.contains(code)) {
                            selectedKeywordIds.remove(code);
                        } else {
                            selectedKeywordIds.add(code);
                        }
                        rebuildKeywordButtons();
                    });

                    keywordChipsPanel.add(btn);
                }
            }
        }

        keywordChipsPanel.revalidate();
        keywordChipsPanel.repaint();
        repaint();
    }
}