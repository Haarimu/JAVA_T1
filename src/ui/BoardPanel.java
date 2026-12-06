package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.*;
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
        RULE_LABELS.put("C01","① 매년 같은 문장의 편지가 다른 이름으로 온 이유는?" );
        RULE_LABELS.put("C02","② 세 발신인 사이에는 어떤 연결고리가 있는가?" );
        RULE_LABELS.put("C03","③ 편지가 꼭 '10월 14일'에 발송된 까닭은 무엇인가?" );
        RULE_LABELS.put("C04", "④ 에드먼드가 편지를 숨기고 보물을 찾으려 한 동기는?");
        RULE_LABELS.put( "C05","⑤ 가게 장부와 숨겨진 두 통의 편지가 말해주는 사실은?");
        RULE_LABELS.put("C06","⑥ 옛 극장의 은제 새장은 어떻게 이 가게에 왔는가?" );
        RULE_LABELS.put("C07", "⑦ 은제 새장 받침대에는 어떤 비밀 장치가 숨어 있는가?");
        RULE_LABELS.put("C08","⑧ 다섯 번째 편지와 새장 속 물건이 가리키는 진실은?" );
    }

    private static final Map<String, Integer> KEYWORD_MAX_USES = new LinkedHashMap<>();
    static {
        KEYWORD_MAX_USES.put("K01", 2);
        KEYWORD_MAX_USES.put("K02", 1);
        KEYWORD_MAX_USES.put("K03", 1);
        KEYWORD_MAX_USES.put("K04", 1);
        KEYWORD_MAX_USES.put("K05", 1);
        KEYWORD_MAX_USES.put("K06", 1);
        KEYWORD_MAX_USES.put("K07", 1);
        KEYWORD_MAX_USES.put("K08", 1);
        KEYWORD_MAX_USES.put("K09", 1);
        KEYWORD_MAX_USES.put("K10", 1);
        KEYWORD_MAX_USES.put("K11", 1);
        KEYWORD_MAX_USES.put("K12", 1);
        KEYWORD_MAX_USES.put("K13", 1);
        KEYWORD_MAX_USES.put("K14", 1);
        KEYWORD_MAX_USES.put("K15", 1);
        KEYWORD_MAX_USES.put("K16", 1);
    }

    // 키워드별 현재 사용 횟수 기록
    private final Map<String, Integer> keywordUsedCount = new HashMap<>();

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
        top.setBorder(BorderFactory.createTitledBorder("탐정 수첩 — 파헤칠 의문 선택"));

        ruleComboBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
        top.add(ruleComboBox, BorderLayout.CENTER);
        return top;
    }

    private JPanel createCenterKeywordArea() {
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createTitledBorder("정리된 단서 메모 (서로 연결되는 단서를 모두 클릭하세요)"));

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
        resultArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createTitledBorder("추리 검증 결과"));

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
            }

            selectedKeywordIds.clear();
            gameFrame.refreshAllAfterAction();
            rebuildKeywordButtons();
        });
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