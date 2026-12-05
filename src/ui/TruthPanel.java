package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;

public class TruthPanel extends JPanel {
    private static final String[][] QUESTIONS = {
            {
                    "Q1. 편지의 본래 목적은 무엇이었는가?",
                    "A. 은제 새장 거래 여부 확인",
                    "B. 과거 극장과 함께한 시간 기억",
                    "C. 가게 주인의 행동 감시",
                    "D. 극장 재개관 준비"
            },
            {
                    "Q2. 매년 발신인이 바뀐 이유는 무엇인가?",
                    "A. 동일인이 필체를 바꿈",
                    "B. 수령인이 다음 발신인을 결정",
                    "C. 전 주인이 연도별로 부탁함",
                    "D. 골동품 거래의 정기 순환"
            },
            {
                    "Q3. 편지를 숨기고 보물을 찾으려 한 에드먼드의 행위에 대한 판단은?",
                    "A. 보물을 기대해 편지를 숨겼으나 범죄 증거는 없음",
                    "B. 보물을 가로채려는 범죄자로 확정",
                    "C. 편지의 존재를 전혀 몰랐음",
                    "D. 발신자에게 협박받아 은폐"
            },
            {
                    "Q4. 마지막 편지의 발신인과 진짜 의도는 무엇인가?",
                    "A. 소품 담당자가 새장 반환 요구",
                    "B. 에드먼드가 약속을 이어가려 작성",
                    "C. 시계 수리공이 새장 수리 요구",
                    "D. 엘리너가 약속을 끝내고 옛 사람들을 모으려 함"
            }
    };

    private final GameFrame gameFrame;

    private final JLabel stepLabel = new JLabel("최종 추리 (1 / 4)");
    private final JTextArea guideArea = new JTextArea(2, 40);

    private final CardLayout questionCardLayout = new CardLayout();
    private final JPanel questionCardPanel = new JPanel(questionCardLayout);

    private final List<ButtonGroup> questionGroups = new ArrayList<>();
    private final List<List<JRadioButton>> optionButtonsByQuestion = new ArrayList<>();

    private final JButton btnPrev = new JButton("이전");
    private final JButton btnNext = new JButton("다음");
    private final JButton btnSubmitTruth = new JButton("제출");

    private int currentQuestionIndex = 0;
    private boolean submitted = false;

    public TruthPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(createTopHeader(), BorderLayout.NORTH);
        add(createQuestionCards(), BorderLayout.CENTER);
        add(createBottomNavBar(), BorderLayout.SOUTH);

        bindEvents();
        updateQuestionView();
    }

    private JPanel createTopHeader() {
        JPanel top = new JPanel(new BorderLayout(4, 6));
        top.setBorder(BorderFactory.createTitledBorder("최종 추리 (Q1 → Q4)"));

        stepLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        guideArea.setEditable(false);
        guideArea.setLineWrap(true);
        guideArea.setWrapStyleWord(true);
        guideArea.setText("Q1부터 Q4까지 순서대로 추리를 진행한 뒤 [제출]을 눌러주세요. 제출 후에는 답안이 잠깁니다.");

        top.add(stepLabel, BorderLayout.NORTH);
        top.add(guideArea, BorderLayout.CENTER);
        return top;
    }

    private JPanel createQuestionCards() {
        for (int qIdx = 0; qIdx < QUESTIONS.length; qIdx++) {
            String[] qData = QUESTIONS[qIdx];
            JPanel card = new JPanel(new GridLayout(5, 1, 6, 6));
            card.setBorder(BorderFactory.createTitledBorder(qData[0]));

            ButtonGroup group = new ButtonGroup();
            List<JRadioButton> radios = new ArrayList<>();

            for (int i = 1; i < qData.length; i++) {
                JRadioButton rb = new JRadioButton(qData[i]);
                rb.setFont(new Font("SansSerif", Font.PLAIN, 13));
                group.add(rb);
                radios.add(rb);
                card.add(rb);
            }

            questionGroups.add(group);
            optionButtonsByQuestion.add(radios);
            questionCardPanel.add(card, "Q" + (qIdx + 1));
        }
        return questionCardPanel;
    }

    private JPanel createBottomNavBar() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        bottom.add(btnPrev);
        bottom.add(btnNext);
        bottom.add(btnSubmitTruth);
        return bottom;
    }

    private void bindEvents() {
        btnPrev.addActionListener(e -> {
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--;
                updateQuestionView();
            }
        });

        btnNext.addActionListener(e -> {
            if (currentQuestionIndex < QUESTIONS.length - 1) {
                currentQuestionIndex++;
                updateQuestionView();
            }
        });

        btnSubmitTruth.addActionListener(e -> {
            if (submitted) {
                gameFrame.appendLog("이미 제출된 최종 추리입니다. 엔딩 화면으로 이동합니다.");
                gameFrame.showCard(GameFrame.CARD_ENDING);
                return;
            }

            List<Integer> selectedIndices = getSelectedIndices();
            int missingIdx = selectedIndices.indexOf(-1);
            if (missingIdx != -1) {
                currentQuestionIndex = missingIdx;
                updateQuestionView();
                JOptionPane.showMessageDialog(
                        this,
                        "Q" + (missingIdx + 1) + " 문항의 선택지를 먼저 골라주세요.",
                        "미선택 문항 있음",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            setSubmittedLocked(true);
            gameFrame.submitFinalTruth(selectedIndices);
        });
    }

    private void updateQuestionView() {
        stepLabel.setText("최종 추리 (" + (currentQuestionIndex + 1) + " / " + QUESTIONS.length + ")");
        questionCardLayout.show(questionCardPanel, "Q" + (currentQuestionIndex + 1));
        btnPrev.setEnabled(currentQuestionIndex > 0);
        btnNext.setEnabled(currentQuestionIndex < QUESTIONS.length - 1);
    }

    public List<Integer> getSelectedIndices() {
        List<Integer> result = new ArrayList<>();
        for (List<JRadioButton> radios : optionButtonsByQuestion) {
            int chosen = -1;
            for (int i = 0; i < radios.size(); i++) {
                if (radios.get(i).isSelected()) {
                    chosen = i;
                    break;
                }
            }
            result.add(chosen);
        }
        return result;
    }

    public void setSubmittedLocked(boolean locked) {
        this.submitted = locked;
        btnSubmitTruth.setEnabled(!locked);
        for (List<JRadioButton> radios : optionButtonsByQuestion) {
            for (JRadioButton rb : radios) {
                rb.setEnabled(!locked);
            }
        }
    }

    public void resetForNewGame() {
        this.submitted = false;
        this.currentQuestionIndex = 0;
        for (ButtonGroup group : questionGroups) {
            group.clearSelection();
        }
        setSubmittedLocked(false);
        updateQuestionView();
    }
}