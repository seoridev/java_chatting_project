// client: view.dialog.EmoticonSelectDialog
package view.dialog;

import dto.response.emoticon.EmoticonListResponse;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class EmoticonSelectDialog extends JDialog {

    private EmoticonListResponse.Row selected;

    public EmoticonSelectDialog(Frame owner,
                                List<EmoticonListResponse.Row> list) {
        super(owner, "이모티콘 선택", true);

        setLayout(new BorderLayout());

        JPanel grid = new JPanel(new GridLayout(0, 4, 8, 8)); // 4열 그리드
        grid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        grid.setBackground(Color.WHITE);

        for (EmoticonListResponse.Row r : list) {
            JLabel iconLabel = new JLabel();
            iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
            iconLabel.setVerticalAlignment(SwingConstants.CENTER);

            if (r.base64 != null && !r.base64.isEmpty()) {
                try {
                    byte[] bytes = java.util.Base64.getDecoder().decode(r.base64);
                    ImageIcon icon = new ImageIcon(bytes);
                    Image img = icon.getImage().getScaledInstance(
                            200, 200, Image.SCALE_SMOOTH);
                    iconLabel.setIcon(new ImageIcon(img));
                } catch (Exception ignore) {
                    iconLabel.setText(r.name);
                }
            } else {
                iconLabel.setText(r.name);
            }

            iconLabel.setBorder(BorderFactory.createLineBorder(new Color(230,230,230)));
            iconLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            iconLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    selected = r;
                    dispose();
                }
            });

            grid.add(iconLabel);
        }

        add(new JScrollPane(grid), BorderLayout.CENTER);

        JButton cancelBtn = new JButton("취소");
        cancelBtn.addActionListener(e -> {
            selected = null;
            dispose();
        });

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(cancelBtn);

        add(south, BorderLayout.SOUTH);

        setSize(600, 400);
    }

    public EmoticonListResponse.Row getSelected() {
        return selected;
    }
}
