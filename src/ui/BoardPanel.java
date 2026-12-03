package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import logic.CombineResult;
import logic.InvestigationBoard;

public class BoardPanel extends JPanel {
    private final GameFrame gameFrame;
    private InvestigationBoard board;

    private final JComboBox<String> ruleCombo = new JComboBox<>(new String[]{
            "C01 - 반복 규칙?",
            "C02 - 여러 발신인 가능성?",
            "C03 - 세 사람의 공통점?",
            "C04 - 날짜는 왜 반복?",
            "C05 - 진술의 모순?",
            "C06 - 숨긴 편지의 성격?",
            "C07 - 새장과 약속의 관계?",
            "C08 - 열쇠 찾는 방법?"
    });

    private static final Map<String, String> KEYWORD_LABELS = Map.ofEntries(
            Map.entry("K01", "K01 - 10월 14일"),
            Map.entry("K02", "K02 - 동일 문장"),
            Map.entry("K03", "K03 - 다른 필체"),
            Map.entry("K04", "K04 - 편지 세 통"),
            Map.entry("K05", "K05 - 다른 발신 기록"),
            Map.entry("K06", "K06 - 무대 소품"),
            Map.entry("K07", "K07 - 무대 시계"),
            Map.entry("K08", "K08 - 공연 관람"),
            Map.entry("K09", "K09 - 10월 14일 마지막 공연"),
            Map.entry("K10", "K10 - 수령 기록 다섯 통"),
            Map.entry("K11", "K11 - 에드먼드의 자기 발송"),
            Map.entry("K12", "K12 - 보물·열쇠·비공개"),
            Map.entry("K13", "K13 - 은제 새장 인수"),
            Map.entry("K14", "K14 - 전 주인의 순번과 추억"),
            Map.entry("K15", "K15 - 가는 막대 누름 장치"),
            Map.entry("K16", "K16 - 받침대 밑면 구멍")
    );

    private String formatKeyword(String code) {
        return KEYWORD_LABELS.getOrDefault(code, code);
    }

    private final DefaultListModel<String> keywordModel = new DefaultListModel<>();
    private final JList<String> keywordList = new JList<>(keywordModel);
    private final JTextArea resultArea = new JTextArea(10, 30);
    private final JButton btnCombine = new JButton("선택 키워드 조합하기");
    private final JButton btnClearSelection = new JButton("선택 해제");

    public BoardPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(createTopRuleBar(), BorderLayout.NORTH);
        add(createCenterSplit(), BorderLayout.CENTER);
        add(createBottomBar(), BorderLayout.SOUTH);

        bindEvents();
        loadSampleKeywords();
    }

    private JPanel createTopRuleBar() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.setBorder(BorderFactory.createEtchedBorder());
        top.add(new JLabel("추리 조합 문제:"));
        top.add(ruleCombo);
        return top;
    }

    private JPanel createCenterSplit() {
        JPanel center = new JPanel(new GridLayout(1, 2, 8, 8));

        keywordList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane leftScroll = new JScrollPane(keywordList);
        leftScroll.setBorder(BorderFactory.createTitledBorder("획득 키워드 (Ctrl/Shift 또는 클릭으로 2~3개 선택)"));

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        JScrollPane rightScroll = new JScrollPane(resultArea);
        rightScroll.setBorder(BorderFactory.createTitledBorder("조합 결과 및 해결 현황"));

        center.add(leftScroll);
        center.add(rightScroll);
        return center;
    }

    private JPanel createBottomBar() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        bottom.add(btnClearSelection);
        bottom.add(btnCombine);
        return bottom;
    }

    private void bindEvents() {
        btnClearSelection.addActionListener(e -> keywordList.clearSelection());

        btnCombine.addActionListener(e -> {
            String selectedRuleItem = (String) ruleCombo.getSelectedItem();
            List<String> picked = keywordList.getSelectedValuesList();

            if (selectedRuleItem == null || picked.isEmpty()) {
                resultArea.setText("조합할 문제와 키워드를 선택해 주세요.");
                return;
            }

            if (board == null) {
                resultArea.setText("아직 InvestigationBoard가 연결되지 않았습니다.");
                return;
            }

            String ruleId = extractCodePrefix(selectedRuleItem); // 예: "C01 - 반복 규칙?" -> "C01"
            Set<String> selectedIds = new LinkedHashSet<>();
            for (String item : picked) {
                selectedIds.add(extractCodePrefix(item)); // 예: "K01 - 10월 14일" -> "K01"
            }

            CombineResult result = board.connect(ruleId, selectedIds);
            handleCombineResult(ruleId, selectedIds, result);
        });
    }
    private String extractCodePrefix(String displayText) {
        int dashIdx = displayText.indexOf(" - ");
        String code = (dashIdx > 0) ? displayText.substring(0, dashIdx) : displayText;
        return code.trim().toUpperCase();
    }

    private void handleCombineResult(String ruleId, Set<String> selectedIds, CombineResult result) {
        String feedback;
        switch (result) {
            case SUCCESS:
                feedback = "[성공 +4점] " + ruleId + " 해결!\n" + board.describeConnection(ruleId);
                break;
            case ALREADY_SOLVED:
                feedback = "[이미 해결됨] " + ruleId + " 조합은 이미 완료했습니다. (중복 점수 없음)";
                break;
            case NOT_COLLECTED:
                feedback = "[미수집 키워드] 아직 획득하지 않은 키워드가 포함되어 있습니다: " + selectedIds;
                break;
            case WRONG:
            default:
                feedback = "[오답] " + ruleId + "에 맞는 키워드 조합이 아닙니다: " + selectedIds;
                break;
        }
        List<String> readablePicked = new java.util.ArrayList<>();
        for (String id : selectedIds) {
            readablePicked.add(formatKeyword(id));
        }

        resultArea.setText(feedback + "\n\n현재 해결한 조합: " + board.getSolvedConnections().keySet());
        gameFrame.appendLog(ruleId + " 조합 시도 " + selectedIds + " -> " + result);
        gameFrame.updateStatus(4, 4, board.getInvestigationScore()); // 또는 현재 day 전달
    }

    public void loadSampleKeywords() {
        keywordModel.clear();
        keywordModel.addElement("K01 - 10월 14일");
        keywordModel.addElement("K02 - 동일 문장");
        keywordModel.addElement("K03 - 다른 필체");
        keywordModel.addElement("K04 - 편지 세 통");
        keywordModel.addElement("K05 - 다른 발신 기록");
        resultArea.setText("해결한 조합: 없음\n키워드를 선택하고 [선택 키워드 조합하기]를 눌러보세요.");
    }

    public void refresh(List<String> keywords, List<String> rules, String solvedSummary) {
        keywordModel.clear();
        if (keywords != null) {
            for (String kw : keywords) {
                keywordModel.addElement(kw);
            }
        }
        if (rules != null && !rules.isEmpty()) {
            ruleCombo.removeAllItems();
            for (String rule : rules) {
                ruleCombo.addItem(rule);
            }
        }
        resultArea.setText(solvedSummary != null ? solvedSummary : "");
    }
    public void setBoard(InvestigationBoard board) {
        this.board = board;
        refreshFromBoard();
    }

    public void refreshFromBoard() {
        if (board == null) {
            return;
        }
        keywordModel.clear();
        for (String kw : board.getKeywords()) {
            keywordModel.addElement(formatKeyword(kw));
        }
        resultArea.setText("해결한 조합: " + board.getSolvedConnections().keySet());
    }
}