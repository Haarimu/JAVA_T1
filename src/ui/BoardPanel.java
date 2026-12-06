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
import logic.CombineResult;

public class BoardPanel extends JPanel {
    private static final Map<String, String> KEYWORD_LABELS
            = new LinkedHashMap<>();

    static {
        KEYWORD_LABELS.put("K01", "매년 10월 14일에 발송된 편지");
        KEYWORD_LABELS.put("K02", "편지에 반복된 동일한 문장");
        KEYWORD_LABELS.put("K03", "편지마다 다른 필체");
        KEYWORD_LABELS.put("K04", "에드먼드가 공개한 편지는 세 통");
        KEYWORD_LABELS.put("K05", "우체국의 서로 다른 발신 기록");
        KEYWORD_LABELS.put("K06", "무대 소품 관련 증언");
        KEYWORD_LABELS.put("K07", "무대 시계 관련 증언");
        KEYWORD_LABELS.put("K08", "공연 관람 관련 증언");
        KEYWORD_LABELS.put("K09", "10월 14일 마지막 공연");
        KEYWORD_LABELS.put("K10", "가게 장부에 기록된 편지는 총 다섯 통");
        KEYWORD_LABELS.put("K11", "에드먼드가 자신에게 보낸 네 번째 편지");
        KEYWORD_LABELS.put("K12", "다섯 번째 편지의 보물·열쇠·비공개 요청");
        KEYWORD_LABELS.put("K13", "은제 새장 인수 기록");
        KEYWORD_LABELS.put("K14", "전 주인이 정한 발송 순번과 추억의 약속");
        KEYWORD_LABELS.put("K15", "가는 막대로 누르는 장치에 관한 수리 기록");
        KEYWORD_LABELS.put("K16", "은제 새장 받침대 밑면의 작은 구멍");
    }

    private static final Map<String, String> RULE_LABELS
            = new LinkedHashMap<>();

    static {
        RULE_LABELS.put("C01", "① 편지에서 매년 반복되는 공통점은?");
        RULE_LABELS.put("C02", "② 발신인이 여러 명이라는 근거는?");
        RULE_LABELS.put("C03", "③ 세 발신인은 어떤 공통점이 있는가?");
        RULE_LABELS.put("C04", "④ 왜 10월 14일에 편지를 보냈는가?");
        RULE_LABELS.put("C05", "⑤ 공개한 편지와 장부의 수량 차이는 무엇을 의미하는가?");
        RULE_LABELS.put("C06", "⑥ 에드먼드가 편지를 숨긴 이유는 무엇인가?");
        RULE_LABELS.put("C07", "⑦ 은제 새장은 어떤 의미를 지닌 물건인가?");
        RULE_LABELS.put("C08", "⑧ 새장 받침대의 잠금장치를 어떻게 해제할 수 있는가?");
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

        ruleComboBox.addActionListener(e -> {
            selectedKeywordIds.clear();
            resultArea.setText("");
            rebuildKeywordButtons();
        });

        btnThatIsIt.addActionListener(e -> {
            if (board == null) {
                resultArea.setText("추리 보드 엔진이 연결되지 않았습니다.");
                return;
            }
            String selectedRuleLabel = (String) ruleComboBox.getSelectedItem();

            System.out.println("[UI] 화면에 표시된 질문: "
                    + selectedRuleLabel);

            System.out.println("[UI] 선택된 질문 인덱스: "
                    + ruleComboBox.getSelectedIndex());
            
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

            System.out.println("[UI] 문제 ID: " + ruleId);
            System.out.println("[UI] 선택한 단서: " + selectedKeywordIds);
            System.out.println("[UI] 수집한 단서: " + board.getKeywords());

            CombineResult outcome =
                    board.connect(ruleId, new HashSet<>(selectedKeywordIds));

            System.out.println("[UI] 검증 결과: " + outcome);


            String readableSelected = selectedKeywordIds.stream()
                    .map(this::formatKeyword)
                    .toList()
                    .toString();

            if (outcome == CombineResult.SUCCESS) {
                resultArea.setText("[추리 성공!] 의문의 실마리가 연결되었습니다.\n"
                        + "• 주제: " + selectedRuleLabel + "\n"
                        + "• 연결한 단서: " + readableSelected + "\n"
                        + "• 추리 결과: " + board.describeConnection(ruleId));
                gameFrame.appendLog("추리 연결 성공 (+4점): " + selectedRuleLabel);
            } else if (outcome == CombineResult.ALREADY_SOLVED) {
                resultArea.setText("[이미 해결된 의문] 이미 밝혀낸 연결고리입니다.\n• 주제: " + selectedRuleLabel);
                gameFrame.appendLog("이미 해결한 추리 주제입니다: " + selectedRuleLabel);
            } else if (outcome == CombineResult.NOT_COLLECTED) {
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