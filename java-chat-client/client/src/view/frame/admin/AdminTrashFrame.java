// view.frame.admin.AdminTrashFrame
package view.frame.admin;

import javax.swing.*;
import java.awt.*;

import app.Application;
import dto.request.admin.AdminGetTrashUsersRequest;
import network.MessageSender;
import view.panel.admin.AdminTrashUserListPanel;

public class AdminTrashFrame extends JFrame {

    private AdminTrashUserListPanel trashPanel;

    public AdminTrashFrame() {
        setTitle("휴지통 - 삭제된 회원");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE); // 닫아도 앱 종료는 X

        trashPanel = new AdminTrashUserListPanel();
        add(trashPanel, BorderLayout.CENTER);

        Application.adminTrashFrame = this;
    }

    public void requestTrashList() {
        try {
            new MessageSender(Application.socket)
                    .sendMessage(new AdminGetTrashUsersRequest());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "휴지통 목록 요청 실패:\n" + e.getMessage());
        }
    }

    public AdminTrashUserListPanel getTrashPanel() {
        return trashPanel;
    }
}
