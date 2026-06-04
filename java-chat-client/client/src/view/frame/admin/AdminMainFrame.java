package view.frame.admin;

import app.Application;
import network.MessageSender;

import dto.request.admin.GetAllChatRoomsRequest;
import dto.request.admin.GetPrivateChatRoomsRequest;
import dto.request.admin.GetAllUsersRequest;
import dto.request.admin.GetRoomUsersRequest;
import dto.request.admin.RefreshUserStatusRequest;

import dto.response.admin.UserStatusResponse;

import view.panel.admin.AdminChatRoomListPanel;
import view.panel.admin.AdminPrivateChatRoomListPanel;
import view.panel.admin.AdminUserListPanel;
import view.panel.admin.AdminUserStatusPanel;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AdminMainFrame extends JFrame {

    /* ===============================
       ▣ 좌측(중앙) CardLayout 패널들
       =============================== */
    private JPanel mainViewPanel;
    private CardLayout cardLayout;

    private AdminChatRoomListPanel openChatPanel;          // 오픈채팅방(ROOM_TYPE=0)
    private AdminPrivateChatRoomListPanel privateChatPanel;// 일반채팅방(ROOM_TYPE!=0)
    private AdminUserListPanel userListPanel;               // 전체 사용자 리스트 패널

    /* ===============================
       ▣ 우측 사용자 상태 패널 (기존 기능)
       =============================== */
    private AdminUserStatusPanel userStatusPanel;


    public AdminMainFrame() {
        Application.adminMainFrame = this;

        setTitle("관리자 메인 화면");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initTopMenu();      // 상단 버튼
        initMainContent();  // 중앙(CardLayout) + 우측 상태 패널

        setVisible(true);

        // 관리자 입장과 동시에 전체 데이터 요청
        requestInitData();
    }


    /* ===============================
       ▣ 상단 버튼 메뉴
       =============================== */
    private void initTopMenu() {

        JPanel topMenu = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topMenu.setBackground(new Color(245, 245, 245));

        JButton btnOpen = new JButton("오픈채팅방");
        JButton btnPrivate = new JButton("일반채팅방");
        JButton btnUsers = new JButton("사용자목록");

        Dimension size = new Dimension(150, 35);
        btnOpen.setPreferredSize(size);
        btnPrivate.setPreferredSize(size);
        btnUsers.setPreferredSize(size);

        // 화면 전환
        btnOpen.addActionListener(e -> {
            cardLayout.show(mainViewPanel, "OPEN");
            requestOpenChatRooms();
        });

        btnPrivate.addActionListener(e -> {
            cardLayout.show(mainViewPanel, "PRIVATE");
            requestPrivateChatRooms();
        });

        btnUsers.addActionListener(e -> {
            cardLayout.show(mainViewPanel, "USERS");
            requestAllUsers();
        });

        topMenu.add(btnOpen);
        topMenu.add(btnPrivate);
        topMenu.add(btnUsers);

        add(topMenu, BorderLayout.NORTH);
    }


    /* ===============================
       ▣ 중앙(CardLayout) + 우측 사용자 상태 패널
       =============================== */
    private void initMainContent() {

        /* 중앙-left(CardLayout) */
        mainViewPanel = new JPanel();
        cardLayout = new CardLayout();
        mainViewPanel.setLayout(cardLayout);

        openChatPanel = new AdminChatRoomListPanel();
        privateChatPanel = new AdminPrivateChatRoomListPanel();
        userListPanel = new AdminUserListPanel();
        
        openChatPanel.setRoomActionListener(roomName -> requestRoomUsers(roomName));
        privateChatPanel.setRoomActionListener(roomName -> requestRoomUsers(roomName));

        mainViewPanel.add(openChatPanel, "OPEN");
        mainViewPanel.add(privateChatPanel, "PRIVATE");
        mainViewPanel.add(userListPanel, "USERS");

        /* 우측 사용자 상태 패널 */
        userStatusPanel = new AdminUserStatusPanel();
        userStatusPanel.setPreferredSize(new Dimension(350, 0));

        add(mainViewPanel, BorderLayout.CENTER);
        add(userStatusPanel, BorderLayout.EAST);

        // 초기 화면
        cardLayout.show(mainViewPanel, "OPEN");
    }


    /* ===============================
       ▣ 최초 자동 요청 3종 + 사용자 상태 요청
       =============================== */
    private void requestInitData() {
        requestOpenChatRooms();
        requestPrivateChatRooms();
        requestAllUsers();
        requestUserStatus();
    }


    /* ===============================
       ▣ 요청 메서드들
       =============================== */

    public void requestOpenChatRooms() {
        try {
            new MessageSender(Application.socket)
                    .sendMessage(new GetAllChatRoomsRequest());
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void requestPrivateChatRooms() {
        try {
            new MessageSender(Application.socket)
                    .sendMessage(new GetPrivateChatRoomsRequest());
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void requestAllUsers() {
        try {
            new MessageSender(Application.socket)
                    .sendMessage(new GetAllUsersRequest());
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void requestUserStatus() {
        try {
            System.out.println("[ADMIN] REFRESH_USER_STATUS 요청 전송");
            new MessageSender(Application.socket)
                    .sendMessage(new RefreshUserStatusRequest());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "사용자 상태 요청 실패\n" + e.getMessage());
        }
    }

    public void requestRoomUsers(String roomName) {
        try {
            new MessageSender(Application.socket)
                    .sendMessage(new GetRoomUsersRequest(roomName));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "방 사용자 목록 요청 실패\n" + e.getMessage());
        }
    }


    /* ===============================
       ▣ Receiver에서 호출하는 Getter
       =============================== */
    public AdminChatRoomListPanel getOpenChatPanel() { return openChatPanel; }
    public AdminPrivateChatRoomListPanel getPrivateChatPanel() { return privateChatPanel; }
    public AdminUserListPanel getUserListPanel() { return userListPanel; }
    public AdminUserStatusPanel getUserStatusPanel() { return userStatusPanel; }


    /* ===============================
       ▣ 사용자 상태 테이블 갱신
       =============================== */
    public void updateUserStatusTable(List<UserStatusResponse> users) {

        Application.latestUserStatusResponses = users;

        if (userStatusPanel != null) {
            userStatusPanel.updateUserStatusTable(users);
        }
    }
}


//package view.frame.admin;
//
//import app.Application;
//import network.MessageSender;
//import dto.request.admin.GetAllChatRoomsRequest;
//import dto.request.admin.GetPrivateChatRoomsRequest;   // 🔥 새로 추가할 DTO
//import dto.request.admin.GetAllUsersRequest;         // 🔥 사용자 목록 요청 DTO
//import view.panel.admin.*;
//
//import javax.swing.*;
//import java.awt.*;
//
//public class AdminMainFrame extends JFrame {
//
//    private JPanel mainViewPanel; // 중앙 패널(CardLayout)
//    private CardLayout cardLayout;
//
//    private AdminChatRoomListPanel openChatPanel;          // 오픈채팅방 (ROOM_TYPE = 0)
//    private AdminPrivateChatRoomListPanel privateChatPanel; // 일반채팅방 (ROOM_TYPE != 0)
//    private AdminUserListPanel userListPanel;               // 사용자 전체 목록 패널
//
//    public AdminMainFrame() {
//        Application.adminMainFrame = this;
//
//        setTitle("관리자 메인 화면");
//        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        setSize(1100, 650);
//        setLocationRelativeTo(null);
//        setLayout(new BorderLayout());
//
//        initTopMenu();     // 🔥 좌측 상단 버튼 영역
//        initMainView();    // 🔥 중앙 패널(CardLayout)
//
//        setVisible(true);
//
//        // 🔥 관리자 입장하자마자 모든 데이터 요청
//        requestInitData();
//    }
//
//    /** -------------------------
//     *  상단 버튼 메뉴 구성
//     * ------------------------- */
//    private void initTopMenu() {
//        JPanel topMenu = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
//        topMenu.setBackground(new Color(245, 245, 245));
//
//        JButton openChatBtn = new JButton("오픈채팅방");
//        JButton privateChatBtn = new JButton("일반채팅방");
//        JButton userListBtn = new JButton("사용자목록");
//
//        // 버튼 크기
//        Dimension size = new Dimension(140, 35);
//        openChatBtn.setPreferredSize(size);
//        privateChatBtn.setPreferredSize(size);
//        userListBtn.setPreferredSize(size);
//
//        // 클릭 시 화면 전환
//        openChatBtn.addActionListener(e -> cardLayout.show(mainViewPanel, "OPEN"));
//        privateChatBtn.addActionListener(e -> cardLayout.show(mainViewPanel, "PRIVATE"));
//        userListBtn.addActionListener(e -> cardLayout.show(mainViewPanel, "USERS"));
//
//        topMenu.add(openChatBtn);
//        topMenu.add(privateChatBtn);
//        topMenu.add(userListBtn);
//
//        add(topMenu, BorderLayout.NORTH);
//    }
//
//    /** -------------------------
//     *  중앙 패널(CardLayout)
//     * ------------------------- */
//    private void initMainView() {
//        mainViewPanel = new JPanel();
//        cardLayout = new CardLayout();
//        mainViewPanel.setLayout(cardLayout);
//
//        openChatPanel = new AdminChatRoomListPanel();          // 기존 패널
//        privateChatPanel = new AdminPrivateChatRoomListPanel(); // 새로 만들 패널
//        userListPanel = new AdminUserListPanel();               // 새로 만들 패널
//
//        mainViewPanel.add(openChatPanel, "OPEN");
//        mainViewPanel.add(privateChatPanel, "PRIVATE");
//        mainViewPanel.add(userListPanel, "USERS");
//
//        add(mainViewPanel, BorderLayout.CENTER);
//
//        // 처음에는 오픈채팅방 표시
//        cardLayout.show(mainViewPanel, "OPEN");
//    }
//
//    /** -------------------------
//     *  관리자 입장 → 3개 데이터 모두 요청
//     * ------------------------- */
//    private void requestInitData() {
//        try {
//            MessageSender sender = new MessageSender(Application.socket);
//            sender.sendMessage(new GetAllChatRoomsRequest());       // ROOM_TYPE=0만 응답
//            sender.sendMessage(new GetPrivateChatRoomsRequest());   // ROOM_TYPE != 0
//            sender.sendMessage(new GetAllUsersRequest());           // 전체 사용자 목록
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
//    }
//
//    /** 아래 3개는 Receiver에서 사용 */
//    public AdminChatRoomListPanel getOpenChatPanel() { return openChatPanel; }
//    public AdminPrivateChatRoomListPanel getPrivateChatPanel() { return privateChatPanel; }
//    public AdminUserListPanel getUserListPanel() { return userListPanel; }
//}
//
//
////package view.frame.admin;
////
////import app.Application;
////import view.panel.admin.AdminUserStatusPanel;
////import view.panel.admin.AdminChatRoomListPanel;
////import dto.request.admin.GetAllChatRoomsRequest;
////import dto.request.admin.RefreshUserStatusRequest;
////import dto.response.admin.UserStatusResponse;
////import network.MessageSender;
////
////import javax.swing.*;
////import java.awt.*;
////import java.util.List;
////
////public class AdminMainFrame extends JFrame {
////
////    private AdminUserStatusPanel userStatusPanel;
////    public AdminChatRoomListPanel chatRoomListPanel;
////
////    public AdminMainFrame() {
////        Application.adminMainFrame = this;
////
////        setTitle("관리자 메인 화면");
////        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
////        setSize(1000, 600);
////        setLocationRelativeTo(null);
////        setLayout(new BorderLayout());
////
////        initComponents();
////        requestAllChatRooms();
////        setVisible(true);
////    }
////
////    public AdminUserStatusPanel getUserStatusPanel() {
////        return userStatusPanel;
////    }
////    
////    public AdminChatRoomListPanel getChatRoomListPanel() {
////    	return chatRoomListPanel;
////    }
////    
////    private void initComponents() {
////
////    	// 전체 중앙 영역 채팅방 목록 패널
////        chatRoomListPanel = new AdminChatRoomListPanel();
////        add(chatRoomListPanel, BorderLayout.CENTER);
////        
////        chatRoomListPanel.setRoomActionListener(roomName -> requestRoomUsers(roomName));
////
////        // 우측 사용자 상태 패널
////        userStatusPanel = new AdminUserStatusPanel();
////        add(userStatusPanel, BorderLayout.EAST);
////    }
////
////    /**
////     * 서버 응답을 기반으로 사용자 상태 테이블 갱신 (DTO 버전)
////     */
////    public void updateUserStatusTable(List<UserStatusResponse> users) {
////    	
////    	Application.latestUserStatusResponses = users;
////        if (userStatusPanel != null) {
////            userStatusPanel.updateUserStatusTable(users);
////        }
////    }
////    
////    public void requestUserStatus() {
////        try {
////            System.out.println("[ADMIN] REFRESH_USER_STATUS 요청 전송 (AdminMainFrame)");
////            new MessageSender(app.Application.socket)
////                    .sendMessage(new RefreshUserStatusRequest());
////        } catch (Exception e) {
////            javax.swing.JOptionPane.showMessageDialog(this,
////                    "서버에 새로고침 요청을 보낼 수 없습니다.\n" + e.getMessage(),
////                    "오류", javax.swing.JOptionPane.ERROR_MESSAGE);
////        }
////    }
////    
////    
////    public void requestAllChatRooms() {
////        try {
////            System.out.println("[ADMIN] 모든 방 목록 요청 전송");
////            new MessageSender(Application.socket).sendMessage(new GetAllChatRoomsRequest());
////        } catch (Exception e) {
////            JOptionPane.showMessageDialog(this,
////                    "서버에 방 목록 요청을 보낼 수 없습니다.\n" + e.getMessage(),
////                    "오류", JOptionPane.ERROR_MESSAGE);
////        }
////    }
////    
////    public void requestRoomUsers(String roomName) {
////        try {
////            System.out.println("[ADMIN] 방 사용자 목록 요청 → " + roomName);
////            new network.MessageSender(Application.socket)
////                    .sendMessage(new dto.request.admin.GetRoomUsersRequest(roomName));
////        } catch (Exception e) {
////            JOptionPane.showMessageDialog(this,
////                    "서버에 사용자 목록 요청을 보낼 수 없습니다.\n" + e.getMessage(),
////                    "오류", JOptionPane.ERROR_MESSAGE);
////        }
////    }
////    
////    
////    
////}
