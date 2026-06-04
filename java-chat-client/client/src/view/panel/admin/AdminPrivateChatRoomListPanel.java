package view.panel.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import app.Application;
import network.MessageSender;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.List;

public class AdminPrivateChatRoomListPanel extends JPanel {

    private JTable roomTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;

    private JPopupMenu popup;
    private JMenuItem viewUsersItem;
    private JMenuItem viewLogsItem;
    private JMenuItem deleteRoomItem;

    public interface RoomActionListener { void onViewUsers(String roomName); }
    private RoomActionListener listener;
    public void setRoomActionListener(RoomActionListener l){ this.listener = l; }

    public AdminPrivateChatRoomListPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // 상단 타이틀 & 새로고침
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 245));

        JLabel title = new JLabel("일반 채팅방 목록", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        refreshButton = new JButton("새로고침");
        refreshButton.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> {
            try {
                System.out.println("[ADMIN] 일반 채팅방 목록 새로고침 요청");
                new MessageSender(Application.socket)
                        .sendMessage(new dto.request.admin.GetPrivateChatRoomsRequest());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "서버에 요청을 보낼 수 없습니다.\n" + ex.getMessage(),
                        "오류", JOptionPane.ERROR_MESSAGE);
            }
        });

        topPanel.add(title, BorderLayout.CENTER);
        topPanel.add(refreshButton, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 테이블
        String[] columns = {"방 이름", "생성일자", "참여 인원 수"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        roomTable = new JTable(tableModel);
        roomTable.setFillsViewportHeight(true);
        roomTable.setRowHeight(25);
        roomTable.getTableHeader().setReorderingAllowed(false);

        add(new JScrollPane(roomTable), BorderLayout.CENTER);

        installPopupMenu();
    }

    private void installPopupMenu() {
        popup = new JPopupMenu();
        viewUsersItem = new JMenuItem("사용자 목록 보기");
        viewLogsItem  = new JMenuItem("채팅 내역");
        deleteRoomItem = new JMenuItem("채팅방 삭제");

        popup.add(viewUsersItem);
        popup.add(viewLogsItem);
        popup.add(deleteRoomItem);

        // 사용자 목록 보기
        viewUsersItem.addActionListener(e -> {
            int row = roomTable.getSelectedRow();
            if (row < 0) return;
            String roomName = String.valueOf(roomTable.getValueAt(row, 0));
            if (listener != null) listener.onViewUsers(roomName);
        });

        // 채팅 내역 보기
        viewLogsItem.addActionListener(e -> {
            int row = roomTable.getSelectedRow();
            if (row < 0) return;
            String roomName = String.valueOf(roomTable.getValueAt(row, 0));
            try {
                new MessageSender(Application.socket)
                        .sendMessage(new dto.request.admin.GetChatLogsRequest(roomName));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "채팅 내역 요청 실패: " + ex.getMessage(),
                        "오류", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 채팅방 삭제
        deleteRoomItem.addActionListener(e -> {
            int row = roomTable.getSelectedRow();
            if (row < 0) return;

            String roomName = String.valueOf(roomTable.getValueAt(row, 0));
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "정말 '" + roomName + "' 채팅방을 삭제하시겠습니까?\n" +
                            "(모든 채팅 로그와 멤버 정보도 함께 삭제됩니다.)",
                    "채팅방 삭제 확인",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm != JOptionPane.YES_OPTION) return;

            try {
                new network.MessageSender(app.Application.socket)
                        .sendMessage(new dto.request.admin.DeleteChatRoomRequest(roomName));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "삭제 요청 실패: " + ex.getMessage(),
                        "오류", JOptionPane.ERROR_MESSAGE);
            }
        });

        roomTable.addMouseListener(new java.awt.event.MouseAdapter() {
            private void showPopup(MouseEvent e){
                int row = roomTable.rowAtPoint(e.getPoint());
                if (row >= 0) roomTable.setRowSelectionInterval(row, row);
                popup.show(e.getComponent(), e.getX(), e.getY());
            }
            @Override public void mousePressed(MouseEvent e){ if (e.isPopupTrigger()) showPopup(e); }
            @Override public void mouseReleased(MouseEvent e){ if (e.isPopupTrigger()) showPopup(e); }
        });
    }

    /** 서버에서 받아온 일반 채팅방 데이터 반영 */
    public void updatePrivateChatRoomList(List<Object[]> roomData) {
        tableModel.setRowCount(0);
        for (Object[] row : roomData) tableModel.addRow(row);
    }

    public JButton getRefreshButton() { return refreshButton; }
    public JTable getRoomTable() { return roomTable; }
}
