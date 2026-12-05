package ui;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MainRoomPanel extends JPanel {
    private static final Map<Integer, List<String>> DAY_INVESTIGATIONS = Map.of(
            1, List.of(
                    "E02 - 최초 진술",
                    "E01 - 편지 세 통",
                    "E03 - 우편 기록"
            ),
            2, List.of(
                    "E04 - 소품 담당자",
                    "E05 - 시계 수리공",
                    "E06 - 전직 교사",
                    "E07 - 신문"
            ),
            3, List.of(
                    "E08 - 장부",
                    "E09 - 네 번째 편지",
                    "E10 - 다섯 번째 편지"
            ),
            4, List.of(
                    "E11 - 공연·인수 기록",
                    "E12 - 발송 명부·메모",
                    "E13 - 수리 메모",
                    "E14 - 새장 관찰"
            )
    );

    private final GameFrame gameFrame;

    private final JLabel roomGuideLabel = new JLabel("", SwingConstants.CENTER);
    private final JButton btnHotspotBoard = new JButton("추리보드 영역 (클릭 시 이동)");
    private final JButton btnHotspotNextDay = new JButton("다음날 이동 영역 (클릭 시 이동)");
    private final JPanel investigationButtonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));

    public MainRoomPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(createRoomStageArea(), BorderLayout.CENTER);
        add(createBottomInvestigationBar(), BorderLayout.SOUTH);

        bindEvents();
        refreshRoom();
    }

    private JPanel createRoomStageArea() {
        JPanel stage = new JPanel(new BorderLayout(8, 8));
        stage.setBorder(BorderFactory.createTitledBorder("메인 공간 (방/현장 뼈대)"));

        stage.add(roomGuideLabel, BorderLayout.NORTH);

        JPanel hotspotRow = new JPanel(new GridLayout(1, 2, 12, 12));
        btnHotspotBoard.setPreferredSize(new Dimension(220, 140));
        btnHotspotNextDay.setPreferredSize(new Dimension(220, 140));

        btnHotspotBoard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnHotspotNextDay.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        hotspotRow.add(btnHotspotBoard);
        hotspotRow.add(btnHotspotNextDay);

        stage.add(hotspotRow, BorderLayout.CENTER);
        return stage;
    }

    private JPanel createBottomInvestigationBar() {
        JPanel bottomWrapper = new JPanel(new BorderLayout());
        bottomWrapper.setBorder(BorderFactory.createTitledBorder("오늘 조사할 항목"));
        bottomWrapper.add(investigationButtonsPanel, BorderLayout.CENTER);
        return bottomWrapper;
    }

    private void bindEvents() {
        btnHotspotBoard.addActionListener(e -> gameFrame.showCard(GameFrame.CARD_BOARD));

        btnHotspotNextDay.addActionListener(e -> {
            int current = gameFrame.getCurrentDay();
            if (current < 4) {
                gameFrame.setCurrentDay(current + 1);
                gameFrame.refreshAllAfterAction();
                refreshRoom();
                gameFrame.appendLog(gameFrame.getCurrentDay() + "일차로 이동했습니다.");
            } else {
                gameFrame.appendLog("4일차 일정을 마치고 최종 추리로 이동합니다.");
                gameFrame.showCard(GameFrame.CARD_TRUTH);
            }
        });
    }

    public void refreshRoom() {
        int day = gameFrame.getCurrentDay();
        roomGuideLabel.setText("현재 DAY " + day + " — 추리보드/다음날 이동 또는 아래 조사 항목을 선택하세요.");
        btnHotspotNextDay.setText(day < 4 ? "다음날 (DAY " + (day + 1) + ")로" : "최종 추리 이동");

        investigationButtonsPanel.removeAll();
        List<String> items = DAY_INVESTIGATIONS.getOrDefault(day, List.of());
        for (String item : items) {
            JButton btnItem = new JButton(item);
            btnItem.addActionListener(e -> {
                gameFrame.openDayInvestigation(item);
            });
            investigationButtonsPanel.add(btnItem);
        }

        investigationButtonsPanel.revalidate();
        investigationButtonsPanel.repaint();
    }

}