// view.panel.admin.AdminTrashUserListPanel
package view.panel.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

import app.Application;
import dto.request.admin.AdminRestoreUserRequest;
import dto.request.admin.AdminDeleteUserPermanentRequest;
import dto.request.admin.AdminDeleteAllTrashRequest;
import network.MessageSender;

public class AdminTrashUserListPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    private JButton refreshButton;
    private JButton deleteAllButton;

    private JPopupMenu popup;
    private JMenuItem restoreItem;
    private JMenuItem deleteItem;

    public AdminTrashUserListPanel() {

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // 상단
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(245,245,245));

        JLabel title = new JLabel("휴지통 회원 목록", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
        refreshButton = new JButton("새로고침");
        refreshButton.addActionListener(e -> requestTrashList());

        deleteAllButton = new JButton("전체 삭제");
        deleteAllButton.addActionListener(e -> deleteAllTrash());

        rightBtns.add(refreshButton);
        rightBtns.add(deleteAllButton);

        top.add(title, BorderLayout.CENTER);
        top.add(rightBtns, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // 테이블
        String[] cols = {
                "아이디", "이름", "닉네임", "이메일", "성별",
                "생일", "휴대폰번호", "주소", "상세주소",
                "우편번호", "상태메시지"
        };

        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // 휴지통에서는 수정 불가
            }
        };

        table = new JTable(model);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);

        installPopupMenu();

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void installPopupMenu() {
        popup = new JPopupMenu();
        restoreItem = new JMenuItem("복원");
        deleteItem = new JMenuItem("영구 삭제");

        restoreItem.addActionListener(e -> restoreSelected());
        deleteItem.addActionListener(e -> deleteSelected());

        popup.add(restoreItem);
        popup.add(deleteItem);

        table.addMouseListener(new MouseAdapter() {
            private void showPopup(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0) {
                    table.setRowSelectionInterval(row, row);
                    popup.show(e.getComponent(), e.getX(), e.getY());
                }
            }

            @Override public void mousePressed(MouseEvent e) { if (e.isPopupTrigger()) showPopup(e); }
            @Override public void mouseReleased(MouseEvent e) { if (e.isPopupTrigger()) showPopup(e); }
        });
    }

    private void restoreSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        String userId = String.valueOf(model.getValueAt(row, 0));

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "'" + userId + "' 사용자를 복원하시겠습니까?",
                "복원 확인",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            new MessageSender(Application.socket)
                    .sendMessage(new AdminRestoreUserRequest(userId));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "복원 요청 실패:\n" + e.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        String userId = String.valueOf(model.getValueAt(row, 0));

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "'" + userId + "' 사용자를 영구 삭제하시겠습니까?\n(복구 불가)",
                "영구 삭제 확인",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            new MessageSender(Application.socket)
                    .sendMessage(new AdminDeleteUserPermanentRequest(userId));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "영구 삭제 요청 실패:\n" + e.getMessage());
        }
    }

    private void deleteAllTrash() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "휴지통의 모든 사용자를 영구 삭제하시겠습니까?\n(복구 불가)",
                "전체 삭제 확인",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            new MessageSender(Application.socket)
                    .sendMessage(new AdminDeleteAllTrashRequest());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "전체 삭제 요청 실패:\n" + e.getMessage());
        }
    }

    public void requestTrashList() {
        try {
            new MessageSender(Application.socket)
                    .sendMessage(new dto.request.admin.AdminGetTrashUsersRequest());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "휴지통 목록 요청 실패:\n" + e.getMessage());
        }
    }

    public void updateTrashList(List<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] r : rows) {
            model.addRow(r);
        }
    }
}
