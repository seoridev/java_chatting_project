package view.panel.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.List;

public class AdminChatRoomListPanel extends JPanel {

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

    
    public AdminChatRoomListPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // 상단 타이틀 & 새로고침 버튼
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 245));

        JLabel title = new JLabel("전체 채팅방 목록", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        refreshButton = new JButton("새로고침");
        refreshButton.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> {
            try {
                System.out.println("[ADMIN] 전체 채팅방 목록 새로고침 요청");
                new network.MessageSender(app.Application.socket)
                        .sendMessage(new dto.request.admin.GetAllChatRoomsRequest());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "서버에 새로고침 요청을 보낼 수 없습니다.\n" + ex.getMessage(),
                        "오류", JOptionPane.ERROR_MESSAGE);
            }
        });


        topPanel.add(title, BorderLayout.CENTER);
        topPanel.add(refreshButton, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 테이블 구성
        String[] columns = {"방 이름", "방장", "생성일자", "참여 인원 수"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 수정 불가
            }
        };

        roomTable = new JTable(tableModel);
        roomTable.setFillsViewportHeight(true);
        roomTable.setRowHeight(25);
        roomTable.getTableHeader().setReorderingAllowed(false); // 컬럼 순서 변경 방지

        JScrollPane scrollPane = new JScrollPane(roomTable);
        add(scrollPane, BorderLayout.CENTER);
        
        installPopupMenu();
    }
    
    private void installPopupMenu() {
        popup = new JPopupMenu();
        viewUsersItem = new JMenuItem("사용자 목록 보기");
        popup.add(viewUsersItem);
        
        viewLogsItem = new JMenuItem("채팅 내역");
        popup.add(viewLogsItem);
        
        deleteRoomItem = new JMenuItem("채팅방 삭제"); 
        popup.add(deleteRoomItem);

        viewUsersItem.addActionListener(e -> {
            int row = roomTable.getSelectedRow();
            if (row < 0) return;
            String roomName = String.valueOf(roomTable.getValueAt(row, 0)); // 0번 컬럼=방 이름
            if (listener != null) listener.onViewUsers(roomName);
        });
        
        viewLogsItem.addActionListener(e -> {
            int row = roomTable.getSelectedRow();
            if (row < 0) return;
            String roomName = String.valueOf(roomTable.getValueAt(row, 0));
            try {
                new network.MessageSender(app.Application.socket)
                    .sendMessage(new dto.request.admin.GetChatLogsRequest(roomName));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "채팅 내역 요청 실패: " + ex.getMessage(),
                        "오류", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        deleteRoomItem.addActionListener(e -> {
            int row = roomTable.getSelectedRow();
            if (row < 0) return;

            String roomName = String.valueOf(roomTable.getValueAt(row, 0));

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "정말 '" + roomName + "' 채팅방을 삭제하시겠습니까?\n" +
                            "(모든 채팅 로그와 멤버 정보가 함께 삭제됩니다.)",
                    "채팅방 삭제 확인",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm != JOptionPane.YES_OPTION) return;

            try {
                new network.MessageSender(app.Application.socket)
                        .sendMessage(new dto.request.admin.DeleteChatRoomRequest(roomName));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "채팅방 삭제 요청을 서버에 보낼 수 없습니다.\n" + ex.getMessage(),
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

    /**
     * 서버에서 받아온 채팅방 데이터를 테이블에 반영
     * @param roomData 각 행: [방 이름, 방장, 생성일자, 참여 인원 수]
     */
    public void updateChatRoomList(List<Object[]> roomData) {
        tableModel.setRowCount(0); // 기존 데이터 초기화
        for (Object[] row : roomData) {
            tableModel.addRow(row);
        }
    }

    /** 새로고침 버튼 반환 */
    public JButton getRefreshButton() {
        return refreshButton;
    }

    /** JTable 반환 (이벤트 처리용) */
    public JTable getRoomTable() {
        return roomTable;
    }

}
