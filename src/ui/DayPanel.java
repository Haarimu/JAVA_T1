package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;

public class DayPanel extends JPanel {
    private final GameFrame gameFrame;

    private final JLabel dayInfoLabel = new JLabel("1일차 | 골동품 가게");
    private final DefaultListModel<String> actionListModel = new DefaultListModel<>();
    private final JList<String> actionList = new JList<>(actionListModel);

    private final JTextArea detailArea = new JTextArea(10, 35);
    private final JTextArea summaryArea = new JTextArea(8, 25);

    private final JButton btnInspect = new JButton("선택 항목 조사");
    private final JButton btnCageProbe = new JButton("새장 밑면 구멍(이쑤시개)");
    private final JButton btnCageForce = new JButton("새장 억지로 열기");
    private final JButton btnNextDay = new JButton("일차 종료 / 다음 단계");

    private int currentDay = 1;

    public DayPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createBottomActionPanel(), BorderLayout.SOUTH);

        bindEvents();
        loadSampleDataForDay(1);
    }

    private JPanel createTopPanel() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEtchedBorder());
        top.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        dayInfoLabel.setText("DAY 1 / 4  |  현재 구역: 항구 도시 · 골동품 가게");
        top.add(dayInfoLabel, BorderLayout.WEST);
        return top;
    }

    private JPanel createCenterPanel() {
        JPanel center = new JPanel(new GridLayout(1, 3, 8, 8));

        actionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane leftScroll = new JScrollPane(actionList);
        leftScroll.setBorder(BorderFactory.createTitledBorder("조사 및 행동 목록"));

        detailArea.setEditable(false);
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        JScrollPane midScroll = new JScrollPane(detailArea);
        midScroll.setBorder(BorderFactory.createTitledBorder("조사 내용 / 문서 본문"));

        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        JScrollPane rightScroll = new JScrollPane(summaryArea);
        rightScroll.setBorder(BorderFactory.createTitledBorder("수집 키워드 & 진행 상태"));

        center.add(leftScroll);
        center.add(midScroll);
        center.add(rightScroll);
        return center;
    }

    private JPanel createBottomActionPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        btnCageProbe.setEnabled(false);
        btnCageForce.setEnabled(false);

        bottom.add(btnInspect);
        bottom.add(btnCageProbe);
        bottom.add(btnCageForce);
        bottom.add(btnNextDay);
        return bottom;
    }

    private void bindEvents() {
        actionList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = actionList.getSelectedValue();
                if (selected != null) {
                    detailArea.setText("선택한 항목: " + selected + "\n\n[조사 버튼]을 눌러 상세 기록과 키워드를 확인하세요.");
                }
            }
        });

        btnInspect.addActionListener(e -> {
            String selected = actionList.getSelectedValue();
            if (selected == null) {
                gameFrame.appendLog("먼저 조사할 항목을 선택해 주세요.");
                return;
            }

            // "E01 - ..." 에서 숫자 1~14 추출
            int evidenceId = Integer.parseInt(selected.substring(1, 3));
            model.Evidence item = new model.Evidence(
                    evidenceId, "단서", selected, selected, selected, currentDay, true
            );

            boolean added = gameFrame.getBoard().addEvidence(item);
            if (added) {
                detailArea.setText("[" + selected + "] 조사 완료!\n획득 키워드: " + gameFrame.getBoard().getKeywords());
                gameFrame.appendLog(currentDay + "일차 증거 수집 (+2점): " + selected);
            } else {
                detailArea.setText("[" + selected + "] 이미 수집한 증거입니다.");
                gameFrame.appendLog("이미 수집한 증거입니다: " + selected);
            }
            gameFrame.refreshAllAfterAction(currentDay);
        });

        btnCageProbe.addActionListener(e -> {
            gameFrame.appendLog("찻잔 옆 이쑤시개로 받침대 밑면 구멍을 눌러 열쇠 서랍을 확인합니다. (엔진 연동 예정)");
        });

        btnCageForce.addActionListener(e -> {
            gameFrame.appendLog("경고: 열쇠 없이 억지로 열면 보물이 손상될 수 있습니다. 신중히 판단하세요.");
        });

        btnNextDay.addActionListener(e -> {
            if (currentDay < 4) {
                currentDay++;
                loadSampleDataForDay(currentDay);
                gameFrame.updateStatus(currentDay, 4, 0);
                gameFrame.appendLog(currentDay + "일차로 이동했습니다.");
            } else {
                gameFrame.showCard(GameFrame.CARD_TRUTH);
                gameFrame.appendLog("4일차 조사를 마치고 최종 추리 화면으로 이동합니다.");
            }
        });
    }

    public void loadSampleDataForDay(int day) {
        this.currentDay = day;
        actionListModel.clear();
        List<String> items = new ArrayList<>();

        if (day == 1) {
            dayInfoLabel.setText("DAY 1 / 4  |  의뢰와 편지 조사");
            items.add("E01 - 의뢰인 제공 편지 세 통");
            items.add("E02 - 에드먼드 최초 진술");
            items.add("E03 - 우체국 발송 기록");
        } else if (day == 2) {
            dayInfoLabel.setText("DAY 2 / 4  |  발신인 추적");
            items.add("E04 - 소품 담당자 연락");
            items.add("E05 - 시계 수리공 연락");
            items.add("E06 - 전직 교사 연락");
            items.add("E07 - 10/15 신문 기사 조사");
        } else if (day == 3) {
            dayInfoLabel.setText("DAY 3 / 4  |  장부와 의뢰인 추궁");
            items.add("E08 - 가게 수령 장부 조사");
            items.add("E09 - 숨겨진 네 번째 편지");
            items.add("E10 - 숨겨진 다섯 번째 편지");
        } else {
            dayInfoLabel.setText("DAY 4 / 4  |  옛 극장, 새장, 재회");
            items.add("E11 - 공연·소품 인수 기록");
            items.add("E12 - 전 주인 발송 명부·메모");
            items.add("E13 - 수리 메모");
            items.add("E14 - 은제 새장 관찰");
        }

        for (String item : items) {
            actionListModel.addElement(item);
        }
        btnCageProbe.setEnabled(day == 4);
        btnCageForce.setEnabled(day == 4);
        summaryArea.setText("현재 일차: " + day + "일차\n획득 키워드: (엔진 연동 후 표시)\n플래그 상태: (엔진 연동 후 표시)");
    }

    public void refresh(int day, String statusSummary, List<String> availableActions, boolean cageAvailable) {
        this.currentDay = day;
        dayInfoLabel.setText("DAY " + day + " / 4");
        actionListModel.clear();
        if (availableActions != null) {
            for (String action : availableActions) {
                actionListModel.addElement(action);
            }
        }
        summaryArea.setText(statusSummary != null ? statusSummary : "");
        btnCageProbe.setEnabled(cageAvailable);
        btnCageForce.setEnabled(cageAvailable);
    }
}