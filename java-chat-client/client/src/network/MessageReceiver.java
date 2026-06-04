package network;

import app.Application;
import domain.ChatLog;
import domain.ChatRoom;
import domain.User;
import dto.request.RefreshRequest;
import dto.request.admin.GetAllUsersRequest;
import dto.request.admin.GetChatLogsRequest;
import dto.request.friend.FriendListRequest;
import dto.request.privatechat.PrivateChatCreateRequest;
import dto.response.*;
import dto.response.admin.AdminAddUserResultResponse;
import dto.response.admin.AdminChatLogListResponse;
import dto.response.admin.AdminChatRoomListResponse;
import dto.response.admin.AdminRoomUserListResponse;
import dto.response.admin.AdminTrashActionResultResponse;
import dto.response.admin.AdminTrashUserListResponse;
import dto.response.admin.AdminUpdateUserResultResponse;
import dto.response.admin.AdminUserListResponse;
import dto.response.admin.BlockUserResponse;
import dto.response.admin.UserStatusListResponse;
import dto.response.friend.FriendAddResultResponse;
import dto.response.friend.FriendListResponse;
import dto.response.friend.FriendSearchResultResponse;
import dto.response.privatechat.PrivateChatCreateResultResponse;
import dto.response.privatechat.PrivateChatRoomListResultResponse;
import dto.response.register.IdCheckResponse;
import dto.type.DtoType;
import dto.type.MessageType;
import view.dialog.EmoticonSelectDialog;
import view.frame.ChatFrame;
import view.frame.FindIdFrame;
import view.frame.LobbyFrame;
import view.frame.MainFrame;
import view.frame.ResetPwFrame;
import view.frame.admin.AdminChatLogFrame;
import view.frame.admin.AdminMainFrame;
import view.frame.admin.AdminRoomUserListFrame;
import view.panel.ChatPanel;
import view.panel.ChatRoomUserListPanel;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class MessageReceiver extends Thread {

    Socket socket;

    public MessageReceiver(Socket socket) {
        this.socket = socket;
        System.out.println("[DEBUG] MessageReceiver 생성됨 - " + this);
    }

    @Override
    public void run() {
        super.run();

        try {
        	BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        	
            while (true) {
                
                String str = reader.readLine();
                if (str == null) {
                    try {
                        socket.close();
                        System.out.println(Application.me.getName() + "'s socket is closed.");
                    } catch(Exception e) {
                        e.printStackTrace();
                    }

                    System.out.println("disconnect");
                    break; // 스레드 종료만 하고 프로그램은 계속 실행
                }
                System.out.println("서버에서 수신한 원문 :" +str);            
                String[] token = str.split(":", 2);
                DtoType type = DtoType.valueOf(token[0]);
                String message = token[1];

                processReceivedMessage(type, message);

                Thread.sleep(300);
            }
        }
        catch (Exception e) {
            try {
                System.out.println("socket error (can't get socket input stream)");
                socket.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        }

    }

    private void processReceivedMessage(DtoType type, String message) {
//        System.out.println("클라이언트 받은 메시지: "+ message);
        

        switch (type) {
        	case IDCHECK:
        		Application.idCheckRes.setIdcheck(message);
        		System.out.println("최종:"+Application.idCheckRes.getIdCheck());
				if( "false".equals(Application.idCheckRes.getIdCheck())) {
					JOptionPane.showMessageDialog(null,
		                    "중복된 아이디가 존재합니다.", "Message", JOptionPane.ERROR_MESSAGE);
				} else if("true".equals(Application.idCheckRes.getIdCheck())) {
					JOptionPane.showMessageDialog(null,
		                    "사용 가능한 아이디 입니다.", "Message", JOptionPane.INFORMATION_MESSAGE);
				}
        		break;
        	case NICKNAMECHECK:
        		Application.nicknameCheckRes.setNicknamecheck(message);
        		System.out.println("최종:"+Application.nicknameCheckRes.getNicknameCheck());
				if( "false".equals(Application.nicknameCheckRes.getNicknameCheck())) {
					JOptionPane.showMessageDialog(null,
		                    "중복된 닉네임이 존재합니다.", "Message", JOptionPane.ERROR_MESSAGE);
				} else if("true".equals(Application.nicknameCheckRes.getNicknameCheck())) {
					JOptionPane.showMessageDialog(null,
		                    "사용 가능한 닉네임 입니다.", "Message", JOptionPane.INFORMATION_MESSAGE);
				}
        		break;
        	case LOGINCHECK:{
        	    // ex) message = "true,true" or "false,false"
        	    String[] parts = message.split(",");
        	    String loginCheck = parts[0].trim();  // "true" or "false"
        	    boolean isAdmin = parts.length > 1 && Boolean.parseBoolean(parts[1]);
        	    
        	    Application.isAdmin = isAdmin;//어드민 여부

        	    System.out.println("[클라이언트 메시지리시버 로그인체크] 로그인 결과: " + loginCheck + ", 관리자 여부: " + isAdmin);

        	    SwingUtilities.invokeLater(() -> {
        	        if ("true".equals(loginCheck)) {
        	            if (isAdmin) {
        	                System.out.println("[클라이언트 메시지리시버 로그인체크]관리자 로그인 감지됨 관리자 전용 프레임 실행");
        	                if (Application.loginFrame != null) Application.loginFrame.dispose();
        	                new AdminMainFrame();  //관리자 전용 프레임 실행
        	            } else {
        	                System.out.println("일반 사용자 로그인");
        	                if (Application.loginFrame != null) Application.loginFrame.dispose();
        	                if (Application.mainFrame != null) Application.mainFrame.setVisible(true);
        	                

        	            }
        	        } else {
        	            JOptionPane.showMessageDialog(
        	                null,
        	                "로그인 정보가 일치하지 않습니다.",
        	                "오류",
        	                JOptionPane.ERROR_MESSAGE
        	            );
        	        }
        	    });
        	    break;
        	}
            case LOGIN:
            	if (Application.isAdmin) {
                    System.out.println("[클라이언트 메시지리시버 로그인] 관리자 계정이므로 LOGIN 응답 무시");
                    break;
                }
            	
                InitResponse initRes = new InitResponse(message);
                Application.chatRooms = initRes.getChatRooms();
                Application.users = initRes.getUsers();
                
                System.out.println("친구 목록 불러오기");
                Application.sender.sendMessage(new FriendListRequest(Application.me.getId()));//친구 목록 불러오기

                //LobbyFrame.chatRoomUserListPanel.paintChatUsers(Application.users); // 전체 리스트
                //LobbyFrame.chatRoomListPanel.paintChatRoomList();
                break;
                
            case MESSAGE: {
                System.out.println("메시지리시버 메시지: " + message);
                MessageResponse messageRes = new MessageResponse(message);
                String roomName = messageRes.getChatRoomName();

                ChatPanel chatpanel = Application.chatPanelMap.get(roomName);

                // 채팅방이 안 열려 있으면 그냥 무시 (자동 생성 X)
                if (chatpanel == null) {
                    System.out.println("[WARN] '" + roomName + "' 채팅방이 닫혀 있어 메시지를 표시하지 않습니다.");
                    System.out.println("현재 열린 채팅방 목록: " + Application.chatPanelMap.keySet());
                    return;
                }

                // 열린 채팅방이라면 메시지 추가
                chatpanel.addMessage(
                    messageRes.getMessageType(),
                    messageRes.getUserName(),
                    messageRes.getMessage()
                );

                System.out.println("메시지 리시버 chatPanelMap keys: " + Application.chatPanelMap.keySet());
                break;
            }

//            case MESSAGE:
//            	System.out.println("메시지리시버 메시지" + message);
//                MessageResponse messageRes = new MessageResponse(message);
//                Application.chatPanelMap.get(messageRes.getChatRoomName()).addMessage(messageRes.getMessageType(), messageRes.getUserName(), messageRes.getMessage());
//                System.out.println("메시지 리시버 chatPanelMap keys: " + Application.chatPanelMap.keySet());
//                
//                
//                break;
            
            case CREATE_CHAT:
                CreateChatRoomResponse createChatRoomResponse = new CreateChatRoomResponse(message);
                String chatRoomName = createChatRoomResponse.getName();

                SwingUtilities.invokeLater(() -> {
                    ChatFrame chatFrame = new ChatFrame(chatRoomName);
                    Application.chatPanelMap.put(chatRoomName, chatFrame.getChatPanel());
                    Application.chatRoomUserListPanelMap.put(chatRoomName, chatFrame.getChatRoomUserListPanel());
                });
                break;
            case USER_LIST:{
            	 
            	System.out.println("유저리스트" + message);
            	UserListResponse res = new UserListResponse(message);
            	String roomName = res.getChatRoomName();
                List<User> users = res.getUsers();
                
                //로비 프레임에 유저 리스트 추가
//                Application.lobbyFrame.getChatRoomUserListPanel().paintChatUsers(users);
//                
                
                ChatRoomUserListPanel panel = Application.chatRoomUserListPanelMap.get(roomName);
                if (panel != null) {
                    panel.paintChatUsers(users);
                    System.out.println("[유저 목록 갱신 완료] " + roomName + " (" + users.size() + "명)");
                } else {
                	 // 패널이 아직 없으면 캐싱
                    System.out.println("[INFO] 패널 없어 USER_LIST 캐싱: " + roomName);
                    Application.cachedUserList.put(roomName, users);  // ← 새 Map 필요
                }

                break;

            }
            case CHAT_ROOM_LIST:
                System.out.println("[메시지리시버 CHAT_ROOM_LIST]" + message);
                ChatRoomListResponse chatRoomListRes = new ChatRoomListResponse(message);
                Application.chatRooms = chatRoomListRes.getChatRooms();

                if (MainFrame.chatRoomListPanel != null) {
                    MainFrame.chatRoomListPanel.paintChatRoomList();
                } else {
                    System.out.println("[WARN] MainFrame.chatRoomListPanel이 아직 초기화되지 않았습니다.");
                }
                break;
//            case CHAT_ROOM_LIST:
//            	System.out.println("[메시지리시버 CHAT_ROOM_LIST]" + message);
//                ChatRoomListResponse chatRoomListRes = new ChatRoomListResponse(message);
//                Application.chatRooms = chatRoomListRes.getChatRooms();
//                MainFrame.chatRoomListPanel.paintChatRoomList();
//                break;
           
            case USER_INFO:
                System.out.println("유저 정보 수신: " + message);
                UserInfoResponse userInfoRes = new UserInfoResponse(message);
                Application.me = userInfoRes.getUser();
                
                if (Application.friendListPanel != null) {
                    Application.friendListPanel.updateMyProfile();
                
//                System.out.println("저장된 Application.me 정보 ↓");
//                System.out.println(" - ID: " + Application.me.getId());
//                System.out.println(" - Nickname: " + Application.me.getNickname());
//                System.out.println(" - StatusMessage: " + Application.me.getStatusMessage());
//
//                String base64 = Application.me.getProfilePhotoBase64();
//                if (base64 == null) {
//                    System.out.println(" - ProfilePhoto: null");
//                } else {
//                    System.out.println(" - ProfilePhoto(Base64 length): " + base64.length());
//                }
//
//                System.out.println("====================================\n");
                

                }

//                Application.mainFrame.setIdMarkLabelText(Application.me.getId());
//                Application.mainFrame.setNicknameMarkLabelText(Application.me.getNickname());
                break;
                
            case USER_STATUS_LIST: {
                System.out.println("[ADMIN] USER_STATUS_LIST 수신 → " + message);

                UserStatusListResponse res = new UserStatusListResponse(message);

                if (Application.adminMainFrame != null) {
                    Application.adminMainFrame.updateUserStatusTable(res.getUserList());
                } else {
                    System.out.println("[WARN] AdminMainFrame이 초기화되지 않았습니다.");
                }
                break;
            }

            
            case BLOCK_USER_RESULT: {
                System.out.println("[ADMIN] 사용자 차단 결과 수신 → " + message);
                BlockUserResponse res = new BlockUserResponse(message);

                if (res.isSuccess()) {
                    String actionText = "BLOCK".equalsIgnoreCase(res.getAction()) ? "차단" : "차단 해제";
                    JOptionPane.showMessageDialog(null,
                            "사용자 '" + res.getUserId() + "' " + actionText + " 완료.",
                            "성공", JOptionPane.INFORMATION_MESSAGE);

                    if (Application.adminMainFrame != null) {
                        Application.adminMainFrame.requestUserStatus();
                    }
                } else {
                    JOptionPane.showMessageDialog(null,
                            "사용자 '" + res.getUserId() + "' " +
                            ("BLOCK".equalsIgnoreCase(res.getAction()) ? "차단" : "차단 해제") +
                            " 실패. (DB 오류)",
                            "오류", JOptionPane.ERROR_MESSAGE);
                }
                break;
            }

            case BLOCKED_LOGIN: {
                String blockedUser = message.trim();
                System.out.println("[클라이언트] 차단된 계정 알림 수신 → " + blockedUser);

                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(
                            null,
                            "해당 계정(" + blockedUser + ")은 관리자에 의해 차단되었습니다.\n프로그램을 종료합니다.",
                            "계정 차단",
                            JOptionPane.ERROR_MESSAGE
                    );
                    // 현재 열려있는 모든 창 종료
                    try {
                        if (Application.mainFrame != null) Application.mainFrame.dispose();
                        if (Application.loginFrame != null) Application.loginFrame.dispose();
                        if (Application.lobbyFrame != null) Application.lobbyFrame.dispose();
                        if (Application.chatPanelMap != null) {
                            Application.chatPanelMap.clear();
                        }

                        // 소켓 종료
                        if (Application.socket != null && !Application.socket.isClosed()) {
                            Application.socket.close();
                        }

                    } catch (Exception ex) {
                        System.err.println("[클라이언트] 창 종료 중 오류: " + ex.getMessage());
                    }
                    
                    System.exit(0);
                });
                break;
            }
            case ADMIN_CHAT_ROOM_LIST: {
                System.out.println("[클라이언트] 어드민 전체 채팅방 목록 수신: " + message);
                AdminChatRoomListResponse res = new AdminChatRoomListResponse(message);

                java.util.List<Object[]> tableData = new java.util.ArrayList<>();
                for (AdminChatRoomListResponse.Row r : res.getRows()) {
                    tableData.add(new Object[]{ r.roomName, r.ownerId, r.createdAt, r.memberCount });
                }

                javax.swing.SwingUtilities.invokeLater(() -> {
                    if (Application.adminMainFrame != null && Application.adminMainFrame.getOpenChatPanel() != null) {
                        Application.adminMainFrame.getOpenChatPanel().updateChatRoomList(tableData);
                    } else {
                        System.out.println("[WARN] AdminChatRoomListPanel이 아직 생성되지 않았습니다.");
                    }
                });
                break;
            }



            
            case ADMIN_ROOM_USER_LIST: {
                dto.response.admin.AdminRoomUserListResponse res =
                    new dto.response.admin.AdminRoomUserListResponse(message);

                java.util.List<Object[]> data = new java.util.ArrayList<>();
                for (dto.response.admin.AdminRoomUserListResponse.Row r : res.getRows()) {
                    data.add(new Object[]{ r.getUserId(), r.getNickname(), r.getName(), r.getEmail() });
                }

                javax.swing.SwingUtilities.invokeLater(() -> {
                    // 열린 프레임이 있으면 갱신, 없으면 새로 띄움
                    view.frame.admin.AdminRoomUserListFrame frame =
                        app.Application.adminRoomUserFrames.get(res.getRoomName());
                    if (frame != null) {
                        frame.updateRows(data); // 자동 새로고침
                    } else {
                        new view.frame.admin.AdminRoomUserListFrame(res.getRoomName(), data).setVisible(true);
                    }
                });
                break;
            }
            

            case FORCE_EXIT_RESULT: {
                // e.g. "ROOM_A,user42,true"
                String[] p = message.split(",", -1);
                String roomName = p[0];
                String userId   = p[1];
                boolean success = Boolean.parseBoolean(p[2]);

                if (success) {
                    try {
                        new network.MessageSender(app.Application.socket)
                            .sendMessage(new dto.request.admin.GetRoomUsersRequest(roomName));
                    } catch (Exception ignore) {}
                    javax.swing.JOptionPane.showMessageDialog(null,
                        "사용자 '" + userId + "' 강제퇴장 완료.",
                        "성공", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                } else {
                    javax.swing.JOptionPane.showMessageDialog(null,
                        "강제퇴장 실패: " + userId,
                        "실패", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
                break;
            }
            
            case FORCE_EXIT_NOTICE: {
                String roomName = message.trim(); // 예: "OPEN_CHAT"
                System.out.println("[CLIENT] 강제퇴장 통지 수신 → " + roomName);

                // EDT(UI 스레드)에서 안전하게 실행
                SwingUtilities.invokeLater(() -> {
                    try {
                        // 열린 채팅창 닫기
                        JFrame frame = app.Application.openChatFrames.get(roomName);
                        if (frame != null) {
                            frame.dispose();
                            app.Application.openChatFrames.remove(roomName);
                            System.out.println("[CLIENT] '" + roomName + "' 채팅창 닫힘 (강제퇴장)");
                        } else {
                            System.out.println("[CLIENT] '" + roomName + "' 채팅창이 열려 있지 않음");
                        }

                        // 사용자에게 안내 메시지
                        JOptionPane.showMessageDialog(null,
                                "관리자에 의해 '" + roomName + "' 방에서 퇴장되었습니다.",
                                "강제퇴장", JOptionPane.WARNING_MESSAGE);

                        // 내 방 목록 새로고침 요청 (서버에 다시 요청)
                        try {
                            new MessageSender(Application.socket)
                                    .sendMessage(new dto.request.RefreshRequest(Application.me.getId()));
                        } catch (Exception ex) {
                            System.err.println("[CLIENT] 방 목록 새로고침 요청 실패: " + ex.getMessage());
                        }

                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });

                break;
            }
            
            case ADMIN_CHAT_LOG_LIST: {
                System.out.println("[클라이언트] 채팅 내역 수신: " + message);
                AdminChatLogListResponse res =
                    new AdminChatLogListResponse(message);

                java.util.List<Object[]> tableData = new java.util.ArrayList<>();
                for (var r : res.getRows()) {
                    tableData.add(new Object[]{ r.ts, r.userId, r.nickname, r.type, r.message });
                }

                javax.swing.SwingUtilities.invokeLater(() -> {
                    var existing = Application.adminChatLogFrames.get(res.getRoomName());
                    if (existing != null) {
                        existing.updateRows(tableData);
                        existing.toFront();
                    } else {
                        var f = new AdminChatLogFrame(res.getRoomName(), tableData);
                        app.Application.adminChatLogFrames.put(res.getRoomName(), f);
                        f.setVisible(true);
                    }
                });
                break;
            }
            
            case DELETE_CHAT_LOG_RESULT: {
                // payload: roomName^userId^timestamp^true/false
                String[] parts = message.split("\\^", 4);
                if (parts.length < 4) break;
                String roomName = parts[0];
                String userId   = parts[1];
                String ts       = parts[2];
                boolean success = Boolean.parseBoolean(parts[3]);

                javax.swing.SwingUtilities.invokeLater(() -> {
                    if (success) {
                        JOptionPane.showMessageDialog(null,
                                "채팅이 삭제되었습니다.\n(" + ts + ", " + userId + ")",
                                "삭제 완료", JOptionPane.INFORMATION_MESSAGE);

                        // 자동 새로고침: 해당 방 로그 다시 요청
                        try {
                            new MessageSender(Application.socket).sendMessage(new GetChatLogsRequest(roomName));
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(null,
                                    "채팅 내역 새로고침 실패: " + ex.getMessage(),
                                    "오류", JOptionPane.ERROR_MESSAGE);
                        }
                    } else {
                        JOptionPane.showMessageDialog(null,
                                "채팅 삭제에 실패했습니다.",
                                "삭제 실패", JOptionPane.ERROR_MESSAGE);
                    }
                });
                break;
            }
            
            // 어드민 채팅방 리스트 에서 삭제
            case DELETE_CHAT_ROOM_RESULT: {
                // message 형식: roomName,true/false
                String[] parts = message.split(",", 2);
                if (parts.length < 2) break;
                String roomName = parts[0];
                boolean success = Boolean.parseBoolean(parts[1]);

                javax.swing.SwingUtilities.invokeLater(() -> {
                    if (success) {
                        JOptionPane.showMessageDialog(null,
                                "'" + roomName + "' 채팅방이 삭제되었습니다.",
                                "삭제 완료", JOptionPane.INFORMATION_MESSAGE);

                        // 어드민 채팅방 리스트 새로고침
                        if (Application.adminMainFrame != null) {
                            Application.adminMainFrame.requestOpenChatRooms();
                        }
                    } else {
                        JOptionPane.showMessageDialog(null,
                                "'" + roomName + "' 채팅방 삭제에 실패했습니다.",
                                "삭제 실패", JOptionPane.ERROR_MESSAGE);
                    }
                });
                break;
            }
            
            // 사용자들방에서 삭제 처리
            case CHAT_ROOM_DELETED: {
                String roomName = message.trim();
                System.out.println("[CLIENT] 채팅방 삭제 알림 수신 → " + roomName);

                javax.swing.SwingUtilities.invokeLater(() -> {
                    try {
                        // 열려 있는 채팅창 닫기
                        javax.swing.JFrame frame =
                                Application.openChatFrames != null
                                        ? Application.openChatFrames.get(roomName)
                                        : null;
                        if (frame != null) {
                            frame.dispose();
                            if (Application.openChatFrames != null) {
                                Application.openChatFrames.remove(roomName);
                            }
                        }

                        // 안내 메시지
                        JOptionPane.showMessageDialog(null,
                                "관리자에 의해 '" + roomName + "' 채팅방이 삭제되었습니다.",
                                "채팅방 삭제됨", JOptionPane.WARNING_MESSAGE);

                        // 내 채팅방 목록 새로고침 요청
                        try {
                            new MessageSender(Application.socket).sendMessage(new RefreshRequest(Application.me.getId()));
                            // 또는 REQUEST_MY_ROOMS 사용 중이면 거기에 맞춰 변경
                        } catch (Exception ex) {
                            System.err.println("[CLIENT] 방 목록 새로고침 요청 실패: " + ex.getMessage());
                        }

                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });

                break;
            }
            
//            case CHAT_HISTORY: {
//                ChatHistoryResponse res = new ChatHistoryResponse(message);
//                String roomName = res.getRoomName();
//                ChatPanel panel = Application.chatPanelMap.get(roomName);
//                if (panel == null) break;
//
//                for (ChatLog log : res.getLogs()) {
//                    // userName 문자열을 현재 구조와 동일하게 만든다
//                    String userName = log.getNickname() + "(" + log.getUserId() + ")";
//                    String msg      = log.getMessage();
//
//                    // ★ 기존 실시간 메시지와 완전히 동일한 경로 사용
//                    panel.addMessage(MessageType.CHAT, userName, msg);
//                }
//                break;
//            }
            case CHAT_HISTORY: {
                ChatHistoryResponse res = new ChatHistoryResponse(message);
                String roomName = res.getRoomName();
                List<ChatLog> logs = res.getLogs();

                // 이미 열린 방이면 중복 생성 방지
                if (Application.chatPanelMap.containsKey(roomName)) {
                    break;
                }

                // 1) ChatFrame 생성 (지금!)
                ChatFrame chatFrame = new ChatFrame(roomName);

                ChatPanel panel = chatFrame.getChatPanel();
                Application.chatPanelMap.put(roomName, panel);
                Application.chatRoomUserListPanelMap.put(roomName, chatFrame.getChatRoomUserListPanel());

                // 2) 화면을 띄우기 전에 history 전부 채우기
                for (ChatLog log : logs) {

                    String userName = log.getNickname() + "(" + log.getUserId() + ")";
                    String msg = log.getMessage();

                    // ChatPanel.addMessage() 사용해 기존 로직과 동일하게 처리
                    panel.addMessage(MessageType.CHAT, userName, msg);
                }

                // 3) 채팅이 다 채워진 뒤에 화면 띄우기 → 로딩 안 보임
                SwingUtilities.invokeLater(() -> chatFrame.setVisible(true));
                break;
            }


            
            case SEND_EMAIL_CODE_RESULT: {
            	System.out.println("[메시지 리시버] SEND_EMAIL_CODE_RESULT : " + message);
                String result = message.trim();
                System.out.println("[메시지 리시버] SEND_EMAIL_CODE_RESULT : " + result);
                

                if (result.equals("OK")) {
                    JOptionPane.showMessageDialog(null,
                            "입력하신 정보가 확인되었습니다.\n이메일로 인증번호가 발송되었습니다.");
                }
                else if (result.equals("NO_USER")) {
                    JOptionPane.showMessageDialog(null,
                            "입력하신 이름, 생년월일, 이메일과 일치하는 회원이 없습니다.",
                            "오류", JOptionPane.ERROR_MESSAGE);
                }
                else {
                    JOptionPane.showMessageDialog(null,
                            "이메일 전송 중 오류가 발생했습니다.",
                            "오류", JOptionPane.ERROR_MESSAGE);
                }
                break;
            }

            
            case VERIFY_EMAIL_CODE_RESULT: {
                // message 예: "true,user123"
            	System.out.println("[메시지 리시버] VERIFY_EMAIL_CODE_RESULT : " + message);
                String[] parts = message.split(",", 2);
                boolean ok = Boolean.parseBoolean(parts[0]);
                String userId = parts.length > 1 ? parts[1] : null;

                if (ok) {
                    JOptionPane.showMessageDialog(null,
                            "이메일 인증이 완료되었습니다.\n\n" 
                            ,"이메일 인증 완료",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    FindIdFrame.emailVerified = true;
                    ResetPwFrame.emailVerified = true;
                } else {
                    JOptionPane.showMessageDialog(null,
                            "인증 실패. 인증번호가 틀렸거나 만료되었습니다.",
                            "오류",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
                break;
            }
            

            case FIND_ID_RESULT: {
                String foundId = message.trim();

                if ("NOT_FOUND".equals(foundId)) {
                    JOptionPane.showMessageDialog(null, "일치하는 아이디가 없습니다.");
                } else {
                    JOptionPane.showMessageDialog(null,
                        "회원님의 아이디는 다음과 같습니다:\n\n" + foundId,
                        "아이디 찾기 결과",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                }
                break;
            }
            
            
            case SEND_PW_EMAIL_CODE_RESULT: {

                if (message.equals("OK")) {
                    JOptionPane.showMessageDialog(null,
                            "계정 정보가 확인되었습니다.\n이메일로 인증번호를 발송했습니다.");
                }
                else if (message.equals("NO_USER")) {
                    JOptionPane.showMessageDialog(null,
                            "입력하신 정보와 일치하는 회원이 없습니다.",
                            "오류", JOptionPane.ERROR_MESSAGE);
                }
                else {
                    JOptionPane.showMessageDialog(null,
                            "이메일 전송 실패.",
                            "오류", JOptionPane.ERROR_MESSAGE);
                }
                break;
            }
            
            case UPDATE_PASSWORD_RESULT: {

                if (message.equals("OK")) {
                    JOptionPane.showMessageDialog(null,
                            "비밀번호가 성공적으로 변경되었습니다.",
                            "변경 완료",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } else {
                    JOptionPane.showMessageDialog(null,
                            "비밀번호 변경 실패.",
                            "오류", JOptionPane.ERROR_MESSAGE);
                }
                break;
            }
            
            case FRIEND_SEARCH_RESULT: {

                FriendSearchResultResponse res = new FriendSearchResultResponse(message);

                SwingUtilities.invokeLater(() -> {

                    if (!res.isFound()) {
                        if ("SELF".equals(res.getErrorType())) {
                            JOptionPane.showMessageDialog(null,
                                "자기 자신은 친구로 추가할 수 없습니다.",
                                "안내", JOptionPane.WARNING_MESSAGE);
                        } else if ("NOT_FOUND".equals(res.getErrorType())) {
                            JOptionPane.showMessageDialog(null,
                                "해당 아이디의 사용자가 존재하지 않습니다.",
                                "검색 실패", JOptionPane.WARNING_MESSAGE);
                        }

                        Application.addFriendFrame.showSearchResult(res);
                        return;
                    }

                    Application.addFriendFrame.showSearchResult(res);
                });
                break;
            }

            
            case FRIEND_ADD_RESULT: {
                FriendAddResultResponse res = new FriendAddResultResponse(message);

                SwingUtilities.invokeLater(() -> {
                    if (res.isSuccess()) {
                        JOptionPane.showMessageDialog(null,
                                "친구가 추가되었습니다.\n" + res.getNickname() + "(" + res.getFriendId() + ")",
                                "친구 추가 완료",
                                JOptionPane.INFORMATION_MESSAGE);

                        // 친구 리스트 패널에 반영
                        System.out.println("[메시지리시버] FRIEND_ADD_RESULT 상태 메시지:" + res.getStatus());
                        if (Application.friendListPanel != null) {
                        	FriendListResponse.Friend f = new FriendListResponse.Friend();
                    		f.userId = res.getFriendId();
                    		f.nickname = res.getNickname();
                    		f.status = res.getStatus();
                    		f.base64 = res.getBase64();

                    		Application.friendListPanel.addFriend(f);
                        }
                    } else {
                        JOptionPane.showMessageDialog(null,
                                "친구 추가에 실패했습니다.",
                                "오류",
                                JOptionPane.ERROR_MESSAGE);
                    }
                });
                
                System.out.println("[DEBUG] MessageReceiver에서 friendListPanel = " + Application.friendListPanel);

                break;
            }
//            
            
            
//            case FRIEND_LIST_RESULT: {
//                FriendListResponse res = new FriendListResponse(message);
//
//                SwingUtilities.invokeLater(() -> {
//                    if (Application.friendListPanel != null) {
//                        Application.friendListPanel.setFriendList(res.getList());
//                    }
//                });
//                break;
//            }
            


            case FRIEND_LIST_RESULT: {
                // message = "user1|nick1|status1|base64;user2|nick2|..."
                dto.response.friend.FriendListResponse res =
                        new dto.response.friend.FriendListResponse(message);

                // 캐시 갱신
                Application.friendCache.clear();
                Application.friendCache.addAll(res.getList());

                // FriendListPanel 같은 곳에도 반영하고 싶으면 여기서 panel.setFriends(...) 호출
                if (Application.friendListPanel != null) {
                    Application.friendListPanel.setFriendList(res.getList());
                }

                break;
            }

           
            case PRIVATE_CHAT_CREATE_RESULT: {
                PrivateChatCreateResultResponse res =
                    new PrivateChatCreateResultResponse(message);

                int roomId = res.getRoomId();
                String roomName = res.getRoomName();

                SwingUtilities.invokeLater(() -> {
                    view.frame.ChatFrame chatFrame = new view.frame.ChatFrame(roomName);
                    Application.chatPanelMap.put(roomName, chatFrame.getChatPanel());
                    Application.chatRoomUserListPanelMap.put(roomName, chatFrame.getChatRoomUserListPanel());
                    chatFrame.setVisible(true);
                });
                break;
            }

//            case PRIVATE_CHAT_ROOM_LIST_RESULT: {
//               PrivateChatRoomListResultResponse res =
//                    new PrivateChatRoomListResultResponse(message);
//
//                SwingUtilities.invokeLater(() -> {
//                    if (Application.privateChatRoomListPanel != null) {
//                        Application.privateChatRoomListPanel.setRooms(res.getRows());
//                    }
//                });
//                break;
//            }
            
            case PRIVATE_CHAT_ROOM_LIST_RESULT: {

                PrivateChatRoomListResultResponse res =
                        new PrivateChatRoomListResultResponse(message);

                // 1) FriendProfile에서 targetUserId 셋팅해놓은 경우 탐색
                String targetId = Application.pendingPrivateChatTarget;

                if (targetId != null) {

                    String foundRoom = null;

                    for (PrivateChatRoomListResultResponse.Row r : res.getRows()) {

                        // 방 이름 규칙: room_12_34 같은 구조라면 이 부분을 바꿔야 함
                        if (r.roomName.contains(targetId)) {
                            foundRoom = r.roomName;
                            break;
                        }
                    }

                    // 2-1) 기존 방이 존재함 → 그 방으로 입장
                    if (foundRoom != null) {

                        Application.pendingPrivateChatTarget = null;

                        Application.sender.sendMessage(
                                new dto.request.EnterChatRequest(foundRoom, Application.me.getId())
                        );
                        break;
                    }

                    // 2-2) 기존 방이 없음 → 새 방 생성 요청
                    Application.sender.sendMessage(
                            new PrivateChatCreateRequest(Application.me.getId(), targetId)
                    );

                    Application.pendingPrivateChatTarget = null;
                    break;
                }

                // (기존 UI 갱신)
                SwingUtilities.invokeLater(() -> {
                    if (Application.privateChatRoomListPanel != null) {
                        Application.privateChatRoomListPanel.setRooms(res.getRows());
                    }
                });

                break;
            }

            
            
//            case GET_PRIVATE_CHAT_ROOMS_RESULT: {
//                System.out.println("[CLIENT] 일반 채팅방 목록 수신 → " + message);
//
//                // message 예: GET_PRIVATE_CHAT_ROOMS_RESULT:roomA,2025-11-23,2|roomB,2025-11-22,4
//
//                String body = message.split(":", 2)[1];
//                List<Object[]> rows = new ArrayList<>();
//
//                if (!body.isBlank()) {
//                    String[] splitRows = body.split("\\|");
//                    for (String r : splitRows) {
//                        String[] t = r.split(",", 3);
//                        if (t.length < 3) continue;
//
//                        rows.add(new Object[]{
//                                t[0], // 방이름
//                                t[1], // 생성일자
//                                t[2]  // 참여인원
//                        });
//                    }
//                }
//
//                if (Application.adminMainFrame != null) {
//                    Application.adminMainFrame
//                            .getPrivateChatPanel()
//                            .updatePrivateChatRoomList(rows);
//                }
//                break;
//            }
            
            case GET_PRIVATE_CHAT_ROOMS_RESULT: {
                System.out.println("[ADMIN] 일반채팅방 목록 수신 → " + message);

                // 이미 MessageReceiver.run()에서 ":" 기준으로 분리됨
                // message = "roomA,2025-11-23,2|roomB,2025-11-22,4"
                String body = message;

                List<Object[]> rows = new ArrayList<>();

                if (!body.isBlank()) {
                    String[] splitRows = body.split("\\|");
                    for (String r : splitRows) {
                        String[] t = r.split(",", 3);
                        if (t.length < 3) continue;

                        rows.add(new Object[]{
                                t[0],   // 방 이름
                                t[1],   // 생성일자
                                t[2]    // 인원수
                        });
                    }
                }

                SwingUtilities.invokeLater(() -> {
                    if (Application.adminMainFrame != null) {
                        Application.adminMainFrame.getPrivateChatPanel()
                                .updatePrivateChatRoomList(rows);
                    }
                });

                break;
            }
            
            
         // MessageReceiver.java 안의 GET_ALL_USERS_RESULT 케이스 – 이렇게 교체

            case GET_ALL_USERS_RESULT: {

                // message 는 "id^name^nickname^email^...|id^name^..." 부분만 들어옴
                dto.response.admin.AdminUserListResponse res =
                        new dto.response.admin.AdminUserListResponse(message);

                List<Object[]> rows = new ArrayList<>();
                for (var r : res.getRows()) {
                    rows.add(new Object[]{
                            r.id,           // 아이디
                            r.name,         // 이름
                            r.nickname,     // 닉네임
                            r.email,        // 이메일
                            r.gender,       // 성별
                            r.birthday,     // 생일
                            r.phone,        // 휴대폰번호
                            r.address,      // 주소
                            r.addressDetail,// 상세주소
                            r.postNumber,   // 우편번호
                            r.statusMessage // 상태메시지
                    });
                }

                SwingUtilities.invokeLater(() -> {
                    if (Application.adminMainFrame != null &&
                        Application.adminMainFrame.getUserListPanel() != null) {

                        Application.adminMainFrame.getUserListPanel().updateUserList(rows);
                    }
                });

                break;
            }

//            case GET_ALL_USERS_RESULT: {
//                AdminUserListResponse res = new AdminUserListResponse(message);
//
//                List<Object[]> rows = new ArrayList<>();
//                for (var r : res.getRows()) {
//                    rows.add(new Object[]{
//                            r.id,
//                            r.nickname,
//                            r.gender,
//                            r.birthday,
//                            r.phone,
//                            r.address,
//                            r.addressDetail,
//                            r.postNumber,
//                            r.statusMessage
//                    });
//                }
//
//                SwingUtilities.invokeLater(() -> {
//                    Application.adminMainFrame.getUserListPanel().updateUserList(rows);
//                });
//
//                break;
//            }
            
            case ADMIN_ADD_USER_RESULT: {
                AdminAddUserResultResponse res = new AdminAddUserResultResponse(message);
                System.out.println(res.isSuccess());
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(
                            null,
                            (res.isSuccess()
                                    ? "회원 추가 성공: " + res.getUserId()
                                    : "회원 추가 실패: " + res.getMessage()),
                            res.isSuccess() ? "성공" : "실패",
                            res.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE
                    );

                    // 목록 새로고침
                    if (Application.adminMainFrame != null &&
                        Application.adminMainFrame.getUserListPanel() != null) {
                        Application.adminMainFrame.getUserListPanel().requestUserList();
                    }
                });
                break;
            }
            
            case ADMIN_UPDATE_USER_RESULT: {
                AdminUpdateUserResultResponse res = new AdminUpdateUserResultResponse(message);

                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(
                            null,
                            (res.isSuccess()
                                    ? "회원 정보 수정 성공: " + res.getUserId()
                                    : "회원 정보 수정 실패: " + res.getMessage()),
                            res.isSuccess() ? "성공" : "실패",
                            res.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE
                    );

                    // 성공 시 목록 자동 새로고침
                    if (res.isSuccess()) {
                        new MessageSender(Application.socket)
                                .sendMessage(new GetAllUsersRequest());
                    }
                });

                break;
            }
            
            case GET_TRASH_USERS_RESULT: {
                // prefix 제거
                if (message.startsWith("GET_TRASH_USERS_RESULT:")) {
                    message = message.substring("GET_TRASH_USERS_RESULT:".length());
                }

                AdminTrashUserListResponse res = new AdminTrashUserListResponse(message);

                java.util.List<Object[]> rows = new java.util.ArrayList<>();
                for (var r : res.getRows()) {
                    rows.add(new Object[]{
                            r.id,
                            r.name,
                            r.nickname,
                            r.email,
                            r.gender,
                            r.birthday,
                            r.phone,
                            r.address,
                            r.addressDetail,
                            r.postNumber,
                            r.statusMessage
                    });
                }

                SwingUtilities.invokeLater(() -> {
                    if (Application.adminTrashFrame != null &&
                        Application.adminTrashFrame.getTrashPanel() != null) {
                        Application.adminTrashFrame.getTrashPanel().updateTrashList(rows);
                    }
                });

                break;
            }

            case ADMIN_TRASH_ACTION_RESULT: {
                AdminTrashActionResultResponse res =
                        new AdminTrashActionResultResponse(message);

                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(
                            null,
                            res.getMessage(),
                            res.isSuccess() ? "성공" : "실패",
                            res.isSuccess()
                                    ? JOptionPane.INFORMATION_MESSAGE
                                    : JOptionPane.ERROR_MESSAGE
                    );

                    // 액션 결과에 따라 목록 새로고침
                    String action = res.getAction();

                    if ("MOVE_TO_TRASH".equalsIgnoreCase(action)) {
                        // 메인 사용자 목록 갱신
                        if (Application.adminMainFrame != null &&
                            Application.adminMainFrame.getUserListPanel() != null) {
                            Application.adminMainFrame.getUserListPanel().requestUserList();
                        }
                    }

                    if ("MOVE_TO_TRASH".equalsIgnoreCase(action)
                            || "RESTORE".equalsIgnoreCase(action)
                            || "DELETE_ONE".equalsIgnoreCase(action)
                            || "DELETE_ALL".equalsIgnoreCase(action)) {

                        // 휴지통 목록 갱신
                        if (Application.adminTrashFrame != null &&
                            Application.adminTrashFrame.getTrashPanel() != null) {
                            Application.adminTrashFrame.getTrashPanel().requestTrashList();
                        }
                    }
                });

                break;
            }
            
         // network.MessageReceiver.run() 의 switch(type) 안

            case GROUP_CHAT_CREATE_RESULT: {
                // message = "roomId|roomName" 또는 "ERROR|메시지"
                if (message.startsWith("ERROR|")) {
                    String errMsg = message.substring("ERROR|".length());
                    javax.swing.SwingUtilities.invokeLater(() ->
                        javax.swing.JOptionPane.showMessageDialog(
                            null,
                            "그룹 채팅 생성 실패:\n" + errMsg,
                            "오류",
                            javax.swing.JOptionPane.ERROR_MESSAGE
                        )
                    );
                    break;
                }

                dto.response.group.GroupChatCreateResponse res =
                        new dto.response.group.GroupChatCreateResponse(message);

                int roomId = res.getRoomId();
                String roomName = res.getRoomName();

                System.out.println("[CLIENT] 그룹 채팅 생성 완료 → roomId=" + roomId + ", name=" + roomName);

                // 1) 내 1:1/그룹 채팅 리스트 새로고침
                Application.sender.sendMessage(
                        new dto.request.privatechat.PrivateChatRoomListRequest(
                                Application.me.getId()
                        )
                );

                // 2) 바로 입장 요청 (roomName 기준 사용 – 서버는 ROOM_NAME으로 처리)
                Application.sender.sendMessage(
                        new dto.request.EnterChatRequest(roomName, Application.me.getId())
                );

                break;
            }

//            
//            case CHAT_ROOM_USER_LIST_RESULT: {   // ← 네 DtoType 이름으로 교체
//
//                // 🔹 서버 응답 DTO 파싱
//                ChatRoomUserListResponse res = new ChatRoomUserListResponse(message);
//                String roomName = res.getChatRoomName();
//                List<User> users = res.toUserList();   // 예시: DTO → List<User>
//
//                // 🔹 이 방에 해당하는 패널 찾기
//                ChatRoomUserListPanel panel =
//                        Application.chatRoomUserListPanelMap.get(roomName);
//
//                if (panel != null) {
//                    panel.paintChatUsers(users);
//                } else {
//                    System.out.println("[WARN] UserListPanel not found for room: " + roomName);
//                }
//
//                break;
//            }
            
         // network.MessageReceiver.run() 의 switch(type) 안

            case WHISPER_CHAT_CREATE_RESULT: {

                if (message.startsWith("ERROR|")) {
                    String errMsg = message.substring("ERROR|".length());
                    javax.swing.SwingUtilities.invokeLater(() ->
                        javax.swing.JOptionPane.showMessageDialog(
                                null,
                                "귓속말 방 생성 실패:\n" + errMsg,
                                "오류",
                                javax.swing.JOptionPane.ERROR_MESSAGE
                        )
                    );
                    break;
                }

                dto.response.whisper.WhisperChatCreateResponse res =
                        new dto.response.whisper.WhisperChatCreateResponse(message);

                String roomName = res.getRoomName();

                System.out.println("[CLIENT] 귓속말 방 준비 완료 → " + roomName);

                // 이미 열려 있으면 경고만
                if (Application.chatPanelMap.containsKey(roomName)) {
                    javax.swing.SwingUtilities.invokeLater(() ->
                        javax.swing.JOptionPane.showMessageDialog(
                                null,
                                "이미 열려있는 귓속말 채팅방입니다.",
                                "알림",
                                javax.swing.JOptionPane.INFORMATION_MESSAGE
                        )
                    );
                    break;
                }

                // 1) 서버에 입장 요청
                Application.sender.sendMessage(
                        new dto.request.EnterChatRequest(roomName, Application.me.getId())
                );

                // 2) ChatFrame 생성 (오픈채팅과 동일 패턴이라면)
                javax.swing.SwingUtilities.invokeLater(() -> {
                    view.frame.ChatFrame chatFrame = new view.frame.ChatFrame(roomName);
                    Application.chatPanelMap.put(roomName, chatFrame.getChatPanel());
                    Application.chatRoomUserListPanelMap.put(roomName, chatFrame.getChatRoomUserListPanel());
                });

                break;
            }
            
         // MessageReceiver.run() 내부 switch(type)에서

            case EMOTICON_LIST_RESULT: {

                dto.response.emoticon.EmoticonListResponse res =
                        new dto.response.emoticon.EmoticonListResponse(message);

                java.util.List<dto.response.emoticon.EmoticonListResponse.Row> list = res.getList();

                javax.swing.SwingUtilities.invokeLater(() -> {
                    EmoticonSelectDialog dlg =
                            new EmoticonSelectDialog(Application.mainFrame, list);
                    dlg.setLocationRelativeTo(Application.mainFrame);
                    dlg.setVisible(true);

                    dto.response.emoticon.EmoticonListResponse.Row selected = dlg.getSelected();
                    if (selected != null) {
                        String currentRoom = Application.currentOpenRoomName; 
                        // 또는 현재 활성 ChatPanel의 roomName을 가져오는 로직으로 변경

                        String myId = Application.me.getId();

                        Application.sender.sendMessage(
                                new dto.request.emoticon.EmoticonSendRequest(
                                        currentRoom, myId, selected.emoId
                                )
                        );
                    }
                });

                break;
            }

            
            case SEND_EMOTICON: {
            	System.out.println("메시지 리시버 SEND_EMOTICON");
                dto.response.emoticon.EmoticonMessageResponse res =
                        new dto.response.emoticon.EmoticonMessageResponse(message);

                String roomName = res.getRoomName();
                String display  = res.getSenderDisplay();
                String base64   = res.getBase64();
                
                System.out.println(roomName);
                System.out.println(display);
                System.out.println(base64);
                byte[] bytes = new byte[0];
                if (base64 != null && !base64.isEmpty()) {
                    bytes = java.util.Base64.getDecoder().decode(base64);
                }

                view.panel.ChatPanel panel = Application.chatPanelMap.get(roomName);
                if (panel != null) {
                    byte[] finalBytes = bytes;
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        panel.appendEmoticonMessage(display, finalBytes);
                    });
                }
                
                System.out.println("==== EMOTICON ROOM CHECK ====");
                System.out.println("server roomName = [" + roomName + "]");
                System.out.println("current open rooms = " + Application.chatPanelMap.keySet());
                System.out.println("map.get(roomName) = " + Application.chatPanelMap.get(roomName));
                break;
            }


            case SEND_IMAGE: {

                dto.response.file.ImageMessageResponse res =
                        new dto.response.file.ImageMessageResponse(message);

                String roomName = res.getRoomName();
                String display  = res.getSenderDisplay();
                String base64   = res.getBase64();

                byte[] data = new byte[0];
                if (base64 != null && !base64.isEmpty()) {
                    data = java.util.Base64.getDecoder().decode(base64);
                }

                view.panel.ChatPanel panel = Application.chatPanelMap.get(roomName);
                if (panel != null) {
                    byte[] finalData = data;
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        panel.appendImageMessage(display, finalData);
                    });
                }
                break;
            }

            case SEND_FILE: {

                dto.response.file.FileMessageResponse res =
                        new dto.response.file.FileMessageResponse(message);

                String roomName = res.getRoomName();
                String display  = res.getSenderDisplay();
                String fileName = res.getFileName();
                int size        = res.getSize();
                String base64   = res.getBase64();

                byte[] data = new byte[0];
                if (base64 != null && !base64.isEmpty()) {
                    data = java.util.Base64.getDecoder().decode(base64);
                }

                view.panel.ChatPanel panel = Application.chatPanelMap.get(roomName);
                if (panel != null) {
                    byte[] finalData = data;
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        panel.appendFileMessage(display, fileName, size, finalData);
                    });
                }
                break;
            }

            
            


            
            



           












            
        }
    }
}
