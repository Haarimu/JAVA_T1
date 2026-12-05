package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import model.Evidence;

public class InspectPanel extends JPanel {
    private static final Map<String, String> CLUE_TEXTS = Map.ofEntries(
            Map.entry("E01", "의뢰인이 가져온 편지 세 통입니다. 해마다 다른 발신인 이름으로 도착한 기록이 남아 있습니다."),
            Map.entry("E02", "에드먼드의 최초 진술입니다. 편지 뒤에 숨겨진 보물이 있을 것이라 믿고 찾아왔다고 말합니다."),
            Map.entry("E03", "우체국 발송 기록입니다. 매년 특정 시기에 맞춰 발송된 흔적이 확인됩니다."),
            Map.entry("E04", "소품 담당자 연락 기록입니다. 과거 극장 무대 소품과 은제 새장에 대한 이야기가 나옵니다."),
            Map.entry("E05", "시계 수리공 연락 기록입니다. 정교한 잠금장치나 새장 구조와 관련된 단서가 있습니다."),
            Map.entry("E06", "전직 교사 연락 기록입니다. 옛 극장과 관련된 인물들의 기억과 인연이 이어집니다."),
            Map.entry("E07", "10월 15일 신문 기사입니다. 과거 극장 공연과 그날의 사건에 관한 기사가 실려 있습니다."),
            Map.entry("E08", "가게 수령 장부입니다. 물품이 오간 날짜와 기록을 통해 숨겨진 정황을 파악할 수 있습니다."),
            Map.entry("E09", "숨겨진 네 번째 편지입니다. 세 통의 편지 뒤에 감춰져 있던 또 다른 메시지가 담겨 있습니다."),
            Map.entry("E10", "숨겨진 다섯 번째 편지입니다. 약속의 끝과 모임에 관한 결정적인 단서가 들어 있습니다."),
            Map.entry("E11", "공연·소품 인수 기록입니다. 극장 폐관 전후로 소품들이 누구에게 넘어갔는지 적혀 있습니다."),
            Map.entry("E12", "전 주인 발송 명부·메모입니다. 매년 편지를 부치게 된 경위와 메모가 남아 있습니다."),
            Map.entry("E13", "수리 메모입니다. 새장 받침대와 열쇠 서랍 구조에 대한 메모가 적혀 있습니다."),
            Map.entry("E14", "은제 새장 관찰 기록입니다. 찻잔 옆 이쑤시개와 받침대 밑면 구멍 등 세부 흔적을 살핍니다.")
    );

    private final GameFrame gameFrame;

    private final JLabel clueTitleLabel = new JLabel("<단서 이름>");
    private final JTextArea clueBodyArea = new JTextArea(12, 50);
    private final JPanel clueHotspotPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
    private final JButton btnBackToRoom = new JButton("메인으로 돌아가기");

    private String currentItemLabel = "";

    public InspectPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        clueTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        clueTitleLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        clueBodyArea.setEditable(false);
        clueBodyArea.setLineWrap(true);
        clueBodyArea.setWrapStyleWord(true);
        clueBodyArea.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JScrollPane bodyScroll = new JScrollPane(clueBodyArea);
        bodyScroll.setBorder(BorderFactory.createTitledBorder("단서 내용"));

        clueHotspotPanel.setBorder(BorderFactory.createTitledBorder("단서 조각 (마우스 가까이 대면 하이라이트 · 클릭 시 수집)"));

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.add(btnBackToRoom);

        JPanel southGroup = new JPanel(new BorderLayout(4, 6));
        southGroup.add(clueHotspotPanel, BorderLayout.CENTER);
        southGroup.add(bottomBar, BorderLayout.SOUTH);

        add(clueTitleLabel, BorderLayout.NORTH);
        add(bodyScroll, BorderLayout.CENTER);
        add(southGroup, BorderLayout.SOUTH);

        btnBackToRoom.addActionListener(e -> gameFrame.showCard(GameFrame.CARD_ROOM));
    }

    public void openItem(String itemLabel, int day) {
        this.currentItemLabel = itemLabel != null ? itemLabel : "";
        String code = extractCode(this.currentItemLabel);
        String body = CLUE_TEXTS.getOrDefault(
                code,
                this.currentItemLabel + "에 대한 조사 내용입니다. 단서 조각을 클릭해 수집해 보세요."
        );

        clueTitleLabel.setText("<" + this.currentItemLabel + ">");
        clueBodyArea.setText("[" + day + "일차 조사]\n\n" + body);
        rebuildClueChips(this.currentItemLabel, code, day);
    }

    private String extractCode(String label) {
        if (label == null || label.isBlank()) {
            return "";
        }
        return label.split("-")[0].trim();
    }

    private void rebuildClueChips(String itemLabel, String code, int day) {
        clueHotspotPanel.removeAll();
        if (!code.isBlank()) {
            String[] chips = { code + " 단서 조각", "핵심 키워드 수집" };
            for (String chipText : chips) {
                JButton chip = new JButton(chipText);
                chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                chip.setFocusPainted(false);

                Color normalBg = chip.getBackground();
                Color hoverBg = new Color(255, 238, 173);

                chip.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        chip.setBackground(hoverBg);
                        chip.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        chip.setBackground(normalBg);
                        chip.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                    }

                    @Override
                    public void mouseClicked(MouseEvent e) {
                        collectEvidence(itemLabel, code, day);
                    }
                });
                clueHotspotPanel.add(chip);
            }
        }
        clueHotspotPanel.revalidate();
        clueHotspotPanel.repaint();
    }

    private void collectEvidence(String selected, String code, int day) {
        int evidenceId = Integer.parseInt(code.substring(1, 3));
        Evidence item = new Evidence(
                evidenceId, "단서", selected, selected, selected, day, true
        );
        boolean added = gameFrame.getBoard().addEvidence(item);
        if (added) {
            clueBodyArea.append("\n\n[수집 완료] " + selected + " / 현재 키워드: " + gameFrame.getBoard().getKeywords());
            gameFrame.appendLog(day + "일차 증거 수집 (+2점): " + selected);
        } else {
            clueBodyArea.append("\n\n[이미 수집됨] " + selected);
            gameFrame.appendLog("이미 수집한 증거입니다: " + selected);
        }
        gameFrame.refreshAllAfterAction();
    }
}