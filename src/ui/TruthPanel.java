package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class TruthPanel extends JPanel {
    private final GameFrame gameFrame;

    private final List<ButtonGroup> questionGroups = new ArrayList<>();
    private final List<List<JRadioButton>> optionButtonsByQuestion = new ArrayList<>();

    private final JTextArea guideArea = new JTextArea(3, 40);
    private final JButton btnResetAnswers = new JButton("선택 초기화");
    private final JButton btnSubmitTruth = new JButton("최종 추리 제출");

    private boolean submitted = false;

    public TruthPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(createTopGuide(), BorderLayout.NORTH);
        add(createQuestionsScroll(), BorderLayout.CENTER);
        add(createBottomBar(), BorderLayout.SOUTH);

        bindEvents();
    }

    private JPanel createTopGuide() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createTitledBorder("최종 추리 안내 (Q1 ~ Q4)"));

        guideArea.setEditable(false);
        guideArea.setLineWrap(true);
        guideArea.setWrapStyleWord(true);
        guideArea.setText("4개 문항의 답을 모두 선택한 뒤 [최종 추리 제출]을 눌러주세요. 제출 후에는 답안이 잠깁니다.");
        top.add(guideArea, BorderLayout.CENTER);
        return top;
    }

    private JScrollPane createQuestionsScroll() {
        JPanel container = new JPanel(new GridLayout(4, 1, 8, 8));

        String[][] sampleQuestions = {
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

        for (String[] qData : sampleQuestions) {
            JPanel qCard = new JPanel(new GridLayout(5, 1, 2, 2));
            qCard.setBorder(BorderFactory.createTitledBorder(qData[0]));

            ButtonGroup group = new ButtonGroup();
            List<JRadioButton> radios = new ArrayList<>();

            for (int i = 1; i < qData.length; i++) {
                JRadioButton rb = new JRadioButton(qData[i]);
                group.add(rb);
                radios.add(rb);
                qCard.add(rb);
            }

            questionGroups.add(group);
            optionButtonsByQuestion.add(radios);
            container.add(qCard);
        }

        JScrollPane scrollPane = new JScrollPane(container);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private JPanel createBottomBar() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        bottom.add(new JLabel("제출 전 모든 문항 선택 확인"));
        bottom.add(btnResetAnswers);
        bottom.add(btnSubmitTruth);
        return bottom;
    }

    private void bindEvents() {
        btnResetAnswers.addActionListener(e -> {
            if (submitted) {
                gameFrame.appendLog("이미 최종 답안을 제출하여 수정할 수 없습니다.");
                return;
            }
            for (ButtonGroup group : questionGroups) {
                group.clearSelection();
            }
            gameFrame.appendLog("최종 추리 선택을 초기화했습니다.");
        });

        // TODO: 추후 InvestigationEngine 최종 제출 메서드와 연결
        btnSubmitTruth.addActionListener(e -> {
            if (submitted) {
                gameFrame.appendLog("이미 제출된 최종 추리입니다. 엔딩 화면으로 이동합니다.");
                gameFrame.showCard(GameFrame.CARD_ENDING);
                return;
            }

            List<Integer> selectedIndices = getSelectedIndices();
            if (selectedIndices.contains(-1)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Q1 ~ Q4 네 문항을 모두 선택한 뒤 제출해 주세요.",
                        "미선택 문항 있음",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            setSubmittedLocked(true);
            gameFrame.appendLog("최종 추리 답안 제출 완료 (선택 인덱스: " + selectedIndices + "). 엔딩 화면으로 전환합니다.");
            gameFrame.showCard(GameFrame.CARD_ENDING);
        });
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
        btnResetAnswers.setEnabled(!locked);
        for (List<JRadioButton> radios : optionButtonsByQuestion) {
            for (JRadioButton rb : radios) {
                rb.setEnabled(!locked);
            }
        }
    }
}