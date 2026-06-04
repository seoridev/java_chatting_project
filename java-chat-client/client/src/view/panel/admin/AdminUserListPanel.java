package view.panel.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.Application;
import dto.request.admin.AdminAddUserRequest;
import dto.request.admin.AdminUpdateUserRequest;
import dto.request.admin.AdminMoveUserToTrashRequest;
import dto.request.admin.GetAllUsersRequest;
import network.MessageSender;
import view.frame.admin.AdminTrashFrame;

public class AdminUserListPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    private JButton refreshButton;
    private JButton addButton;
    private JButton trashButton;

    private JTextField searchField;
    private JButton searchButton;
    private JComboBox<String> searchTypeBox; // 🔥 추가: 검색 기준

    private JPopupMenu popup;
    private JMenuItem moveToTrashItem;

    // 이미 존재하는 사용자 ID 목록
    private Set<String> knownUserIds = new HashSet<>();

    public AdminUserListPanel() {

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // --------------------- 상단 영역 ---------------------
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(245,245,245));

        JLabel title = new JLabel("전체 사용자 관리", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));

        // 🔥 왼쪽 패널: + 버튼
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        leftPanel.setOpaque(false);
        addButton = new JButton("+");
        addButton.addActionListener(e -> addEmptyRow());
        leftPanel.add(addButton);

        // 🔥 오른쪽 패널: 검색 기준 / 검색 / 새로고침 / 휴지통
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
        searchPanel.setOpaque(false);

        searchTypeBox = new JComboBox<>(new String[]{"아이디", "이름", "닉네임"}); // 🔥 기준 추가
        searchField = new JTextField(12);

        searchButton = new JButton("검색");
        searchButton.addActionListener(e -> searchUser());

        refreshButton = new JButton("새로고침");
        refreshButton.addActionListener(e -> requestUserList());

        trashButton = new JButton("휴지통");
        trashButton.addActionListener(e -> openTrashFrame());

        searchPanel.add(searchTypeBox);  // 🔥 기준 드롭다운 추가
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);
        searchPanel.add(trashButton);

        // 상단 전체 조립
        top.add(leftPanel, BorderLayout.WEST);
        top.add(title, BorderLayout.CENTER);
        top.add(searchPanel, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // --------------------- 테이블 ---------------------
        String[] cols = {
                "아이디", "이름", "닉네임", "이메일", "성별",
                "생일", "휴대폰번호", "주소", "상세주소",
                "우편번호", "상태메시지"
        };

        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                if (col == 0) {
                    String v = (String)getValueAt(row, 0);
                    return v == null || v.isEmpty();
                }
                return true;
            }
        };

        table = new JTable(model);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);

        table.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    e.consume();
                    processInsertOrUpdate();
                }
            }
        });

        installPopupMenu();

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    // --------------------- 휴지통 프레임 ---------------------
    private void openTrashFrame() {
        if (Application.adminTrashFrame == null) {
            Application.adminTrashFrame = new AdminTrashFrame();
        }
        Application.adminTrashFrame.setVisible(true);
        Application.adminTrashFrame.requestTrashList();
    }

    // --------------------- 팝업 메뉴 ---------------------
    private void installPopupMenu() {
        popup = new JPopupMenu();
        moveToTrashItem = new JMenuItem("회원정보 삭제(휴지통으로 이동)");
        moveToTrashItem.addActionListener(e -> moveSelectedUserToTrash());
        popup.add(moveToTrashItem);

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

    private void moveSelectedUserToTrash() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        String userId = get(row, 0);
        if (userId.isEmpty()) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "'" + userId + "' 사용자를 휴지통으로 이동하시겠습니까?",
                "확인",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            new MessageSender(Application.socket)
                    .sendMessage(new AdminMoveUserToTrashRequest(userId));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "휴지통 이동 요청 실패:\n" + ex.getMessage());
        }
    }

    // --------------------- 서버 목록 요청 ---------------------
    public void requestUserList() {
        try {
            new MessageSender(Application.socket)
                    .sendMessage(new GetAllUsersRequest());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "서버 요청 실패:\n" + ex.getMessage());
        }
    }

    // --------------------- 검색 기능 ---------------------
    private void searchUser() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "검색어를 입력하세요.");
            return;
        }

        // 🔥 검색 기준 선택
        String type = (String) searchTypeBox.getSelectedItem();
        int colIndex = switch (type) {
            case "아이디" -> 0;
            case "이름" -> 1;
            case "닉네임" -> 2;
            default -> 0;
        };

        for (int i = 0; i < model.getRowCount(); i++) {
            String value = String.valueOf(model.getValueAt(i, colIndex));
            if (value.equalsIgnoreCase(keyword)) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                JOptionPane.showMessageDialog(this, "사용자를 찾았습니다.");
                return;
            }
        }

        JOptionPane.showMessageDialog(this, "사용자를 찾을 수 없습니다.");
    }

    // --------------------- 빈 행 추가 ---------------------
    private void addEmptyRow() {
        model.addRow(new Object[]{
                "", "", "", "", "", "", "", "", "", "", ""
        });

        int last = model.getRowCount() - 1;
        table.changeSelection(last, 0, false, false);
        table.editCellAt(last, 0);
    }

    // --------------------- INSERT / UPDATE ---------------------
    private void processInsertOrUpdate() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        String userId = get(row, 0);
        if (userId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "아이디를 입력하세요.");
            return;
        }

        String name          = get(row, 1);
        String nickname      = get(row, 2);
        String email         = get(row, 3);
        String gender        = get(row, 4);
        String birthday      = get(row, 5);
        String phone         = get(row, 6);
        String address       = get(row, 7);
        String addressDetail = get(row, 8);
        String postNumber    = get(row, 9);
        String statusMessage = get(row,10);

        if (!gender.equalsIgnoreCase("M") && !gender.equalsIgnoreCase("F")) {
            JOptionPane.showMessageDialog(this, "성별은 M 또는 F만 가능합니다.");
            return;
        }

        if (!birthday.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "생일 형식은 YYYY-MM-DD 이어야 합니다.");
            return;
        }

        boolean isInsert = !knownUserIds.contains(userId);

        if (isInsert) {
            sendInsertUser(
                    userId, name, nickname, email, gender,
                    birthday, phone, address, addressDetail,
                    postNumber, statusMessage
            );
            knownUserIds.add(userId);
        } else {
            sendUpdateUser(
                    userId, name, nickname, email, gender,
                    birthday, phone, address, addressDetail,
                    postNumber, statusMessage
            );
        }
    }

    private void sendInsertUser(String userId, String name, String nickname, String email,
                                String gender, String birthday, String phone,
                                String address, String detail, String postNumber,
                                String statusMessage) {

        try {
            AdminAddUserRequest req = new AdminAddUserRequest(
                    userId, name, nickname, email, gender,
                    birthday, phone, address, detail, postNumber, statusMessage
            );

            new MessageSender(Application.socket).sendMessage(req);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "추가 요청 실패:\n" + e.getMessage());
        }
    }

    private void sendUpdateUser(String userId, String name, String nickname, String email,
                                String gender, String birthday, String phone,
                                String address, String detail, String postNumber,
                                String statusMessage) {

        try {
            AdminUpdateUserRequest req = new AdminUpdateUserRequest(
                    userId, name, nickname, email, gender,
                    birthday, phone, address, detail, postNumber, statusMessage
            );

            new MessageSender(Application.socket).sendMessage(req);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "수정 요청 실패:\n" + e.getMessage());
        }
    }

    private String get(int row, int col) {
        Object v = model.getValueAt(row, col);
        return v == null ? "" : v.toString().trim();
    }

    public void updateUserList(List<Object[]> rows) {
        model.setRowCount(0);
        knownUserIds.clear();

        for (Object[] r : rows) {
            model.addRow(r);
            if (r[0] != null) knownUserIds.add(r[0].toString());
        }
    }
}



//package view.panel.admin;
//
//import javax.swing.*;
//import javax.swing.table.DefaultTableModel;
//import java.awt.*;
//import java.awt.event.*;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Set;
//
//import app.Application;
//import dto.request.admin.AdminAddUserRequest;
//import dto.request.admin.AdminUpdateUserRequest;
//import dto.request.admin.AdminMoveUserToTrashRequest;
//import dto.request.admin.GetAllUsersRequest;
//import network.MessageSender;
//import view.frame.admin.AdminTrashFrame;
//
//public class AdminUserListPanel extends JPanel {
//
//    private JTable table;
//    private DefaultTableModel model;
//
//    private JButton refreshButton;
//    private JButton addButton;
//    private JButton trashButton;
//
//    private JTextField searchField;
//    private JButton searchButton;
//
//    private JPopupMenu popup;
//    private JMenuItem moveToTrashItem;
//
//    // 이미 존재하는 사용자 ID 목록
//    private Set<String> knownUserIds = new HashSet<>();
//
//    public AdminUserListPanel() {
//
//        setLayout(new BorderLayout());
//        setBackground(Color.WHITE);
//
//        // --------------------- 상단 영역 ---------------------
//        
//     // --------------------- 상단 영역 ---------------------
//        JPanel top = new JPanel(new BorderLayout());
//        top.setBackground(new Color(245,245,245));
//
//        JLabel title = new JLabel("전체 사용자 관리", SwingConstants.CENTER);
//        title.setFont(new Font("맑은 고딕", Font.BOLD, 16));
//        title.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));
//
//
//        // 🔥 왼쪽 패널: + 버튼만
//        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
//        leftPanel.setOpaque(false);
//        addButton = new JButton("+");
//        addButton.addActionListener(e -> addEmptyRow());
//        leftPanel.add(addButton);
//
//
//        // 🔥 오른쪽 패널: 검색창 / 검색 / 새로고침 / 휴지통
//        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
//        searchPanel.setOpaque(false);
//
//        searchField = new JTextField(12);
//        searchButton = new JButton("검색");
//        searchButton.addActionListener(e -> searchUser());
//
//        refreshButton = new JButton("새로고침");
//        refreshButton.addActionListener(e -> requestUserList());
//
//        trashButton = new JButton("휴지통");
//        trashButton.addActionListener(e -> openTrashFrame());
//
//        // 오른쪽 패널에 추가
//        searchPanel.add(searchField);
//        searchPanel.add(searchButton);
//        searchPanel.add(refreshButton);
//        searchPanel.add(trashButton);
//
//
//        // 🔥 top 패널에 배치
//        top.add(leftPanel, BorderLayout.WEST);   // 왼쪽에 +
//        top.add(title, BorderLayout.CENTER);     // 가운데 타이틀
//        top.add(searchPanel, BorderLayout.EAST); // 오른쪽에 검색 + 새로고침 + 휴지통
//
//        add(top, BorderLayout.NORTH);
//
////        JPanel top = new JPanel(new BorderLayout());
////        top.setBackground(new Color(245,245,245));
////
////        JLabel title = new JLabel("전체 사용자 관리", SwingConstants.CENTER);
////        title.setFont(new Font("맑은 고딕", Font.BOLD, 16));
////        title.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));
////
////        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
////
////        addButton = new JButton("+");
////        addButton.addActionListener(e -> addEmptyRow());
////
////        searchField = new JTextField(12);
////        searchButton = new JButton("검색");
////        searchButton.addActionListener(e -> searchUser());
////
////        refreshButton = new JButton("새로고침");
////        refreshButton.addActionListener(e -> requestUserList());
////
////        trashButton = new JButton("휴지통");
////        trashButton.addActionListener(e -> openTrashFrame());
////
////        searchPanel.add(addButton);
////        searchPanel.add(searchField);
////        searchPanel.add(searchButton);
////        searchPanel.add(refreshButton);
////        searchPanel.add(trashButton);
////
////        top.add(title, BorderLayout.CENTER);
////        top.add(searchPanel, BorderLayout.EAST);
////        add(top, BorderLayout.NORTH);
//
//        // --------------------- 테이블 ---------------------
//        String[] cols = {
//                "아이디", "이름", "닉네임", "이메일", "성별",
//                "생일", "휴대폰번호", "주소", "상세주소",
//                "우편번호", "상태메시지"
//        };
//
//        model = new DefaultTableModel(cols, 0) {
//            @Override
//            public boolean isCellEditable(int row, int col) {
//                // 아이디만 수정 불가 (기존 유저일 때)
//                if (col == 0) {
//                    String v = (String)getValueAt(row, 0);
//                    return v == null || v.isEmpty();
//                }
//                return true;
//            }
//        };
//
//        table = new JTable(model);
//        table.setRowHeight(24);
//        table.getTableHeader().setReorderingAllowed(false);
//
//        // 엔터 처리 → INSERT OR UPDATE
//        table.addKeyListener(new KeyAdapter() {
//            @Override
//            public void keyPressed(KeyEvent e) {
//                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
//                    e.consume();
//                    processInsertOrUpdate();
//                }
//            }
//        });
//
//        // 우클릭 팝업
//        installPopupMenu();
//
//        add(new JScrollPane(table), BorderLayout.CENTER);
//    }
//
//    // --------------------- 휴지통 프레임 열기 ---------------------
//    private void openTrashFrame() {
//        if (Application.adminTrashFrame == null) {
//            Application.adminTrashFrame = new AdminTrashFrame();
//        }
//        Application.adminTrashFrame.setVisible(true);
//        Application.adminTrashFrame.requestTrashList();
//    }
//
//    // --------------------- 팝업 메뉴 설치 ---------------------
//    private void installPopupMenu() {
//        popup = new JPopupMenu();
//        moveToTrashItem = new JMenuItem("회원정보 삭제(휴지통으로 이동)");
//
//        moveToTrashItem.addActionListener(e -> moveSelectedUserToTrash());
//
//        popup.add(moveToTrashItem);
//
//        table.addMouseListener(new MouseAdapter() {
//            private void showPopup(MouseEvent e) {
//                int row = table.rowAtPoint(e.getPoint());
//                if (row >= 0) {
//                    table.setRowSelectionInterval(row, row);
//                    popup.show(e.getComponent(), e.getX(), e.getY());
//                }
//            }
//            @Override public void mousePressed(MouseEvent e) { if (e.isPopupTrigger()) showPopup(e); }
//            @Override public void mouseReleased(MouseEvent e) { if (e.isPopupTrigger()) showPopup(e); }
//        });
//    }
//
//    private void moveSelectedUserToTrash() {
//        int row = table.getSelectedRow();
//        if (row < 0) return;
//
//        String userId = get(row, 0);
//        if (userId.isEmpty()) return;
//
//        int confirm = JOptionPane.showConfirmDialog(
//                this,
//                "'" + userId + "' 사용자를 휴지통으로 이동하시겠습니까?",
//                "확인",
//                JOptionPane.YES_NO_OPTION
//        );
//        if (confirm != JOptionPane.YES_OPTION) return;
//
//        try {
//            new MessageSender(Application.socket)
//                    .sendMessage(new AdminMoveUserToTrashRequest(userId));
//        } catch (Exception ex) {
//            JOptionPane.showMessageDialog(this, "휴지통 이동 요청 실패:\n" + ex.getMessage());
//        }
//    }
//
//    // --------------------- 서버 목록 요청 ---------------------
//    public void requestUserList() {
//        try {
//            new MessageSender(Application.socket)
//                    .sendMessage(new GetAllUsersRequest());
//        } catch (Exception ex) {
//            JOptionPane.showMessageDialog(this, "서버 요청 실패:\n" + ex.getMessage());
//        }
//    }
//
//    // --------------------- 검색 ---------------------
//    private void searchUser() {
//        String keyword = searchField.getText().trim();
//        if (keyword.isEmpty()) return;
//
//        int rows = model.getRowCount();
//        for (int i = 0; i < rows; i++) {
//            String id = String.valueOf(model.getValueAt(i, 0));
//            if (id.equalsIgnoreCase(keyword)) {
//                table.setRowSelectionInterval(i, i);
//                table.scrollRectToVisible(table.getCellRect(i, 0, true));
//                JOptionPane.showMessageDialog(this, "사용자를 찾았습니다.");
//                return;
//            }
//        }
//
//        JOptionPane.showMessageDialog(this, "사용자를 찾을 수 없습니다.");
//    }
//
//    // --------------------- 빈 행 추가 ---------------------
//    private void addEmptyRow() {
//        model.addRow(new Object[]{
//                "", "", "", "", "", "", "", "", "", "", ""
//        });
//
//        int last = model.getRowCount() - 1;
//        table.changeSelection(last, 0, false, false);
//        table.editCellAt(last, 0);
//    }
//
//    // --------------------- INSERT / UPDATE 판단 ---------------------
//    private void processInsertOrUpdate() {
//        int row = table.getSelectedRow();
//        if (row < 0) return;
//
//        String userId = get(row, 0);
//        if (userId.isEmpty()) {
//            JOptionPane.showMessageDialog(this, "아이디를 입력하세요.");
//            return;
//        }
//
//        String name          = get(row, 1);
//        String nickname      = get(row, 2);
//        String email         = get(row, 3);
//        String gender        = get(row, 4);
//        String birthday      = get(row, 5);
//        String phone         = get(row, 6);
//        String address       = get(row, 7);
//        String addressDetail = get(row, 8);
//        String postNumber    = get(row, 9);
//        String statusMessage = get(row,10);
//
//        if (!gender.equalsIgnoreCase("M") && !gender.equalsIgnoreCase("F")) {
//            JOptionPane.showMessageDialog(this, "성별은 M 또는 F만 가능합니다.");
//            return;
//        }
//
//        if (!birthday.matches("\\d{4}-\\d{2}-\\d{2}")) {
//            JOptionPane.showMessageDialog(this, "생일 형식은 YYYY-MM-DD 이어야 합니다.");
//            return;
//        }
//
//        boolean isInsert = !knownUserIds.contains(userId);
//
//        if (isInsert) {
//            sendInsertUser(
//                    userId, name, nickname, email, gender,
//                    birthday, phone, address, addressDetail,
//                    postNumber, statusMessage
//            );
//            knownUserIds.add(userId);
//        } else {
//            sendUpdateUser(
//                    userId, name, nickname, email, gender,
//                    birthday, phone, address, addressDetail,
//                    postNumber, statusMessage
//            );
//        }
//    }
//
//    // --------------------- INSERT 요청 ---------------------
//    private void sendInsertUser(String userId, String name, String nickname, String email,
//                                String gender, String birthday, String phone,
//                                String address, String detail, String postNumber,
//                                String statusMessage) {
//
//        try {
//            AdminAddUserRequest req = new AdminAddUserRequest(
//                    userId, name, nickname, email, gender,
//                    birthday, phone, address, detail, postNumber, statusMessage
//            );
//
//            new MessageSender(Application.socket).sendMessage(req);
//
//        } catch (Exception e) {
//            JOptionPane.showMessageDialog(this, "추가 요청 실패:\n" + e.getMessage());
//        }
//    }
//
//    // --------------------- UPDATE 요청 ---------------------
//    private void sendUpdateUser(String userId, String name, String nickname, String email,
//                                String gender, String birthday, String phone,
//                                String address, String detail, String postNumber,
//                                String statusMessage) {
//
//        try {
//            AdminUpdateUserRequest req = new AdminUpdateUserRequest(
//                    userId, name, nickname, email, gender,
//                    birthday, phone, address, detail, postNumber, statusMessage
//            );
//
//            new MessageSender(Application.socket).sendMessage(req);
//
//        } catch (Exception e) {
//            JOptionPane.showMessageDialog(this, "수정 요청 실패:\n" + e.getMessage());
//        }
//    }
//
//    private String get(int row, int col) {
//        Object v = model.getValueAt(row, col);
//        return v == null ? "" : v.toString().trim();
//    }
//
//    // --------------------- 서버 목록 갱신 ---------------------
//    public void updateUserList(List<Object[]> rows) {
//        model.setRowCount(0);
//        knownUserIds.clear();
//
//        for (Object[] r : rows) {
//            model.addRow(r);
//            if (r[0] != null) knownUserIds.add(r[0].toString());
//        }
//    }
//}
//
//
//
////package view.panel.admin;
////
////import javax.swing.*;
////import javax.swing.table.DefaultTableModel;
////import java.awt.*;
////import java.awt.event.*;
////import java.util.HashSet;
////import java.util.List;
////import java.util.Set;
////
////import app.Application;
////import dto.request.admin.AdminAddUserRequest;
////import dto.request.admin.AdminUpdateUserRequest;
////import dto.request.admin.GetAllUsersRequest;
////import network.MessageSender;
////
////public class AdminUserListPanel extends JPanel {
////
////    private JTable table;
////    private DefaultTableModel model;
////
////    private JButton refreshButton;
////    private JButton addButton;
////
////    private JTextField searchField;
////    private JButton searchButton;
////
////    // 이미 존재하는 사용자 ID 목록
////    private Set<String> knownUserIds = new HashSet<>();
////
////    public AdminUserListPanel() {
////
////        setLayout(new BorderLayout());
////        setBackground(Color.WHITE);
////
////        // --------------------- 상단 영역 ---------------------
////        JPanel top = new JPanel(new BorderLayout());
////        top.setBackground(new Color(245,245,245));
////
////        JLabel title = new JLabel("전체 사용자 관리", SwingConstants.CENTER);
////        title.setFont(new Font("맑은 고딕", Font.BOLD, 16));
////        title.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));
////
////        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
////
////        addButton = new JButton("+");
////        addButton.addActionListener(e -> addEmptyRow());
////
////        searchField = new JTextField(12);
////        searchButton = new JButton("검색");
////        searchButton.addActionListener(e -> searchUser());
////
////        refreshButton = new JButton("새로고침");
////        refreshButton.addActionListener(e -> requestUserList());
////
////        searchPanel.add(addButton);
////        searchPanel.add(searchField);
////        searchPanel.add(searchButton);
////        searchPanel.add(refreshButton);
////
////        top.add(title, BorderLayout.CENTER);
////        top.add(searchPanel, BorderLayout.EAST);
////        add(top, BorderLayout.NORTH);
////
////        // --------------------- 테이블 ---------------------
////        String[] cols = {
////                "아이디", "이름", "닉네임", "이메일", "성별",
////                "생일", "휴대폰번호", "주소", "상세주소",
////                "우편번호", "상태메시지"
////        };
////
////        model = new DefaultTableModel(cols, 0) {
////            @Override
////            public boolean isCellEditable(int row, int col) {
////                // 아이디만 수정 불가 (기존 유저일 때)
////                if (col == 0) {
////                    String v = (String)getValueAt(row, 0);
////                    return v == null || v.isEmpty();
////                }
////                return true;
////            }
////        };
////
////        table = new JTable(model);
////        table.setRowHeight(24);
////        table.getTableHeader().setReorderingAllowed(false);
////
////        // 엔터 처리 → INSERT OR UPDATE
////        table.addKeyListener(new KeyAdapter() {
////            @Override
////            public void keyPressed(KeyEvent e) {
////                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
////                    e.consume();
////                    processInsertOrUpdate();
////                }
////            }
////        });
////
////        add(new JScrollPane(table), BorderLayout.CENTER);
////    }
////
////    // --------------------- 서버 목록 요청 ---------------------
////    public void requestUserList() {
////        try {
////            new MessageSender(Application.socket)
////                    .sendMessage(new GetAllUsersRequest());
////        } catch (Exception ex) {
////            JOptionPane.showMessageDialog(this, "서버 요청 실패:\n" + ex.getMessage());
////        }
////    }
////
////    // --------------------- 검색 ---------------------
////    private void searchUser() {
////        String keyword = searchField.getText().trim();
////        if (keyword.isEmpty()) return;
////
////        int rows = model.getRowCount();
////        for (int i = 0; i < rows; i++) {
////            String id = String.valueOf(model.getValueAt(i, 0));
////            if (id.equalsIgnoreCase(keyword)) {
////                table.setRowSelectionInterval(i, i);
////                table.scrollRectToVisible(table.getCellRect(i, 0, true));
////                JOptionPane.showMessageDialog(this, "사용자를 찾았습니다.");
////                return;
////            }
////        }
////
////        JOptionPane.showMessageDialog(this, "사용자를 찾을 수 없습니다.");
////    }
////
////    // --------------------- 빈 행 추가 ---------------------
////    private void addEmptyRow() {
////        model.addRow(new Object[]{
////                "", "", "", "", "", "", "", "", "", "", ""
////        });
////
////        int last = model.getRowCount() - 1;
////        table.changeSelection(last, 0, false, false);
////        table.editCellAt(last, 0);
////    }
////
////    // --------------------- INSERT / UPDATE 판단 ---------------------
////    private void processInsertOrUpdate() {
////        int row = table.getSelectedRow();
////        if (row < 0) return;
////
////        String userId = get(row, 0);
////        if (userId.isEmpty()) {
////            JOptionPane.showMessageDialog(this, "아이디를 입력하세요.");
////            return;
////        }
////
////        String name          = get(row, 1);
////        String nickname      = get(row, 2);
////        String email         = get(row, 3);
////        String gender        = get(row, 4);
////        String birthday      = get(row, 5);
////        String phone         = get(row, 6);
////        String address       = get(row, 7);
////        String addressDetail = get(row, 8);
////        String postNumber    = get(row, 9);
////        String statusMessage = get(row,10);
////
////        if (!gender.equalsIgnoreCase("M") && !gender.equalsIgnoreCase("F")) {
////            JOptionPane.showMessageDialog(this, "성별은 M 또는 F만 가능합니다.");
////            return;
////        }
////
////        if (!birthday.matches("\\d{4}-\\d{2}-\\d{2}")) {
////            JOptionPane.showMessageDialog(this, "생일 형식은 YYYY-MM-DD 이어야 합니다.");
////            return;
////        }
////
////        boolean isInsert = !knownUserIds.contains(userId);
////
////        if (isInsert) {
////            sendInsertUser(
////                    userId, name, nickname, email, gender,
////                    birthday, phone, address, addressDetail,
////                    postNumber, statusMessage
////            );
////            knownUserIds.add(userId);
////        } else {
////            sendUpdateUser(
////                    userId, name, nickname, email, gender,
////                    birthday, phone, address, addressDetail,
////                    postNumber, statusMessage
////            );
////        }
////    }
////
////    // --------------------- INSERT 요청 ---------------------
////    private void sendInsertUser(String userId, String name, String nickname, String email,
////                                String gender, String birthday, String phone,
////                                String address, String detail, String postNumber,
////                                String statusMessage) {
////
////        try {
////            AdminAddUserRequest req = new AdminAddUserRequest(
////                    userId, name, nickname, email, gender,
////                    birthday, phone, address, detail, postNumber, statusMessage
////            );
////
////            new MessageSender(Application.socket).sendMessage(req);
////
////        } catch (Exception e) {
////            JOptionPane.showMessageDialog(this, "추가 요청 실패:\n" + e.getMessage());
////        }
////    }
////
////    // --------------------- UPDATE 요청 ---------------------
////    private void sendUpdateUser(String userId, String name, String nickname, String email,
////                                String gender, String birthday, String phone,
////                                String address, String detail, String postNumber,
////                                String statusMessage) {
////
////        try {
////            AdminUpdateUserRequest req = new AdminUpdateUserRequest(
////                    userId, name, nickname, email, gender,
////                    birthday, phone, address, detail, postNumber, statusMessage
////            );
////
////            new MessageSender(Application.socket).sendMessage(req);
////
////        } catch (Exception e) {
////            JOptionPane.showMessageDialog(this, "수정 요청 실패:\n" + e.getMessage());
////        }
////    }
////
////    private String get(int row, int col) {
////        Object v = model.getValueAt(row, col);
////        return v == null ? "" : v.toString().trim();
////    }
////
////    // --------------------- 서버 목록 갱신 ---------------------
////    public void updateUserList(List<Object[]> rows) {
////        model.setRowCount(0);
////        knownUserIds.clear();
////
////        for (Object[] r : rows) {
////            model.addRow(r);
////            if (r[0] != null) knownUserIds.add(r[0].toString());
////        }
////    }
////}
////
////
//////package view.panel.admin;
//////
//////import javax.swing.*;
//////import javax.swing.table.DefaultTableModel;
//////import java.awt.*;
//////import java.awt.event.*;
//////import java.util.HashSet;
//////import java.util.List;
//////import java.util.Set;
//////
//////import app.Application;
//////import dto.request.admin.AdminAddUserRequest;
//////import dto.request.admin.AdminUpdateUserRequest;
//////import dto.request.admin.GetAllUsersRequest;
//////import network.MessageSender;
//////
//////public class AdminUserListPanel extends JPanel {
//////
//////    private JTable table;
//////    private DefaultTableModel model;
//////
//////    private JButton refreshButton;
//////    private JButton addButton;
//////
//////    private JTextField searchField;
//////    private JButton searchButton;
//////
//////    // 이미 서버에 존재하는 사용자 ID 목록
//////    private Set<String> knownUserIds = new HashSet<>();
//////
//////    public AdminUserListPanel() {
//////        setLayout(new BorderLayout());
//////        setBackground(Color.WHITE);
//////
//////        // 상단 영역
//////        JPanel top = new JPanel(new BorderLayout());
//////        top.setBackground(new Color(245,245,245));
//////
//////        JLabel title = new JLabel("전체 사용자 목록", SwingConstants.CENTER);
//////        title.setFont(new Font("맑은 고딕", Font.BOLD, 16));
//////        title.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));
//////
//////        // 검색 / 버튼 영역
//////        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
//////        addButton = new JButton("+");
//////        addButton.setToolTipText("새 사용자 추가");
//////        addButton.addActionListener(e -> addEmptyRow());
//////
//////        searchField = new JTextField(12);
//////        searchButton = new JButton("검색");
//////        searchButton.addActionListener(e -> searchUser());
//////
//////        refreshButton = new JButton("새로고침");
//////        refreshButton.addActionListener(e -> requestUserList());
//////
//////        searchPanel.add(addButton);
//////        searchPanel.add(searchField);
//////        searchPanel.add(searchButton);
//////        searchPanel.add(refreshButton);
//////
//////        top.add(title, BorderLayout.CENTER);
//////        top.add(searchPanel, BorderLayout.EAST);
//////        add(top, BorderLayout.NORTH);
//////
//////        // 테이블 모델
//////        String[] cols = {
//////                "아이디","닉네임","성별","생일","휴대폰번호",
//////                "주소","상세주소","우편번호","상태메시지"
//////        };
//////
//////        model = new DefaultTableModel(cols, 0) {
//////            @Override
//////            public boolean isCellEditable(int row, int col) {
//////                // 0번 컬럼(ID)은 비어 있을 때만 수정 가능
//////                if (col == 0) {
//////                    Object v = getValueAt(row, 0);
//////                    return (v == null || v.toString().trim().isEmpty());
//////                }
//////                return true;
//////            }
//////        };
//////
//////        table = new JTable(model);
//////        table.setRowHeight(24);
//////        table.getTableHeader().setReorderingAllowed(false);
//////
//////        // 엔터 처리
//////        table.addKeyListener(new KeyAdapter() {
//////            @Override
//////            public void keyPressed(KeyEvent e) {
//////                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
//////                    e.consume();
//////                    processInsertOrUpdate();
//////                }
//////            }
//////        });
//////
//////        add(new JScrollPane(table), BorderLayout.CENTER);
//////    }
//////
//////    // 🔹 서버에 전체 사용자 목록 요청 (public으로 바꿔둠)
//////    public void requestUserList() {
//////        try {
//////            new MessageSender(Application.socket)
//////                    .sendMessage(new GetAllUsersRequest());
//////        } catch (Exception ex) {
//////            JOptionPane.showMessageDialog(this,
//////                    "서버 요청 실패\n" + ex.getMessage(),
//////                    "오류", JOptionPane.ERROR_MESSAGE);
//////        }
//////    }
//////
//////    // 🔹 검색 기능
//////    private void searchUser() {
//////        String keyword = searchField.getText().trim();
//////        if (keyword.isEmpty()) {
//////            JOptionPane.showMessageDialog(this, "검색할 아이디를 입력하세요.");
//////            return;
//////        }
//////
//////        int rows = model.getRowCount();
//////        for (int i = 0; i < rows; i++) {
//////            String userId = String.valueOf(model.getValueAt(i, 0));
//////            if (keyword.equalsIgnoreCase(userId)) {
//////                table.setRowSelectionInterval(i, i);
//////                table.scrollRectToVisible(table.getCellRect(i, 0, true));
//////                JOptionPane.showMessageDialog(this,
//////                        "'" + keyword + "' 사용자를 찾았습니다.",
//////                        "검색 성공",
//////                        JOptionPane.INFORMATION_MESSAGE);
//////                return;
//////            }
//////        }
//////
//////        JOptionPane.showMessageDialog(this,
//////                "'" + keyword + "' 사용자를 찾을 수 없습니다.",
//////                "검색 실패",
//////                JOptionPane.WARNING_MESSAGE);
//////    }
//////
//////    // 🔹 + 버튼 → 마지막에 빈 행 추가
//////    private void addEmptyRow() {
//////        model.addRow(new Object[]{"","","","","","","","",""});
//////        int last = model.getRowCount() - 1;
//////        table.changeSelection(last, 0, false, false);
//////        table.editCellAt(last, 0);
//////    }
//////
//////    // 🔹 엔터 눌렀을 때 ADD / UPDATE 결정
//////    private void processInsertOrUpdate() {
//////        int row = table.getSelectedRow();
//////        if (row < 0) return;
//////
//////        String userId = get(row, 0).trim();
//////        if (userId.isEmpty()) {
//////            JOptionPane.showMessageDialog(this, "아이디를 먼저 입력하세요.");
//////            return;
//////        }
//////
//////        String nickname      = get(row, 1);
//////        String gender        = get(row, 2);
//////        String birthday      = get(row, 3);
//////        String phone         = get(row, 4);
//////        String address       = get(row, 5);
//////        String addressDetail = get(row, 6);
//////        String postNumber    = get(row, 7);
//////        String statusMessage = get(row, 8);
//////
//////        // 성별 검사
//////        if (!gender.equalsIgnoreCase("M") && !gender.equalsIgnoreCase("F")) {
//////            JOptionPane.showMessageDialog(this, "성별은 M 또는 F만 가능합니다.");
//////            return;
//////        }
//////
//////        // 생일 형식 검사 (YYYY-MM-DD)
//////        if (!birthday.matches("\\d{4}-\\d{2}-\\d{2}")) {
//////            JOptionPane.showMessageDialog(this, "생일은 YYYY-MM-DD 형식이어야 합니다.");
//////            return;
//////        }
//////
//////        boolean isInsert = !knownUserIds.contains(userId);
//////
//////        if (isInsert) {
//////            sendInsertUser(
//////                    userId, nickname, gender, birthday,
//////                    phone, address, addressDetail, postNumber, statusMessage
//////            );
//////            // 로컬에서도 "새로 생성된 ID" 목록에 넣어둔다
//////            knownUserIds.add(userId);
//////        } else {
//////            sendUpdateUser(
//////                    userId, nickname, gender, birthday,
//////                    phone, address, addressDetail, postNumber, statusMessage
//////            );
//////        }
//////    }
//////
//////    // 🔹 INSERT 요청 보내기
//////    private void sendInsertUser(String userId,
//////                                String nickname,
//////                                String gender,
//////                                String birthday,
//////                                String phone,
//////                                String address,
//////                                String addressDetail,
//////                                String postNumber,
//////                                String statusMessage) {
//////        try {
//////            AdminAddUserRequest req = new AdminAddUserRequest(
//////                    userId, nickname, gender, birthday,
//////                    phone, address, addressDetail, postNumber, statusMessage
//////            );
//////            new MessageSender(Application.socket).sendMessage(req);
//////        } catch (Exception e) {
//////            JOptionPane.showMessageDialog(this,
//////                    "추가 요청 전송 중 오류: " + e.getMessage(),
//////                    "오류", JOptionPane.ERROR_MESSAGE);
//////        }
//////    }
//////
//////    // 🔹 UPDATE 요청 보내기
//////    private void sendUpdateUser(String userId,
//////                                String nickname,
//////                                String gender,
//////                                String birthday,
//////                                String phone,
//////                                String address,
//////                                String addressDetail,
//////                                String postNumber,
//////                                String statusMessage) {
//////        try {
//////            AdminUpdateUserRequest req = new AdminUpdateUserRequest(
//////                    userId, nickname, gender, birthday,
//////                    phone, address, addressDetail, postNumber, statusMessage
//////            );
//////            new MessageSender(Application.socket).sendMessage(req);
//////        } catch (Exception e) {
//////            JOptionPane.showMessageDialog(this,
//////                    "수정 요청 전송 중 오류: " + e.getMessage(),
//////                    "오류", JOptionPane.ERROR_MESSAGE);
//////        }
//////    }
//////
//////    private String get(int row, int col) {
//////        Object v = model.getValueAt(row, col);
//////        return v == null ? "" : v.toString().trim();
//////    }
//////
//////    // 🔹 서버에서 받은 사용자 목록 갱신 (MessageReceiver에서 호출)
//////    public void updateUserList(List<Object[]> rows) {
//////        model.setRowCount(0);
//////        knownUserIds.clear();
//////
//////        for (Object[] r : rows) {
//////            model.addRow(r);
//////            if (r[0] != null) {
//////                knownUserIds.add(r[0].toString());
//////            }
//////        }
//////    }
//////}
//////
