package app;

import domain.ChatRoom;
import domain.User;
import dto.response.admin.UserStatusResponse;
import dto.response.login.LoginCheckResponse;
import dto.response.register.IdCheckResponse;
import dto.response.register.NicknameCheckResponse;
import network.MessageReceiver;
import network.MessageSender;
import view.frame.CreateChatFrame;
import view.frame.LobbyFrame;
import view.frame.LoginFrame;
import view.frame.MainFrame;
import view.frame.SettingFrame;
import view.frame.ViewProfileFrame;
import view.frame.admin.AdminChatLogFrame;
import view.frame.admin.AdminMainFrame;
import view.frame.admin.AdminRoomUserListFrame;
import view.frame.admin.AdminTrashFrame;
import view.frame.friend.AddFriendFrame;
import view.panel.ChatPanel;
import view.panel.ChatRoomUserListPanel;
import view.panel.FriendListPanel;
import view.panel.PrivateChatRoomListPanel;

import java.net.Socket;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import dto.response.friend.FriendListResponse;

public class Application {

    // 싱글톤 인스턴스
    private static Application instance;

    public static Socket socket;
    public static MessageSender sender;
    public static MessageReceiver receiver;

    public static LobbyFrame lobbyFrame;
    public static LoginFrame loginFrame;
    public static MainFrame mainFrame;
	public static AdminMainFrame adminMainFrame;
	public static SettingFrame settingFrame;
	
	
	public static FriendListPanel friendListPanel;
	public static PrivateChatRoomListPanel privateChatRoomListPanel;

	public static AddFriendFrame addFriendFrame;
	public static String pendingPrivateChatTarget = null;

    

    public static User me = new User();

    public static List<User> users = new ArrayList<>();
    public static List<ChatRoom> chatRooms = new ArrayList<>();

    public static Map<String, ChatPanel> chatPanelMap = new HashMap<>();
    public static Map<String, ChatRoomUserListPanel> chatRoomUserListPanelMap = new HashMap<>();
    public static List<UserStatusResponse> latestUserStatusResponses = new java.util.ArrayList<>();
    public static Map<String, AdminRoomUserListFrame> adminRoomUserFrames = new ConcurrentHashMap<>();   // 열려 있는 어드민 방별 사용자 목록 프레임
    public static Map<String, javax.swing.JFrame> openChatFrames = new java.util.concurrent.ConcurrentHashMap<>(); // 클라이언트 열려있는 채팅방 목록
    public static java.util.Map<String, AdminChatLogFrame> adminChatLogFrames =
    	    new java.util.concurrent.ConcurrentHashMap<>(); //어드민 로그프레임 목록
    

    public static AdminTrashFrame adminTrashFrame;

    
    public static List<String> latestUserStatusRows; // 최근 관리자 상태 데이터 캐싱


    public static final String OPEN_CHAT_NAME = "OPEN_CHAT";

    public static IdCheckResponse idCheckRes = new IdCheckResponse();
    public static NicknameCheckResponse nicknameCheckRes = new NicknameCheckResponse();
    public static LoginCheckResponse loginCheckRes = new LoginCheckResponse();
    
    public static boolean isAdmin = false;
    public static List<FriendListResponse.Friend> friendCache = new ArrayList<>();
    
    public static Map<String, List<User>> cachedUserList = new HashMap<>();
    public static String currentOpenRoomName = null;
    
    



    // 생성자 비공개
    private Application() {
        try {
            socket = new Socket("localhost", 9000);
            System.out.println("connect success to chat server");

            sender = new MessageSender(socket);

            // 중복 실행 방지
            if (receiver == null || !receiver.isAlive()) {
                receiver = new MessageReceiver(socket);
                receiver.start();
                System.out.println("[DEBUG] MessageReceiver started.");
            } else {
                System.out.println("[WARN] MessageReceiver already running, skip start.");
            }

            mainFrame = new MainFrame();
            lobbyFrame = new LobbyFrame();
            loginFrame = new LoginFrame(null);
            loginFrame.setVisible(true);

            chatPanelMap.put(OPEN_CHAT_NAME, lobbyFrame.getChatPanel());
            chatRoomUserListPanelMap.put(OPEN_CHAT_NAME, lobbyFrame.getChatRoomUserListPanel());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 싱글톤 접근 메서드
    public static Application getInstance() {
        if (instance == null) {
            instance = new Application();
        }
        return instance;
    }
}

//package app;
//
//import domain.ChatRoom;
//import domain.User;
//import dto.response.login.LoginCheckResponse;
//import dto.response.register.IdCheckResponse;
//import dto.response.register.NicknameCheckResponse;
//import network.MessageReceiver;
//import network.MessageSender;
//import view.frame.CreateChatFrame;
//import view.frame.LobbyFrame;
//import view.frame.LoginFrame;
//import view.frame.MainFrame;
//import view.panel.ChatPanel;
//import view.panel.ChatRoomListPanel;
//import view.panel.ChatRoomUserListPanel;
//import view.panel.MenuPanel;
//
//import java.net.Socket; //네트워크 클새스
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//public class Application {
//
//    public static Socket socket;
//
//    public static MessageSender sender;
//
//    public static MessageReceiver receiver;
//
//    public static LobbyFrame lobbyFrame;
//    
//    public static LoginFrame loginFrame;
//    
//    public static MainFrame mainFrame;
//
//    public static User me = new User();
//
//    public static List<User> users = new ArrayList<>(); // 현재 접속 중인 모든 사용자 리스트
//
//    public static List<ChatRoom> chatRooms = new ArrayList<>(); // 채팅방 목록 [key] 채팅방 이름, [value] 채팅방 객체 리스트 (채팅방 이름 중복 가능)
//
//    public static Map<String, ChatPanel> chatPanelMap = new HashMap<>();// 채팅방 프레임 관리, 메시지 왔을 때 어떤 채팅방 레이블을 갱신해야 하는지 확인
//
//    public static Map<String, ChatRoomUserListPanel> chatRoomUserListPanelMap = new HashMap<>();
//
//    public static final String OPEN_CHAT_NAME = "OPEN_CHAT"; // 로비 채팅방 이름
//    
//    public static IdCheckResponse idCheckRes = new IdCheckResponse();
//    
//    public static NicknameCheckResponse nicknameCheckRes = new NicknameCheckResponse();
//    
//    public static LoginCheckResponse loginCheckRes = new LoginCheckResponse();
//
//
//    
//
//
//    public Application() {
//        try {
//            // 애플리케이션 시작 시 소켓 연결
//            socket = new Socket("localhost", 9000);
//            System.out.println("connect success to chat server");
//
//            sender = new MessageSender(socket);
//            receiver = new MessageReceiver(socket);
//            receiver.start();
//            
//            mainFrame = new MainFrame();
//            lobbyFrame = new LobbyFrame();
//            chatPanelMap.put(OPEN_CHAT_NAME, lobbyFrame.getChatPanel());
//            chatRoomUserListPanelMap.put(OPEN_CHAT_NAME, lobbyFrame.getChatRoomUserListPanel());
//            
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//}
