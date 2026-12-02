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

public class BoardPanel extends JPanel {
    private final GameFrame gameFrame;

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

        // TODO: 추후 InvestigationBoard / InvestigationEngine 조합 메서드와 연결
        btnCombine.addActionListener(e -> {
            String selectedRule = (String) ruleCombo.getSelectedItem();
            List<String> picked = keywordList.getSelectedValuesList();
            if (picked.isEmpty()) {
                resultArea.setText("조합할 키워드를 1개 이상 선택해 주세요.");
                return;
            }
            String msg = "문제: " + selectedRule + "\n선택 키워드: " + picked
                    + "\n\n[임시 안내] 로직 연결 후 정답 여부·점수(+4점)·해금 결과가 여기에 표시됩니다.";
            resultArea.setText(msg);
            gameFrame.appendLog("조합 시도: " + selectedRule + " / " + picked);
        });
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
}