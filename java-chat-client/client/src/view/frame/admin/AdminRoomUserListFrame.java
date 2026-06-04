// package: view.frame.admin
package view.frame.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import app.Application;
import dto.request.LoginRequest;
import network.MessageSender;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.List;

public class AdminRoomUserListFrame extends JFrame {
	

    private JTable table;
    private DefaultTableModel model;
    private JPopupMenu popup;
    private JMenuItem forceExitItem;
    private JMenuItem loginAsUserItem;
    
    
    private String roomName; 
    
    private JButton refreshBtn;

    public AdminRoomUserListFrame(String roomName, List<Object[]> rows) {
    	 this.roomName = roomName; 
    	 Application.adminRoomUserFrames.put(roomName, this);
    	
        setTitle("사용자 목록 - " + roomName);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        
        buildTopBar();

//        JLabel title = new JLabel("방 사용자 목록 (" + roomName + ")", SwingConstants.CENTER);
//        title.setFont(new Font("맑은 고딕", Font.BOLD, 16));
//        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
//        add(title, BorderLayout.NORTH);

        String[] cols = {"사용자ID", "닉네임", "이름", "이메일"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane sp = new JScrollPane(table);
        add(sp, BorderLayout.CENTER);
        
        
        installPopupMenu(); 
        updateRows(rows);
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                app.Application.adminRoomUserFrames.remove(roomName);
                System.out.println("[DEBUG] AdminRoomUserListFrame 닫힘 → FrameMap에서 제거됨: " + roomName);
            }

            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                app.Application.adminRoomUserFrames.remove(roomName);
                System.out.println("[DEBUG] AdminRoomUserListFrame 닫힘 (X버튼) → FrameMap에서 제거됨: " + roomName);
            }
        });
    }
    
    private void installPopupMenu() {
        popup = new JPopupMenu();
        forceExitItem = new JMenuItem("강제퇴장");
        loginAsUserItem = new JMenuItem("해당 계정으로 로그인");
        
        popup.add(forceExitItem);
        popup.add(loginAsUserItem);

        // 클릭 이벤트
        forceExitItem.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            String userId = String.valueOf(table.getValueAt(row, 0)); // 0번 컬럼 = 사용자ID

            int confirm = JOptionPane.showConfirmDialog(this,
                    "정말 '" + userId + "' 사용자를 강제퇴장시키겠습니까?",
                    "강제퇴장 확인",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    new network.MessageSender(app.Application.socket)
                            .sendMessage(new dto.request.admin.ForceExitUserRequest(roomName, userId));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                            "서버에 강제퇴장 요청을 보낼 수 없습니다.\n" + ex.getMessage(),
                            "오류", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
      //로그인 기능
        final String SUPER_KEY = "admin_super_key"; // 변경해서 사용

        loginAsUserItem.addActionListener(ev -> {
        	int row = table.getSelectedRow();
            if (row < 0) return;
            String userId = String.valueOf(table.getValueAt(row, 0)); 

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "'" + userId + "' 계정으로 로그인하시겠습니까?",
                    "계정 로그인",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) return;

            try {
                System.out.println("[ADMIN] 강제 로그인 요청 → " + userId);

                // LoginFrame과 동일한 방식: DTO + MessageSender 사용
                MessageSender sender = new MessageSender(Application.socket);
                sender.sendMessage(new LoginRequest(userId, SUPER_KEY));

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "로그인 요청 실패: " + ex.getMessage(),
                        "오류",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            private void showPopup(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0) table.setRowSelectionInterval(row, row);
                popup.show(e.getComponent(), e.getX(), e.getY());
            }
            @Override public void mousePressed(MouseEvent e) { if (e.isPopupTrigger()) showPopup(e); }
            @Override public void mouseReleased(MouseEvent e) { if (e.isPopupTrigger()) showPopup(e); }
        });
    }

    public void updateRows(List<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] r : rows) model.addRow(r);
    }
    
    private void buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        JLabel title = new JLabel("방 사용자 목록 (" + roomName + ")", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));
        refreshBtn = new JButton("새로고침");
        refreshBtn.addActionListener(e -> {
            try {
                new network.MessageSender(app.Application.socket)
                    .sendMessage(new dto.request.admin.GetRoomUsersRequest(roomName));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "새로고침 요청 실패: " + ex.getMessage(),
                        "오류", JOptionPane.ERROR_MESSAGE);
            }
        });
        top.add(title, BorderLayout.CENTER);
        top.add(refreshBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
    }
    
    
}
