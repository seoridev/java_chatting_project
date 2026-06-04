package view.panel;

import app.Application;
import dto.request.EnterChatRequest;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class InvitePanel extends JPanel {

    private final JTextField inviteIdField = new JTextField(15);
    private final JButton inviteBtn = new JButton("초대");
    private final String chatRoomName;

    public InvitePanel(String chatRoomName) {
        this.chatRoomName = chatRoomName;

        setBackground(new Color(254, 232, 0));
        setLayout(new FlowLayout(FlowLayout.LEFT, 8, 10));

        JLabel label = new JLabel("초대할 아이디:");
        add(label);

        add(inviteIdField);

        add(inviteBtn);

        // 버튼 클릭 시 초대 요청
        inviteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String targetId = inviteIdField.getText().trim();
                if (targetId.isEmpty()) {
                    JOptionPane.showMessageDialog(
                            InvitePanel.this,
                            "아이디를 입력하세요.",
                            "오류",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                // 초대 실행: EnterChatRequest 재사용
                Application.sender.sendMessage(new EnterChatRequest(chatRoomName, targetId));
                JOptionPane.showMessageDialog(
                        InvitePanel.this,
                        targetId + "님을 초대했습니다.",
                        "초대 완료",
                        JOptionPane.INFORMATION_MESSAGE
                );

                inviteIdField.setText("");
            }
        });
    }
}
