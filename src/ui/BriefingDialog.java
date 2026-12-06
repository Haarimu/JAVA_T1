package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/** 시작 화면에서 쓰는 '사건 브리핑' 팝업. 확인 버튼을 누를 때까지 show()가 끝나지 않는다. */
public final class BriefingDialog {
    private static final Color BG = new Color(34, 21, 12);
    private static final Color BG_TEXT = new Color(24, 15, 9);
    private static final Color TEXT = new Color(244, 231, 204);
    private static final Color TITLE = new Color(248, 232, 198);
    private static final Color GOLD = new Color(176, 132, 72);

    private BriefingDialog() {}

    public static void show(Component parent, String text) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dlg = new JDialog(owner, "사건 브리핑", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JLabel head = new JLabel("탐정님, 현재 상황을 공유드리겠습니다.");
        head.setFont(new Font("Serif", Font.BOLD, 19));
        head.setForeground(TITLE);

        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("SansSerif", Font.PLAIN, 14));
        area.setMargin(new Insets(14, 18, 14, 18));
        area.setBackground(BG_TEXT);
        area.setForeground(TEXT);
        area.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(GOLD, 1));
        scroll.setPreferredSize(new Dimension(620, 360));

        JButton ok = new JButton("흥미로운 사건이군");
        ok.setFont(new Font("SansSerif", Font.BOLD, 14));
        ok.setBackground(new Color(246, 228, 192));
        ok.setForeground(new Color(42, 25, 13));
        ok.setFocusPainted(false);
        ok.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(196, 148, 72), 2),
                BorderFactory.createEmptyBorder(7, 20, 7, 20)));
        ok.addActionListener(e -> dlg.dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        bottom.setOpaque(false);
        bottom.add(ok);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(BG);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GOLD, 2),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)));
        root.add(head, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.getRootPane().setDefaultButton(ok);
        dlg.pack();
        dlg.setLocationRelativeTo(parent);
        dlg.setVisible(true);
    }
}