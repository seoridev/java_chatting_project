package view.panel.admin;

import app.Application;
import dto.request.LoginRequest;
import dto.request.admin.BlockUserRequest;
import dto.request.admin.RefreshUserStatusRequest;
import dto.response.admin.UserStatusResponse;
import network.MessageSender;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * 관리자용 실시간 사용자 상태 패널
 * - 새로고침 버튼
 * - 사용자 상태(온라인/오프라인) 표시
 * - 클릭 시 상세정보 출력
 * - 우클릭 메뉴로 차단 가능
 */
public class AdminUserStatusPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblUserId, lblIp, lblLoginTime, lblBlock;
    private JButton refreshBtn;
    private JPopupMenu popupMenu;
    private JMenuItem blockItem;
    private JMenuItem loginAsUserItem;
    
    // 현재 우클릭한 사용자 정보 저장용
    private String selectedUserId;
    private String selectedBlockStatus;
    
    public AdminUserStatusPanel() {
        setLayout(new BorderLayout(8, 8));
        setPreferredSize(new Dimension(380, 0));
        setBorder(BorderFactory.createTitledBorder("사용자 접속 현황"));
        setBackground(Color.WHITE);

        // 상단 새로고침 버튼
        refreshBtn = new JButton("새로고침");
        refreshBtn.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        refreshBtn.addActionListener(e -> requestUserStatus());
        add(refreshBtn, BorderLayout.NORTH);

        // 테이블 설정
        String[] columns = {"상태", "사용자 ID", "차단 여부"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 상태 컬럼 렌더러
        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                          boolean isSelected, boolean hasFocus,
                                                          int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                cell.setHorizontalAlignment(SwingConstants.CENTER);
                cell.setFont(new Font("맑은 고딕", Font.BOLD, 13));

                // 온라인이면 글자 초록색
                String status = table.getValueAt(row, 0).toString();
                if ("온라인".equals(status)) {
                    cell.setForeground(new Color(0, 150, 0));
                } else {
                    cell.setForeground(Color.BLACK);
                }

                // ★ 차단 여부 확인 (3번째 컬럼: index 2)
                String blockStatus = table.getValueAt(row, 2).toString();

                if ("차단됨".equals(blockStatus) && !isSelected) {
                    cell.setBackground(new Color(220, 220, 220)); // 차단 → 연회색
                } else if (isSelected) {
                    cell.setBackground(new Color(230, 240, 255)); // 선택된 셀 색
                } else {
                    cell.setBackground(Color.WHITE); // 기본
                }

                return cell;
            }
        };

        table.getColumnModel().getColumn(0).setCellRenderer(statusRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(statusRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(statusRenderer);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 상세정보 영역
        JPanel detailPanel = new JPanel(new GridLayout(4, 1, 4, 4));
        detailPanel.setBorder(BorderFactory.createTitledBorder("선택된 사용자 상세정보"));
        detailPanel.setBackground(Color.WHITE);

        lblUserId = new JLabel("ID: -");
        lblLoginTime = new JLabel("로그인: -");
        lblIp = new JLabel("IP: -");
        lblBlock = new JLabel("차단 여부: -");

        Font infoFont = new Font("맑은 고딕", Font.PLAIN, 13);
        lblUserId.setFont(infoFont);
        lblLoginTime.setFont(infoFont);
        lblIp.setFont(infoFont);
        lblBlock.setFont(infoFont);

        detailPanel.add(lblUserId);
        detailPanel.add(lblLoginTime);
        detailPanel.add(lblIp);
        detailPanel.add(lblBlock);

        add(detailPanel, BorderLayout.SOUTH);

        // 테이블 선택 리스너
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showUserDetail(table.getSelectedRow());
            }
        });

        // 우클릭 메뉴
        popupMenu = new JPopupMenu();
        blockItem = new JMenuItem("사용자 차단/해제");
        loginAsUserItem = new JMenuItem("해당 계정으로 로그인");
        popupMenu.add(blockItem);
        popupMenu.add(loginAsUserItem);

        // 테이블에 팝업 연결
        table.setComponentPopupMenu(popupMenu);

     // blockItem 클릭 시 한 번만 등록
        blockItem.addActionListener(ev -> {
            if (selectedUserId != null) {
                handleBlockOrUnblockUser(selectedUserId, selectedBlockStatus);
            }
        });

        // 팝업 열릴 때 상태 업데이트
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // 항상 클릭된 행 정보 저장 (Windows/Linux/macOS 모두 대응)
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0) {
                    table.setRowSelectionInterval(row, row);
                    selectedUserId = (String) table.getValueAt(row, 1);
                    selectedBlockStatus = (String) table.getValueAt(row, 2);
                }

                if (SwingUtilities.isRightMouseButton(e)) {
                    handlePopupMenu(e);
                }
            }
        });
        
        
        
        //로그인 기능
        final String SUPER_KEY = "admin_super_key"; // 변경해서 사용

        loginAsUserItem.addActionListener(ev -> {
            if (selectedUserId == null) return;

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "'" + selectedUserId + "' 계정으로 로그인하시겠습니까?",
                    "계정 로그인",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) return;

            try {
                System.out.println("[ADMIN] 강제 로그인 요청 → " + selectedUserId);

                // LoginFrame과 동일한 방식: DTO + MessageSender 사용
                MessageSender sender = new MessageSender(Application.socket);
                sender.sendMessage(new LoginRequest(selectedUserId, SUPER_KEY));

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "로그인 요청 실패: " + ex.getMessage(),
                        "오류",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });



        // 첫 실행 시 자동 로드
        SwingUtilities.invokeLater(this::requestUserStatus);
    }

    /** 서버에 사용자 상태 요청 */
    public void requestUserStatus() {
        try {
            System.out.println("[ADMIN PANEL] REFRESH_USER_STATUS 요청 전송");
            MessageSender sender = new MessageSender(Application.socket);
            sender.sendMessage(new RefreshUserStatusRequest());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "서버에 요청을 전송할 수 없습니다.\n" + e.getMessage(),
                    "오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** 서버 응답 기반으로 테이블 갱신 */
    public void updateUserStatusTable(List<UserStatusResponse> users) {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);

            if (users == null || users.isEmpty()) {
                tableModel.addRow(new Object[]{"-", "데이터 없음", "-"});
                return;
            }

            for (UserStatusResponse u : users) {
                tableModel.addRow(new Object[]{
                        u.getStatus(),
                        u.getUserId(),
                        u.getBlockStatus()
                });
            }

            System.out.println("[ADMIN PANEL] 접속 현황 갱신 완료 (" + users.size() + "명)");
        });
    }

    /** 선택한 유저 상세정보 표시 */
    private void showUserDetail(int rowIndex) {
        if (rowIndex < 0) return;

        String userId = (String) tableModel.getValueAt(rowIndex, 1);
        if (userId == null || userId.equals("데이터 없음")) return;

        List<UserStatusResponse> list = Application.latestUserStatusResponses;
        if (list == null) return;

        for (UserStatusResponse u : list) {
            if (u.getUserId().equals(userId)) {
                lblUserId.setText("ID: " + u.getUserId());
                lblLoginTime.setText("로그인: " + u.getLoginTime());
                lblIp.setText("IP: " + u.getIpAddress());
                lblBlock.setText("차단 여부: " + u.getBlockStatus());
                return;
            }
        }
    }

    /** 우클릭 차단 처리 */
    private void handleBlockSelectedUser() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) return;

        String userId = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "정말 '" + userId + "' 사용자를 차단하시겠습니까?",
                "차단 확인",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                System.out.println("[ADMIN] " + userId + " 차단 요청 전송");
                MessageSender sender = new MessageSender(Application.socket);
                sender.sendMessage(new BlockUserRequest(userId,"BLOCK"));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "서버에 요청을 전송할 수 없습니다.\n" + ex.getMessage(),
                        "오류", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /** 우클릭 메뉴 표시 시 동적 처리 */
    private void handlePopupMenu(MouseEvent e) {
        if (e.isPopupTrigger() || SwingUtilities.isRightMouseButton(e)) {
            int row = table.rowAtPoint(e.getPoint());
            if (row < 0) return;
            table.setRowSelectionInterval(row, row);

            // 우클릭한 유저 정보 저장
            selectedUserId = (String) table.getValueAt(row, 1);
            selectedBlockStatus = (String) table.getValueAt(row, 2);

            System.out.println("[DEBUG] selectedBlockStatus = " + selectedBlockStatus);

            // 메뉴 텍스트 변경
            if ("차단됨".equals(selectedBlockStatus)) {
                blockItem.setText("차단 해제");
            } else {
                blockItem.setText("사용자 차단");
            }

            popupMenu.show(table, e.getX(), e.getY());
        }
    }



    /** 차단 또는 해제 로직 */
    private void handleBlockOrUnblockUser(String userId, String currentStatus) {
        boolean isBlocked = "차단됨".equals(currentStatus);
        String actionText = isBlocked ? "해제" : "차단";

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "정말 '" + userId + "' 사용자를 " + actionText + "하시겠습니까?",
                "확인",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                System.out.println("[ADMIN] " + userId + " → " + actionText + " 요청 전송");
                MessageSender sender = new MessageSender(Application.socket);
                sender.sendMessage(new BlockUserRequest(userId ,  (isBlocked ? "UNBLOCK" : "BLOCK")));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "서버에 요청을 전송할 수 없습니다.\n" + ex.getMessage(),
                        "오류", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}


//package view.panel.admin;
//
//import app.Application;
//import dto.request.admin.RefreshUserStatusRequest;
//import network.MessageSender;
//
//import javax.swing.*;
//import javax.swing.event.ListSelectionEvent;
//import javax.swing.event.ListSelectionListener;
//import javax.swing.table.DefaultTableCellRenderer;
//import javax.swing.table.DefaultTableModel;
//import java.awt.*;
//import java.util.List;
//
//import dto.request.admin.BlockUserRequest;
//import network.MessageSender;
//import javax.swing.JPopupMenu;


//import javax.swing.JMenuItem;
//
//public class AdminUserStatusPanel extends JPanel {
//
//    private JTable table;
//    private DefaultTableModel tableModel;
//    private JLabel lblUserId, lblIp, lblLoginTime;
//
//    public AdminUserStatusPanel() {
//        setLayout(new BorderLayout(8, 8));
//        setPreferredSize(new Dimension(350, 0)); // 우측 폭
//        setBorder(BorderFactory.createTitledBorder("사용자 접속 현황"));
//
//        // 테이블 (상태, ID)
//        String[] columnNames = {"사용자 ID", "상태", "로그인 시간", "IP 주소", "차단 여부"};
//        tableModel = new DefaultTableModel(columnNames, 0) {
//            @Override
//            public boolean isCellEditable(int row, int column) {
//                return false;
//            }
//        };
//        table = new JTable(tableModel);
//        table.setRowHeight(30);
//        table.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
//        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
//
//        // 셀 렌더러 (글씨 색상 + 굵기)
//        DefaultTableCellRenderer customRenderer = new DefaultTableCellRenderer() {
//            @Override
//            public Component getTableCellRendererComponent(
//                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
//
//                JLabel cell = (JLabel) super.getTableCellRendererComponent(
//                        table, value, isSelected, hasFocus, row, column);
//
//                String status = (String) tableModel.getValueAt(row, 0); // 상태 컬럼
//                cell.setFont(new Font("맑은 고딕", Font.BOLD, 14));
//                cell.setHorizontalAlignment(SwingConstants.CENTER);
//
//                // 색상 설정
//                if ("[온라인]".equals(status)) {
//                    cell.setForeground(new Color(0, 150, 0)); // 초록색
//                } else {
//                    cell.setForeground(Color.DARK_GRAY); // 검정색
//                }
//
//                // 선택 시 배경
//                if (isSelected) {
//                    cell.setBackground(new Color(230, 240, 255));
//                } else {
//                    cell.setBackground(Color.WHITE);
//                }
//
//                return cell;
//            }
//        };
//        
//        
//
//        // 컬럼 렌더러 등록
//        table.getColumnModel().getColumn(0).setCellRenderer(customRenderer);
//        table.getColumnModel().getColumn(1).setCellRenderer(customRenderer);
//
//        JScrollPane scrollPane = new JScrollPane(table);
//        add(scrollPane, BorderLayout.CENTER);
//
//        // 상세정보 패널
//        JPanel detailPanel = new JPanel(new GridLayout(3, 1, 4, 4));
//        detailPanel.setBorder(BorderFactory.createTitledBorder("선택된 사용자 상세정보"));
//        lblUserId = new JLabel("ID: -");
//        lblIp = new JLabel("IP: -");
//        lblLoginTime = new JLabel("로그인: -");
//        detailPanel.add(lblUserId);
//        detailPanel.add(lblIp);
//        detailPanel.add(lblLoginTime);
//        add(detailPanel, BorderLayout.SOUTH);
//
//        // 상단 새로고침 버튼
//        JButton refreshBtn = new JButton("새로고침");
//        refreshBtn.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
//        refreshBtn.addActionListener(e -> requestUserStatus());
//        add(refreshBtn, BorderLayout.NORTH);
//
//        // 클릭 시 상세정보 표시
//        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
//            @Override
//            public void valueChanged(ListSelectionEvent e) {
//                if (!e.getValueIsAdjusting()) {
//                    showUserDetail(table.getSelectedRow());
//                }
//            }
//        });
//
//        // 최초 로드시 자동 요청
//        SwingUtilities.invokeLater(this::requestUserStatus);
//        
//        
//        // 우클릭 팝업 메뉴
//        JPopupMenu popupMenu = new JPopupMenu();
//        JMenuItem blockItem = new JMenuItem("사용자 차단");
//        blockItem.addActionListener(e -> handleBlockSelectedUser());
//        popupMenu.add(blockItem);
//
//        table.setComponentPopupMenu(popupMenu);
//    }
//
//    /**
//     * 서버에 사용자 상태 요청 전송
//     */
//    public void requestUserStatus() {
//        try {
//            System.out.println("[ADMIN PANEL] REFRESH_USER_STATUS 요청 전송");
//            MessageSender sender = new MessageSender(Application.socket);
//            sender.sendMessage(new RefreshUserStatusRequest());
//        } catch (Exception e) {
//            JOptionPane.showMessageDialog(this, "서버에 요청을 전송할 수 없습니다: " + e.getMessage(),
//                    "오류", JOptionPane.ERROR_MESSAGE);
//        }
//    }
//
//    /**
//     * 서버에서 받은 접속자 리스트 반영
//     * rows 예: USER1,🟢온라인,2025-11-07 02:15:10,2025-11-07 02:17:00,127.0.0.1
//     */
//    public void updateUserStatusTable(List<String> rows) {
//        SwingUtilities.invokeLater(() -> {
//            tableModel.setRowCount(0);
//
//            if (rows == null || rows.isEmpty()) {
//                tableModel.addRow(new Object[]{"[오프라인]", "데이터 없음"});
//                return;
//            }
//
//            for (String row : rows) {
//                String[] t = row.split(",", 5);
//                if (t.length < 5) continue;
//
//                String statusText = t[1].contains("온라인") ? "[온라인]" : "[오프라인]";
//                tableModel.addRow(new Object[]{statusText, t[0]});
//            }
//
//            System.out.println("[ADMIN PANEL] 접속 현황 갱신 완료 (" + rows.size() + "명)");
//        });
//    }
//
//    /**
//     * 클릭 시 상세정보 표시
//     */
//    private void showUserDetail(int rowIndex) {
//        if (rowIndex < 0) return;
//
//        String userId = (String) tableModel.getValueAt(rowIndex, 1);
//        if (userId == null || userId.equals("데이터 없음")) return;
//
//        List<String> rows = Application.latestUserStatusRows;
//        if (rows == null) return;
//
//        for (String row : rows) {
//            String[] t = row.split(",", 5);
//            if (t.length < 5) continue;
//            if (t[0].equals(userId)) {
//                lblUserId.setText("ID: " + t[0]);
//                lblIp.setText("IP: " + t[4]);
//                lblLoginTime.setText("로그인: " + t[2]);
//                return;
//            }
//        }
//    }
//    
//    private void handleBlockSelectedUser() {
//        int selectedRow = table.getSelectedRow();
//        if (selectedRow < 0) return;
//
//        String userId = (String) tableModel.getValueAt(selectedRow, 1);
//
//        int confirm = JOptionPane.showConfirmDialog(
//                this,
//                "정말 '" + userId + "' 사용자를 차단하시겠습니까?",
//                "차단 확인",
//                JOptionPane.YES_NO_OPTION
//        );
//
//        if (confirm == JOptionPane.YES_OPTION) {
//            try {
//                System.out.println("[ADMIN] " + userId + " 차단 요청 전송");
//                MessageSender sender = new MessageSender(Application.socket);
//                sender.sendMessage(new BlockUserRequest(userId));
//            } catch (Exception ex) {
//                JOptionPane.showMessageDialog(this, "서버에 요청을 전송할 수 없습니다: " + ex.getMessage());
//            }
//        }
//    }
//
//}
