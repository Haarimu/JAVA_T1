package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import model.Evidence;

public class InspectPanel extends JPanel {
    private static final Map<String, String> CLUE_TEXTS = new LinkedHashMap<>();
    private static final Map<String, List<String>> CLUE_HOTSPOTS = new LinkedHashMap<>();
    private static final Map<String, String> CLUE_BG_MAP = new LinkedHashMap<>();

    static {
        CLUE_TEXTS.put("E01_1",
                "[첫 번째 편지]\n"
                        + "10월 14일\n"
                        + "골동품 가게 주인에게.\n\n"
                        + "그 물건은 아직 그곳에 있습니까?\n"
                        + "무대 조명이 꺼진 뒤에도 그 자리만큼은 늘 조용했지요.\n\n"
                        + "— 전 극장 소품 담당자 올림");
        CLUE_HOTSPOTS.put("E01_1", List.of("그 물건은 아직 그곳에 있습니까?", "전 극장 소품 담당자"));

        CLUE_TEXTS.put("E01_2",
                "[두 번째 편지]\n"
                        + "10월 14일\n"
                        + "골동품 가게 주인에게.\n\n"
                        + "그 물건은 아직 그곳에 있습니까?\n"
                        + "톱니가 맞물리듯 해마다 이 날이 오면 마음이 먼저 움직입니다.\n\n"
                        + "— 시계 수리공 올림");
        CLUE_HOTSPOTS.put("E01_2", List.of("그 물건은 아직 그곳에 있습니까?", "시계 수리공"));

        CLUE_TEXTS.put("E01_3",
                "[세 번째 편지]\n"
                        + "10월 14일\n"
                        + "골동품 가게 주인에게.\n\n"
                        + "그 물건은 아직 그곳에 있습니까?\n"
                        + "잊지 않고 건네준 차례 덕분에 오늘도 한 줄을 적습니다.\n\n"
                        + "— 전직 교사 올림");
        CLUE_HOTSPOTS.put("E01_3", List.of("그 물건은 아직 그곳에 있습니까?", "전직 교사"));
        CLUE_TEXTS.put("E02",
                "\"편지 뒤에 숨겨진 게 분명 있을 겁니다.\"\n"
                        + "가게 주인 에드먼드는 팔짱을 낀 채 창밖을 바라보며 말했다.\n"
                        + "\"해마다 똑같은 문장으로 편지가 오는데, 그냥 안부 묻자고 이 수고를 할 리가 없잖아요.\"");
        CLUE_HOTSPOTS.put("E02", List.of("편지 뒤에 숨겨진 게 분명 있을 겁니다.", "해마다 똑같은 문장으로 편지가 오는데"));

        CLUE_TEXTS.put("E03",
                "[항구 우체국 야간 접수 원부]\n"
                        + "일시: 매년 10월 14일 21:40\n"
                        + "수취인: 항구 골목 골동품 가게\n"
                        + "특이사항: 발신인 성명과 필체는 매년 상이하나 발송일(10월 14일)은 변함없음.");
        CLUE_HOTSPOTS.put("E03", List.of("10월 14일", "발신인 성명과 필체는 매년 상이"));

        CLUE_TEXTS.put("E04",
                "\"은제 새장은 백조좌 무대 위에서 늘 빛나던 물건이었어요.\n"
                        + "내 차례가 됐을 때 10월 14일에 맞춰 편지를 부쳤을 뿐입니다. 다음 사람이 누군지는 미리 정해져 있었죠.\"\n"
                        + "— 소품 담당자 진술 메모");
        CLUE_HOTSPOTS.put("E04", List.of("은제 새장은 백조좌 무대 위에서 늘 빛나던 물건", "다음 사람이 누군지는 미리 정해져 있었죠."));

        CLUE_TEXTS.put("E05",
                "\"새장 받침대 바닥 쪽에 작은 구멍과 열쇠 서랍 장치를 손봐둔 적이 있어요.\n"
                        + "편지를 이어가는 건 그 시절을 기억하는 사람들의 약속이었으니까요.\"\n"
                        + "— 시계 수리공 진술 메모");
        CLUE_HOTSPOTS.put("E05", List.of("작은 구멍과 열쇠 서랍 장치", "그 시절을 기억하는 사람들의 약속"));

        CLUE_TEXTS.put("E06",
                "\"누군가에게 무언가를 뺏으려던 게 아니에요.\n"
                        + "10월 14일만 되면 그 시절 사람들이 서로 무사한지 확인하고 싶었을 뿐이에요.\"\n"
                        + "— 전직 교사 진술 메모");
        CLUE_HOTSPOTS.put("E06", List.of("서로 무사한지 확인하고 싶었을 뿐이에요."));

        CLUE_TEXTS.put("E07",
                "[항구 주보 · 문화면 스크랩]\n"
                        + "10월 14일\n"
                        + "백조좌 극장, 마지막 공연 <새가 떠난 자리> 성황리 막 내려.\n"
                        + "노후화로 문을 닫는 극장의 마지막 무대에는 은제 새장이 함께 올랐다.");
        CLUE_HOTSPOTS.put("E07", List.of("10월 14일", "마지막 공연 <새가 떠난 자리>"));

        CLUE_TEXTS.put("E08",
                "[가게 수령·보관 장부]\n"
                        + "10월 14일 도착 편지 — 총 5건 기록됨.\n"
                        + "(1~3번째 항목 옆에 체크 표시, 4~5번째 항목 비고란에 주인장 자필 메모 흔적)");
        CLUE_HOTSPOTS.put("E08", List.of("총 5건 기록됨", "주인장 자필 메모 흔적"));

        CLUE_TEXTS.put("E09",
                "10월 14일\n"
                        + "에드먼드에게.\n\n"
                        + "그 물건은 아직 그곳에 있습니까?\n"
                        + "네가 찾던 보물 지도는 어디에도 없습니다. 다만 우리가 함께 보낸 시간이 아직 거기 남아 있을 뿐입니다.\n\n"
                        + "— 이름을 남기지 않은 발신인");
        CLUE_HOTSPOTS.put("E09", List.of("네가 찾던 보물 지도는 어디에도 없습니다.", "우리가 함께 보낸 시간이 아직 거기 남아 있을 뿐입니다."));

        CLUE_TEXTS.put("E10",
                "10월 14일\n"
                        + "그곳에 모일 모두에게.\n\n"
                        + "이제 긴 약속을 마무리하려고 합니다.\n"
                        + "그 물건은 아직 그곳에 있습니까?\n"
                        + "오늘 밤, 오래된 극장에서 다시 만나요. 끝을 함께 맺읍시다.\n\n"
                        + "— 엘리너 올림");
        CLUE_HOTSPOTS.put("E10", List.of("이제 긴 약속을 마무리하려고 합니다.", "오래된 극장에서 다시 만나요.", "엘리너"));

        CLUE_TEXTS.put("E11",
                "[백조좌 소품·비품 인수인계서]\n"
                        + "인수자: 구 골동품 가게 주인\n"
                        + "인수 품목: 은제 새장 외 무대 소품 일체. \"극장이 사라져도 기억까지 묻지는 말자\"는 인수 메모 첨부.");
        CLUE_HOTSPOTS.put("E11", List.of("구 골동품 가게 주인", "은제 새장 외 무대 소품 일체"));

        CLUE_TEXTS.put("E12",
                "[전 가게 주인 수첩 메모]\n"
                        + "10월 14일.\n"
                        + "순서를 정해 편지를 띄우기로 했다. 누군가 먼저 묻고, 누군가 답하며, 언젠가 멈출 날이 오면 그때는 다 함께 웃으며 끝내기로.");
        CLUE_HOTSPOTS.put("E12", List.of("순서를 정해 편지를 띄우기로 했다.", "다 함께 웃으며 끝내기로."));

        CLUE_TEXTS.put("E13",
                "[수리공 메모 조각]\n"
                        + "받침대 밑면의 작은 구멍을 얇은 막대(이쑤시개 등)로 누르면 숨겨진 서랍이 열리도록 세공해 둠.");
        CLUE_HOTSPOTS.put("E13", List.of("받침대 밑면의 작은 구멍", "숨겨진 서랍이 열리도록 세공"));

        CLUE_TEXTS.put("E14",
                "[은제 새장 관찰 기록]\n"
                        + "가게 한켠에 놓인 은제 새장.\n"
                        + "찻잔 옆 이쑤시개로 받침대 밑면 구멍을 누르자 작은 서랍이 열렸고, 안에는 마지막 공연 날 함께 찍은 단체사진이 접혀 있었다.");
        CLUE_HOTSPOTS.put("E14", List.of("마지막 공연 날 함께 찍은 단체사진"));
        CLUE_BG_MAP.put("E01_1", "resources/letter1_bg.png");
        CLUE_BG_MAP.put("E01_2", "resources/letter2_bg.png");
        CLUE_BG_MAP.put("E01_3", "resources/letter3_bg.png");
        CLUE_BG_MAP.put("E02", "resources/first.png");
        CLUE_BG_MAP.put("E03", "resources/post.png");
        CLUE_BG_MAP.put("E04", "resources/per1.png");
        CLUE_BG_MAP.put("E05", "resources/clock.png");
        CLUE_BG_MAP.put("E06", "resources/teacher.png");
        CLUE_BG_MAP.put("E07", "resources/news.png");
        CLUE_BG_MAP.put("E08", "resources/money_book.png");
        CLUE_BG_MAP.put("E09", "resources/forth_letter.png");
        CLUE_BG_MAP.put("E10", "resources/fifth_letter.png");
        CLUE_BG_MAP.put("E11", "resources/receipt.png");
        CLUE_BG_MAP.put("E12", "resources/before_owner_memo.png");
        CLUE_BG_MAP.put("E13", "resources/bird_1.png");
        CLUE_BG_MAP.put("E14", "resources/bird_2.png");

    }


    private static class HotspotSpan {
        final int start;
        final int end;
        final String phrase;

        HotspotSpan(int start, int end, String phrase) {
            this.start = start;
            this.end = end;
            this.phrase = phrase;
        }
    }

    private final GameFrame gameFrame;

    private final JLabel clueTitleLabel = new JLabel("<단서 이름>");
    private final JLabel hintLabel = new JLabel("문서 속 핵심 구절에 마우스를 올리면 밑줄이 표시됩니다. 클릭해서 단서를 수집하세요.");
    private final JTextPane clueTextPane = new JTextPane();
    private final JButton btnBackToRoom = new JButton("현장으로 돌아가기");
    private final JButton btnBackToLetters = new JButton("편지 세 통으로");
    private final JButton btnOpenNotebook = new JButton("수집한 단서 확인");

    private final List<HotspotSpan> currentSpans = new ArrayList<>();
    private HotspotSpan hoveredSpan = null;

    private String currentItemLabel = "";
    private String currentCode = "";
    private int currentDay = 1;
    private static final ClueHighlightManager highlightManager =
            new ClueHighlightManager();
    private Image currentBgImage;

    public InspectPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        clueTitleLabel.setFont(new Font("Serif", Font.BOLD, 18));
        clueTitleLabel.setForeground(new Color(248, 232, 198));

        hintLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hintLabel.setForeground(new Color(224, 198, 152));

        JPanel topHeader = new JPanel(new BorderLayout(4, 4));
        topHeader.setOpaque(false);
        topHeader.add(clueTitleLabel, BorderLayout.NORTH);
        topHeader.add(hintLabel, BorderLayout.SOUTH);

        clueTextPane.setEditable(false);
        clueTextPane.setFont(new Font("SansSerif", Font.PLAIN, 15));
        clueTextPane.setMargin(new java.awt.Insets(14, 18, 14, 18));
        clueTextPane.setOpaque(false);
        clueTextPane.setBackground(new Color(0, 0, 0, 0));

        javax.swing.JViewport translucentViewport = new javax.swing.JViewport() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(255,252,245,205));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        translucentViewport.setOpaque(false);
        translucentViewport.setView(clueTextPane);

        JScrollPane bodyScroll = new JScrollPane();
        bodyScroll.setViewport(translucentViewport);
        bodyScroll.setOpaque(false);
        bodyScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(184, 136, 72), 1),
                "단서 내용",
                0,
                0,
                new Font("SansSerif", Font.BOLD, 12),
                new Color(242, 212, 156)
        ));



        btnBackToRoom.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnBackToRoom.setBackground(new Color(246, 232, 202));
        btnBackToRoom.setForeground(new Color(42, 26, 14));
        btnBackToRoom.setFocusPainted(false);
        btnBackToRoom.setContentAreaFilled(false);
        btnBackToRoom.setOpaque(true);
        btnBackToRoom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(184, 136, 72), 2),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));

        btnBackToLetters.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnBackToLetters.setBackground(new Color(246, 232, 202));
        btnBackToLetters.setForeground(new Color(42, 26, 14));
        btnBackToLetters.setFocusPainted(false);
        btnBackToLetters.setContentAreaFilled(false);
        btnBackToLetters.setOpaque(true);
        btnBackToLetters.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBackToLetters.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(184, 136, 72), 2),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
        btnBackToLetters.setVisible(false);
        btnBackToLetters.addActionListener(e -> gameFrame.showCard(GameFrame.CARD_THREE_LETTERS));
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setOpaque(false);
        bottomBar.add(btnBackToRoom);
        bottomBar.add(btnBackToLetters);


        add(topHeader, BorderLayout.NORTH);
        add(bodyScroll, BorderLayout.CENTER);
        add(bottomBar, BorderLayout.SOUTH);

        bindTextInteractions();
        btnBackToRoom.addActionListener(e -> gameFrame.showCard(GameFrame.CARD_ROOM));
    }
    private void updateBackgroundForCode(String code) {
        String path = CLUE_BG_MAP.getOrDefault(code, "resources/office_bg.png");
        ImageIcon icon = new ImageIcon(path);
        currentBgImage = (icon.getIconWidth() > 0) ? icon.getImage() : null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int w = getWidth();
        int h = getHeight();

        if (currentBgImage != null) {
            g2.drawImage(currentBgImage, 0, 0, w, h, this);
            g2.setColor(new Color(14, 9, 5,50));
            g2.fillRect(0, 0, w, h);
        } else {
            g2.setColor(new Color(34, 22, 14));
            g2.fillRect(0, 0, w, h);
        }
        g2.dispose();
    }

    private void bindTextInteractions() {
        clueTextPane.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int pos = clueTextPane.viewToModel2D(e.getPoint());
                HotspotSpan hit = findSpanAt(pos);
                if (hit != hoveredSpan) {
                    hoveredSpan = hit;
                    clueTextPane.setCursor(hit != null
                            ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                            : Cursor.getDefaultCursor());
                    applySpanStyles();
                }
            }
        });

        clueTextPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveredSpan != null) {
                    hoveredSpan = null;
                    clueTextPane.setCursor(Cursor.getDefaultCursor());
                    applySpanStyles();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int pos = clueTextPane.viewToModel2D(e.getPoint());
                HotspotSpan hit = findSpanAt(pos);
                if (hit != null) {
                    collectCurrentClue(hit);
                }
            }
        });
    }

    private HotspotSpan findSpanAt(int pos) {
        if (pos < 0) {
            return null;
        }
        for (HotspotSpan span : currentSpans) {
            if (pos >= span.start && pos < span.end) {
                return span;
            }
        }
        return null;
    }

    public void openItem(String itemLabel, int day) {
        this.currentItemLabel = itemLabel != null ? itemLabel : "";
        this.currentCode = extractCode(this.currentItemLabel);

        this.currentDay = day;
        this.hoveredSpan = null;
        this.currentSpans.clear();

        updateBackgroundForCode(currentCode);
        boolean isThreeLetterItem = "E01_1".equals(currentCode)
                || "E01_2".equals(currentCode)
                || "E01_3".equals(currentCode);
        btnBackToLetters.setVisible(isThreeLetterItem);

        String body = CLUE_TEXTS.getOrDefault(
                currentCode,
                this.currentItemLabel + "에 대한 조사 기록입니다."
        );
        String fullText = "[" + day + "일차 조사]\n\n" + body;

        clueTitleLabel.setText("<" + this.currentItemLabel + ">");
        clueTextPane.setText(fullText);
        clueTextPane.setCaretPosition(0);
        gameFrame.recordInspectedClue(currentCode, this.currentItemLabel, day, fullText);

        List<String> phrases = CLUE_HOTSPOTS.getOrDefault(currentCode, List.of());
        for (String phrase : phrases) {
            int searchFrom = 0;
            while (searchFrom < fullText.length()) {
                int idx = fullText.indexOf(phrase, searchFrom);
                if (idx == -1) {
                    break;
                }
                currentSpans.add(new HotspotSpan(idx, idx + phrase.length(), phrase));
                searchFrom = idx + phrase.length();
            }
        }

        applySpanStyles();
    }

    private void applySpanStyles() {
        StyledDocument doc = clueTextPane.getStyledDocument();
        clueTextPane.getHighlighter().removeAllHighlights();

        SimpleAttributeSet clearBg = new SimpleAttributeSet();
        clearBg.addAttribute(StyleConstants.Background, new Color(0, 0, 0, 0));
        doc.setCharacterAttributes(0, doc.getLength(), clearBg, false);

        SimpleAttributeSet normalStyle = new SimpleAttributeSet();
        StyleConstants.setForeground(normalStyle, new Color(42, 26, 14));
        StyleConstants.setUnderline(normalStyle, false);
        StyleConstants.setBold(normalStyle, false);
        doc.setCharacterAttributes(0, doc.getLength(), normalStyle, false);

        for (HotspotSpan span : currentSpans) {
            SimpleAttributeSet attr = new SimpleAttributeSet();
            if (span == hoveredSpan) {
                StyleConstants.setBackground(attr, new Color(255, 235, 145));
                StyleConstants.setUnderline(attr, true);
                StyleConstants.setBold(attr, true);
                StyleConstants.setForeground(attr, new Color(120, 60, 0));
            } else if (highlightManager.isCollected(
                    currentCode, span.start, span.end, span.phrase)) {
                StyleConstants.setBackground(attr, new Color(214, 238, 212));
                StyleConstants.setUnderline(attr, true);
            } else {
                StyleConstants.setForeground(attr, new Color(45, 75, 130));
            }
            doc.setCharacterAttributes(span.start, span.end - span.start, attr, false);
        }
        clueTextPane.repaint();
    }

    private void collectCurrentClue(HotspotSpan clickedSpan) {
        gameFrame.recordCollectedPhrase(currentCode, clickedSpan.phrase);
        int evidenceId = parseEvidenceId(currentCode);
        if (evidenceId <= 0) {
            return;
        }

        boolean alreadyClickedThisSpan = highlightManager.isCollected(
                currentCode,
                clickedSpan.start,
                clickedSpan.end,
                clickedSpan.phrase
        );

        highlightManager.collect(
                currentCode,
                clickedSpan.start,
                clickedSpan.end,
                clickedSpan.phrase
        );

        applySpanStyles();

        Evidence item = new Evidence(
                evidenceId, "단서", currentItemLabel, currentItemLabel, currentItemLabel, currentDay, true
        );
        boolean added = gameFrame.getBoard().addEvidence(item);

        if (!alreadyClickedThisSpan && added) {
            gameFrame.appendLog(currentDay + "일차 증거 수집 (+2점): [" + clickedSpan.phrase + "] → " + currentItemLabel);
        } else if (!alreadyClickedThisSpan) {
            gameFrame.appendLog("단서 조각 확인: [" + clickedSpan.phrase + "] (" + currentItemLabel + ")");
        } else {
            gameFrame.appendLog("이미 확인한 단서 조각입니다: [" + clickedSpan.phrase + "]");
        }
        gameFrame.refreshAllAfterAction();
    }

    private String extractCode(String label) {
        if (label == null || label.isBlank()) {
            return "";
        }
        return label.split("-")[0].trim();
    }

    private int parseEvidenceId(String code) {
        if (code == null || code.length() < 3) {
            return -1;
        }
        try {
            return Integer.parseInt(code.substring(1, 3));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}