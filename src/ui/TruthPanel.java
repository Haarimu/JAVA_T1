package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;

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

    private static final Color PAPER_BG = new Color(246, 232, 202);
    private static final Color SELECTED_BG = new Color(224, 174, 82);
    private static final Color DARK_PANEL_BG = new Color(28, 17, 10, 215);
    private static final Color INK_DARK = new Color(42, 26, 14);
    private static final Color INK_LIGHT = new Color(246, 234, 208);
    private static final Color BRASS_BORDER = new Color(184, 136, 72);

    private final GameFrame gameFrame;

    private final JLabel stepLabel = new JLabel("최종 추리 (1 / 4)");
    private final JTextArea guideArea = new JTextArea(2, 40);

    private final CardLayout questionCardLayout = new CardLayout();
    private final JPanel questionCardPanel = new JPanel(questionCardLayout);

    private final List<ButtonGroup> questionGroups = new ArrayList<>();
    private final List<List<JRadioButton>> optionButtonsByQuestion = new ArrayList<>();
    private final List<List<JPanel>> optionCardsByQuestion = new ArrayList<>();

    private final JButton btnGoBoard = new JButton("수집한 단서 확인");
    private final JButton btnPrev = new JButton("이전");
    private final JButton btnNext = new JButton("다음");
    private final JButton btnSubmitTruth = new JButton("최종 추리 제출");

    private Image bgImage;
    private int currentQuestionIndex = 0;
    private boolean submitted = false;

    public TruthPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        ImageIcon icon = new ImageIcon("resources/truth_bg.png");
        if (icon.getIconWidth() <= 0) {
            icon = new ImageIcon("resources/office_bg.png");
        }
        if (icon.getIconWidth() > 0) {
            this.bgImage = icon.getImage();
        }

        styleNavButton(btnGoBoard, false);
        styleNavButton(btnPrev, false);
        styleNavButton(btnNext, false);
        styleNavButton(btnSubmitTruth, true);

        add(createTopHeader(), BorderLayout.NORTH);
        add(createQuestionCards(), BorderLayout.CENTER);
        add(createBottomNavBar(), BorderLayout.SOUTH);

        bindEvents();
        updateQuestionView();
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

    private void styleNavButton(JButton btn, boolean primary) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBackground(primary ? SELECTED_BG : PAPER_BG);
        btn.setForeground(INK_DARK);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        primary ? new Color(255, 226, 150) : BRASS_BORDER,
                        2
                ),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
    }

    private JPanel createTopHeader() {
        JPanel top = new JPanel(new BorderLayout(4, 6));
        top.setOpaque(true);
        top.setBackground(DARK_PANEL_BG);
        top.setBorder(BorderFactory.createCompoundBorder(
                createBrassTitle("최종 추리 (Q1 → Q4)"),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        stepLabel.setFont(new Font("Serif", Font.BOLD, 16));
        stepLabel.setForeground(new Color(248, 232, 198));

        guideArea.setEditable(false);
        guideArea.setLineWrap(true);
        guideArea.setWrapStyleWord(true);
        guideArea.setOpaque(false);
        guideArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        guideArea.setForeground(INK_LIGHT);
        guideArea.setText("Q1부터 Q4까지 순서대로 추리를 진행한 뒤 [제출]을 눌러주세요. 제출 후에는 답안이 잠깁니다.");

        top.add(stepLabel, BorderLayout.NORTH);
        top.add(guideArea, BorderLayout.CENTER);
        return top;
    }

    private JPanel createQuestionCards() {
        questionCardPanel.setOpaque(false);

        for (int qIdx = 0; qIdx < QUESTIONS.length; qIdx++) {
            String[] qData = QUESTIONS[qIdx];
            JPanel card = new JPanel(new GridLayout(4, 1, 8, 8));
            card.setOpaque(true);
            card.setBackground(DARK_PANEL_BG);
            card.setBorder(BorderFactory.createCompoundBorder(
                    createBrassTitle(qData[0]),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));

            ButtonGroup group = new ButtonGroup();
            List<JRadioButton> radios = new ArrayList<>();
            List<JPanel> optionRows = new ArrayList<>();

            for (int i = 1; i < qData.length; i++) {
                final int qIndexFinal = qIdx;
                final int optIndexFinal = i - 1;

                JPanel row = new JPanel(new BorderLayout());
                row.setOpaque(true);
                row.setBackground(PAPER_BG);
                row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BRASS_BORDER, 1),
                        BorderFactory.createEmptyBorder(4, 12, 4, 12)
                ));

                JRadioButton rb = new JRadioButton(qData[i]);
                rb.setFont(new Font("SansSerif", Font.BOLD, 13));
                rb.setForeground(INK_DARK);
                rb.setOpaque(false);
                rb.setFocusPainted(false);
                rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                rb.addActionListener(e -> refreshOptionRowStyles(qIndexFinal));
                row.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {
                        if (rb.isEnabled()) {
                            rb.setSelected(true);
                            refreshOptionRowStyles(qIndexFinal);
                        }
                    }
                });

                row.add(rb, BorderLayout.CENTER);
                group.add(rb);
                radios.add(rb);
                optionRows.add(row);
                card.add(row);
            }

            questionGroups.add(group);
            optionButtonsByQuestion.add(radios);
            optionCardsByQuestion.add(optionRows);
            questionCardPanel.add(card, "Q" + (qIdx + 1));
        }

        return questionCardPanel;
    }

    private void refreshOptionRowStyles(int qIdx) {
        if (qIdx < 0 || qIdx >= optionButtonsByQuestion.size()) {
            return;
        }
        List<JRadioButton> radios = optionButtonsByQuestion.get(qIdx);
        List<JPanel> rows = optionCardsByQuestion.get(qIdx);

        for (int i = 0; i < radios.size(); i++) {
            boolean selected = radios.get(i).isSelected();
            JPanel row = rows.get(i);
            row.setBackground(selected ? SELECTED_BG : PAPER_BG);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                            selected ? new Color(255, 226, 150) : BRASS_BORDER,
                            selected ? 2 : 1
                    ),
                    BorderFactory.createEmptyBorder(4, 12, 4, 12)
            ));
            row.repaint();
        }
    }

    private JPanel createBottomNavBar() {
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        left.setOpaque(false);
        left.add(btnGoBoard);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        right.setOpaque(false);
        right.add(btnPrev);
        right.add(btnNext);
        right.add(btnSubmitTruth);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(left, BorderLayout.WEST);
        bottom.add(right, BorderLayout.EAST);
        return bottom;
    }

    private void bindEvents() {
        btnGoBoard.addActionListener(e -> gameFrame.openClueNotebookDialog());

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
        refreshOptionRowStyles(currentQuestionIndex);
        revalidate();
        repaint();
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
        for (int qIdx = 0; qIdx < optionButtonsByQuestion.size(); qIdx++) {
            for (JRadioButton rb : optionButtonsByQuestion.get(qIdx)) {
                rb.setEnabled(!locked);
            }
            refreshOptionRowStyles(qIdx);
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

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int w = getWidth();
        int h = getHeight();

        if (bgImage != null) {
            g2.drawImage(bgImage, 0, 0, w, h, this);
            g2.setColor(new Color(14, 9, 5, 130));
            g2.fillRect(0, 0, w, h);
        } else {
            g2.setColor(new Color(34, 22, 14));
            g2.fillRect(0, 0, w, h);
        }

        g2.dispose();
    }
}