package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import logic.InvestigationBoard;

public class BoardPanel extends JPanel {
    private static final Map<String, String> KEYWORD_LABELS = new LinkedHashMap<>();
    static {
        KEYWORD_LABELS.put("K01", "세 통의 편지");
        KEYWORD_LABELS.put("K02", "해마다 바뀐 발신인");
        KEYWORD_LABELS.put("K03", "에드먼드의 보물 기대");
        KEYWORD_LABELS.put("K04", "10월 15일 날짜");
        KEYWORD_LABELS.put("K05", "우체국 발송 기록");
        KEYWORD_LABELS.put("K06", "소품 담당자 증언");
        KEYWORD_LABELS.put("K07", "시계 수리공 증언");
        KEYWORD_LABELS.put("K08", "전직 교사 증언");
        KEYWORD_LABELS.put("K09", "옛 극장 공연 기록");
        KEYWORD_LABELS.put("K10", "가게 수령 장부");
        KEYWORD_LABELS.put("K11", "네 번째 편지");
        KEYWORD_LABELS.put("K12", "다섯 번째 편지");
        KEYWORD_LABELS.put("K13", "소품 인수 기록");
        KEYWORD_LABELS.put("K14", "전 주인 발송 명부");
        KEYWORD_LABELS.put("K15", "은제 새장 구조");
        KEYWORD_LABELS.put("K16", "마지막 공연과 재회");
    }

    private static final Map<String, String> RULE_LABELS = new LinkedHashMap<>();
    static {
        RULE_LABELS.put("C01", "C01 - 편지와 해마다 바뀐 발신인");
        RULE_LABELS.put("C02", "C02 - 발신인들의 연결고리");
        RULE_LABELS.put("C03", "C03 - 10월 15일과 발송 정황");
        RULE_LABELS.put("C04", "C04 - 에드먼드의 동기");
        RULE_LABELS.put("C05", "C05 - 장부와 숨겨진 편지들");
        RULE_LABELS.put("C06", "C06 - 극장 소품과 인수 내역");
        RULE_LABELS.put("C07", "C07 - 새장 구조와 비밀");
        RULE_LABELS.put("C08", "C08 - 다섯 번째 편지의 진실");
    }

    private final GameFrame gameFrame;
    private InvestigationBoard board;

    private final JComboBox<String> ruleComboBox = new JComboBox<>(RULE_LABELS.values().toArray(new String[0]));
    private final JPanel keywordChipsPanel = new JPanel(new GridLayout(0, 3, 8, 8));
    private final JTextArea resultArea = new JTextArea(4, 40);

    private final JButton btnThatIsIt = new JButton("이거다!");
    private final JButton btnBackToRoom = new JButton("메인으로 돌아가기");
    private final List<String> selectedKeywordIds = new ArrayList<>();

    public BoardPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(createTopRuleSelector(), BorderLayout.NORTH);
        add(createCenterKeywordArea(), BorderLayout.CENTER);
        add(createSouthResultAndActions(), BorderLayout.SOUTH);

        bindEvents();


    }

    private JPanel createTopRuleSelector() {
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setBorder(BorderFactory.createTitledBorder("추리 조합 문제"));

        ruleComboBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
        top.add(ruleComboBox, BorderLayout.CENTER);
        return top;
    }

    private JPanel createCenterKeywordArea() {
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createTitledBorder("수집한 단서 / 키워드 (클릭으로 선택)"));

        keywordChipsPanel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        JScrollPane scrollPane = new JScrollPane(keywordChipsPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        center.add(scrollPane, BorderLayout.CENTER);
        return center;
    }

    private JPanel createSouthResultAndActions() {
        JPanel south = new JPanel(new BorderLayout(6, 6));

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createTitledBorder("조합 판별 결과"));

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        actionBar.add(btnThatIsIt);
        actionBar.add(btnBackToRoom);

        south.add(resultScroll, BorderLayout.CENTER);
        south.add(actionBar, BorderLayout.SOUTH);
        return south;

    }

    private void bindEvents() {
        btnBackToRoom.addActionListener(e -> gameFrame.showCard(GameFrame.CARD_ROOM));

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

            String ruleId = selectedRuleLabel.split("-")[0].trim();
            String outcome = String.valueOf(board.connect(ruleId, new HashSet<>(selectedKeywordIds)));

            String readableSelected = selectedKeywordIds.stream()
                    .map(this::formatKeyword)
                    .toList()
                    .toString();

            if (outcome.contains("SUCCESS")) {
                resultArea.setText("[정답!] " + ruleId + " 조합 성공!\n선택 단서: " + readableSelected);
                gameFrame.appendLog("추리 조합 성공 (+4점): " + ruleId + " / " + readableSelected);

            } else if (outcome.contains("ALREADY")) {
                resultArea.setText("[이미 해결됨] " + ruleId + "는 이미 완료한 추리입니다.");
                gameFrame.appendLog("이미 해결한 조합입니다: " + ruleId);
            } else if (outcome.contains("NOT_COLLECTED")) {
                resultArea.setText("[미수집 단서] 아직 수집하지 않은 단서가 포함되어 있습니다.\n선택 단서: " + readableSelected);
                gameFrame.appendLog("미수집 단서가 포함된 조합 시도: " + ruleId);
            } else {
                resultArea.setText("[오답] 조합이 맞지 않습니다. 단서를 다시 살펴보세요.\n시도한 단서: " + readableSelected);
                gameFrame.appendLog("추리 조합 오답: " + ruleId + " / " + readableSelected);
            }
            selectedKeywordIds.clear();
            gameFrame.refreshAllAfterAction();
            rebuildKeywordButtons();
        });
    }

    public String formatKeyword(String keywordId) {
        if (keywordId == null) {
            return "";
        }
        String name = KEYWORD_LABELS.get(keywordId);
        return name != null ? keywordId + " (" + name + ")" : keywordId;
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
            selectedKeywordIds.removeIf(id -> collected == null || !collected.contains(id));

            List<String> collectedCodes = new ArrayList<>();
            if (collected != null) {
                for (String code : KEYWORD_LABELS.keySet()) {
                    if (collected.contains(code)) {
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
                    if (isSelected) {
                        btn.setBackground(new Color(200, 230, 201));
                    }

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
    }
}