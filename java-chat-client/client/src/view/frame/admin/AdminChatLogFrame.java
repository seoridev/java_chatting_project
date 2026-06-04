package view.frame.admin;

import javax.swing.*;
import javax.swing.table.*;

import app.Application;
import dto.request.admin.DeleteChatLogRequest;
import network.MessageSender;

import java.awt.*;
import java.util.List;

public class AdminChatLogFrame extends JFrame {

    private final String roomName;
    private JTable table;
    private DefaultTableModel model;
    private JButton refreshBtn;
    
    private JPopupMenu popup;
    private JMenuItem deleteItem;

    public AdminChatLogFrame(String roomName, List<Object[]> rows) {
        this.roomName = roomName;
        setTitle("채팅 내역 - " + roomName);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // 상단 바 (제목 + 새로고침)
        JPanel top = new JPanel(new BorderLayout());
        JLabel title = new JLabel("채팅 내역 (" + roomName + ")", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));
        refreshBtn = new JButton("새로고침");
        refreshBtn.addActionListener(e -> {
            try {
                new network.MessageSender(app.Application.socket)
                    .sendMessage(new dto.request.admin.GetChatLogsRequest(roomName));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "새로고침 요청 실패: " + ex.getMessage(),
                        "오류", JOptionPane.ERROR_MESSAGE);
            }
        });
        top.add(title, BorderLayout.CENTER);
        top.add(refreshBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // 테이블
        String[] cols = {"시간", "사용자ID", "닉네임", "유형", "메시지"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);

        // 메시지 줄바꿈 렌더러 (가독성)
        table.getColumnModel().getColumn(4).setCellRenderer(new MultiLineCellRenderer());

        add(new JScrollPane(table), BorderLayout.CENTER);
        updateRows(rows);
        
        installPopupMenu();
        updateRows(rows);

        // 닫힐 때 프레임 맵에서 제거
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) {
                app.Application.adminChatLogFrames.remove(roomName);
            }
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                app.Application.adminChatLogFrames.remove(roomName);
            }
        });
    }

    public void updateRows(List<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] r : rows) model.addRow(r);
        // 컬럼 폭 약간 조정(선택)
        table.getColumnModel().getColumn(0).setPreferredWidth(150); // 시간
        table.getColumnModel().getColumn(4).setPreferredWidth(600); // 메시지
        
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            private void showPopup(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0) table.setRowSelectionInterval(row, row);
                popup.show(e.getComponent(), e.getX(), e.getY());
            }
            @Override public void mousePressed (java.awt.event.MouseEvent e){ if (e.isPopupTrigger()) showPopup(e); }
            @Override public void mouseReleased(java.awt.event.MouseEvent e){ if (e.isPopupTrigger()) showPopup(e); }
        });
    }
    
    private void installPopupMenu() {
        popup = new JPopupMenu();
        deleteItem = new JMenuItem("채팅 삭제");
        popup.add(deleteItem);

        // 삭제 메뉴 클릭 시
        deleteItem.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;

            String ts     = String.valueOf(table.getValueAt(row, 0)); // 시간
            String userId = String.valueOf(table.getValueAt(row, 1)); // 사용자ID
            String chatMessage = String.valueOf(table.getValueAt(row, 4)); // 메시지

            // 🔥 Escape 처리
            String escapedMessage = chatMessage
                    .replace("\\", "\\\\")
                    .replace("^", "\\^")
                    .replace("|", "\\|")
                    .replace(":", "\\:");

            int confirm = JOptionPane.showConfirmDialog(this,
                    "정말 이 채팅을 삭제하시겠습니까?\n시간: " + ts + "\n사용자: " + userId,
                    "채팅 삭제 확인",
                    JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            try {
                new MessageSender(Application.socket)
                        .sendMessage(new DeleteChatLogRequest(roomName, userId, ts, escapedMessage));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "채팅 삭제 요청 실패: " + ex.getMessage(),
                        "오류", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 테이블에 마우스 리스너 추가 (우클릭 위치 행 선택 + 팝업 표시)
        
    }

    // 간단한 멀티라인 렌더러
    static class MultiLineCellRenderer extends JTextArea implements TableCellRenderer {
        public MultiLineCellRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value == null ? "" : value.toString());
            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(table.getBackground());
                setForeground(table.getForeground());
            }
            setSize(table.getColumnModel().getColumn(column).getWidth(), getPreferredSize().height);
            if (table.getRowHeight(row) != getPreferredSize().height) {
                table.setRowHeight(row, getPreferredSize().height);
            }
            return this;
        }
    }
}
