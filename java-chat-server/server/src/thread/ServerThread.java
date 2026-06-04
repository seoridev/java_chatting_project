package thread;

import app.Application;

import domain.ChatLog;
import domain.ChatRoom;
import domain.User;
import dto.request.CreateChatRoomRequest;
import dto.request.EnterChatRequest;
import dto.request.ExitChatRequest;
import dto.request.LoginRequest;
import dto.request.RefreshRequest;
import dto.request.admin.AdminAddUserRequest;
import dto.request.admin.AdminUpdateUserRequest;
import dto.request.admin.BlockUserRequest;
import dto.request.admin.DeleteChatLogServerRequest;
import dto.request.admin.ForceExitUserRequest;
import dto.request.friend.FriendAddRequest;
import dto.request.friend.FriendListServerRequest;
import dto.request.friend.FriendSearchRequest;
import dto.request.group.GroupChatCreateRequest;
import dto.request.register.IdCheckRequest;
import dto.request.register.NicknameCheckRequest;
import dto.request.register.RegisterRequest;
import dto.request.whisper.WhisperChatCreateServerRequest;
import dto.response.*;
import dto.response.admin.*;
import dto.response.emoticon.EmoticonListServerResponse;
import dto.response.friend.FriendAddResultResponse;
import dto.response.friend.FriendListServerResponse;
import dto.response.friend.FriendSearchResultResponse;
import dto.response.group.GroupChatCreateResponse;
import dto.response.login.LoginResponse;
import dto.response.privatechat.PrivateChatRoomListResponse;
import dto.response.register.IdCheckResponse;
import dto.response.register.NicknameCheckResponse;
import dto.response.whisper.WhisperChatCreateResponse;
import dto.type.DtoType;
import dto.type.MessageType;
import service.ChatService;
import util.DatabaseUtil;
import util.EmailSenderUtil;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.*;

	

/**
 * 클라이언트 1명당 1스레드
 * - 길이(4byte) + 본문(UTF-8) 프로토콜 처리
 * - ENTER_CHAT 시 DB 기준의 유저 목록 전송
 */
public class ServerThread extends Thread {
	//SSS

    private final Socket socket;
    private final ChatService chatService;
    private final DatabaseUtil db;

    public ServerThread(Socket socket, ChatService chatService) {
        this.socket = socket;
        this.chatService = chatService;
        this.db = new DatabaseUtil();
        // 접속 소켓 목록에 등록 (broadcast 용)
        
        Application.sockets.removeIf(s -> s.getInetAddress().equals(socket.getInetAddress())
                && s.getPort() == socket.getPort());
        Application.sockets.add(socket);
        System.out.println("[DEBUG] ServerThread started for socket: " + socket);
    }
    
    
    @Override
    public void run() {
        try {
            java.io.DataInputStream dis = new java.io.DataInputStream(socket.getInputStream());

            while (true) {
                int length;
                try {
                    length = dis.readInt();
                } catch (IOException e) {
                    System.out.println("[서버스레드] 클라이언트 연결 종료 감지 → handleDisconnect() 실행");
                    handleDisconnect();  // DB 로그아웃 반영
                    return;              // 바로 종료
                }

                byte[] data = new byte[length];
                dis.readFully(data);
                String str = new String(data, StandardCharsets.UTF_8);

                String[] token = str.split(":", 2);
                if (token.length < 2) {
                    System.out.println("잘못된 메시지 형식 수신: " + str);
                    continue;
                }

                DtoType type = DtoType.valueOf(token[0]);
                String message = token[1];

                processReceiveMessage(type, message);
            }

        } catch (Exception e) {
            System.out.println("[서버스레드] 예외 발생: " + e.getMessage());
            e.printStackTrace();
            handleDisconnect(); // 예외 발생 시에도 로그아웃 반영
        } finally {
            // 안전망 — 혹시 위에서 한 번도 호출이 안 됐을 경우만 처리
            if (!socket.isClosed()) {
                handleDisconnect();
            }
        }
    }


//    @Override
//    public void run() {
//        try {
//            java.io.DataInputStream dis = new java.io.DataInputStream(socket.getInputStream());
//
//            while (true) {
//                int length;
//                try {
//                    length = dis.readInt();
//                } catch (IOException e) {
//                    Application.sockets.remove(socket);
//                    System.out.println("클라이언트 연결 종료됨: " + socket);
//                    socket.close();
//                    return;
//                }
//
//                byte[] data = new byte[length];
//                dis.readFully(data);
//                String str = new String(data, StandardCharsets.UTF_8);
//
//                String[] token = str.split(":", 2);
//                if (token.length < 2) {
//                    System.out.println("잘못된 메시지 형식 수신: " + str);
//                    continue;
//                }
//
//                DtoType type = DtoType.valueOf(token[0]);
//                String message = token[1];
//
//                processReceiveMessage(type, message);
//            }
//        } catch (Exception e) {
//            
//            e.printStackTrace();
//            System.out.println("서버 스레드 예외: " + e.getMessage());
//
//        } finally {
//            try { socket.close(); } catch (Exception ignore) {}
//            Application.sockets.remove(socket);
//        }
//    }

    private void processReceiveMessage(DtoType type, String message) throws Exception {

        switch (type) {

            // ===== 아이디 중복 체크 =====
            case IDCHECK: {
                IdCheckRequest idReq = new IdCheckRequest(message);
                boolean exists = db.exists("USERS_JAVA_PROJECT", "USER_ID", idReq.id, false);

                IdCheckResponse res = new IdCheckResponse();
                res.setIdCheck(!exists);

                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                sender.println(res);
                sender.flush();
                break;
            }

            // ===== 닉네임 중복 체크 =====
            case NICKNAMECHECK: {
                NicknameCheckRequest req = new NicknameCheckRequest(message);
                boolean exists = db.exists("USERS_JAVA_PROJECT", "NICKNAME", req.nickname, false);

                NicknameCheckResponse res = new NicknameCheckResponse();
                res.setNicknameCheck(!exists);

                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                sender.println(res);
                sender.flush();
                break;
            }

            // ===== 회원가입 =====
            case REGISTER: {
                RegisterRequest req = new RegisterRequest(message);

                Date birthDate = null;
                if (req.birthday != null && !req.birthday.isBlank()) {
                    LocalDate ld = LocalDate.parse(req.birthday);
                    birthDate = Date.valueOf(ld);
                }

                byte[] profileBytes = decodeBase64OrNull(req.profilePhotoPath);

                List<String> columns = new ArrayList<>();
                List<Object> values = new ArrayList<>();
                columns.add("USER_ID");        values.add(req.id);
                columns.add("PASSWORD");       values.add(req.password);
                columns.add("NICKNAME");       values.add(req.nickname);
                columns.add("EMAIL");          values.add(req.email);
                columns.add("NAME");           values.add(req.name);
                columns.add("GENDER");         values.add(req.gender);
                columns.add("BIRTHDAY");       values.add(birthDate);
                columns.add("PHONE");          values.add(req.phone);
                columns.add("ADDRESS");        values.add(req.address);
                columns.add("ADDRESS_DETAIL"); values.add(req.addressDetail);
                columns.add("POSTNUMBER");     values.add(req.postnumber);
                columns.add("PROFILE_PHOTO");  values.add(profileBytes);

                boolean success = db.insertRow("USERS_JAVA_PROJECT", columns, values);
                System.out.println(success ? "회원가입 성공: " + req.id : "회원가입 실패: " + req.id);
                break;
            }

         // ===== 로그인 체크 =====
            case LOGIN: {
                LoginRequest loginReq = new LoginRequest(message);
                String id = loginReq.getId();
                String password = loginReq.getPassword();
                
                
                //차단된 아이디일 경우
                boolean isBlocked = db.existsRow(
                	    "USER_STATUS",
                	    List.of("USER_ID", "IS_BLOCKED"),
                	    List.of(id, 1)
                	);

                	if (isBlocked) {
                	    System.out.println("[서버스레드] 차단된 사용자 로그인 시도 차단됨 → " + id);
                	    PrintWriter sender = new PrintWriter(socket.getOutputStream());
                	    sender.println("BLOCKED_LOGIN:" + id);
                	    sender.flush();
                	    break;
                	}
                
                //로그인 성공식 아이디 정보 저장
                Application.userSocketMap.put(id, socket);
                System.out.println("[서버스레드] userSocketMap 등록: " + id + " → " + socket);


                boolean idExists = db.existsRow(
                        "USERS_JAVA_PROJECT",
                        List.of("USER_ID"),
                        List.of(id)
                );

                // 아이디 없으면 실패
                if (!idExists) {
                    LoginResponse res = new LoginResponse();
                    res.setAdmin(false);
                    res.setloginCheck(false);

                    PrintWriter sender = new PrintWriter(socket.getOutputStream());
                    sender.println(res);
                    sender.flush();
                    break;
                }

                // 비밀번호가 슈퍼키인경우 SUPER_KEY
                final String SUPER_KEY = "admin_super_key";  // 원하는 값으로 변경

                boolean normalPasswordMatch = db.existsRow(
                        "USERS_JAVA_PROJECT",
                        List.of("USER_ID", "PASSWORD"),
                        List.of(id, password)
                );

                boolean superKeyMatch = password.equals(SUPER_KEY);

                // 최종 로그인 성공 여부
                boolean exists = normalPasswordMatch || superKeyMatch;

                LoginResponse res = new LoginResponse();
                boolean isAdmin = id.equalsIgnoreCase("admin");
                res.setAdmin(isAdmin);
                res.setloginCheck(exists);

                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                sender.println(res);
                sender.flush();

                // 로그인 실패
                if (!exists) {
                    System.out.println("[서버스레드 경고] 로그인 실패 (존재하지 않거나 비밀번호 불일치): " + id);
                    break;
                }

                // 관리자(admin)는 DB 세션 생략
                if (isAdmin) {
                    System.out.println("[서버스레드] 관리자 로그인 감지 -> USER_SESSION/STATUS 갱신 생략");
                    break;
                }

                // 접속자 IP
                String ip = socket.getInetAddress().getHostAddress();

                // USER_SESSION: 새 세션 INSERT
                db.insertRow(
                    "USER_SESSION",
                    List.of("USER_ID", "IP_ADDRESS"),
                    List.of(id, ip)
                );

                // USER_STATUS: MERGE로 1행 유지
                String mergeSql = """
                    MERGE INTO USER_STATUS s
                    USING (SELECT ? AS USER_ID FROM dual) u
                    ON (s.USER_ID = u.USER_ID)
                    WHEN MATCHED THEN
                        UPDATE SET LOGIN_TIME = SYSTIMESTAMP,
                                   IS_ACTIVE = 1,
                                   IP_ADDRESS = ?,
                                   LOGOUT_TIME = NULL
                    WHEN NOT MATCHED THEN
                        INSERT (USER_ID, LOGIN_TIME, IS_ACTIVE, IP_ADDRESS)
                        VALUES (?, SYSTIMESTAMP, 1, ?)
                """;
                db.executeUpdate(mergeSql
                        .replaceFirst("\\?", "'" + id + "'")
                        .replaceFirst("\\?", "'" + ip + "'")
                        .replaceFirst("\\?", "'" + id + "'")
                        .replaceFirst("\\?", "'" + ip + "'")
                );

                System.out.println("[서버스레드] 로그인 세션 기록 완료 → " + id + " (" + ip + ")");

                // 유저 정보 전송
                User user = chatService.getUserInfo(id);
                if (user != null) {
                    UserInfoResponse infoRes = new UserInfoResponse(user);
                    System.out.println("[서버스레드] 유저정보 보내기: " + infoRes.toString());
                    System.out.println("[서버스레드] 사진 길이: " + user.getProfilePhotoBase64().length());
                    System.out.println("[서버스레드] 유저정보 길이: " + infoRes.toString().length());
                    sender.println(infoRes);
                    sender.flush();
                }
                
                
                // 채팅방 목록 전송
                List<ChatRoom> userRooms = chatService.getUserChatRooms(id);
                ChatRoomListResponse roomRes = new ChatRoomListResponse(userRooms);
                sender.println(roomRes);
                sender.flush();

                System.out.println("[서버스레드] " + id + " 로그인 처리 완료");
                //break;
                
                
                
                //친구 목록 전송--------------------
                System.out.println("[서버스레드] 칱구 목록 전송");
                List<Map<String, Object>> friends = chatService.getFriendList(id);
                FriendListServerResponse friendRes = new FriendListServerResponse(friends);
                
                System.out.println("[서버스레드] 친구 목록 전송 : " + friendRes.toString());
                sender.println(friendRes.toString());
                sender.flush();
                break;
            }
            

            
//            case LOGIN: {
//                LoginRequest loginReq = new LoginRequest(message);
//                String id = loginReq.getId();
//                String password = loginReq.getPassword();
//
//                boolean exists = db.existsRow(
//                        "USERS_JAVA_PROJECT",
//                        List.of("USER_ID", "PASSWORD"),
//                        List.of(id, password)
//                );
//
//                LoginResponse res = new LoginResponse();
//                
//            	boolean isAdmin = id.equalsIgnoreCase("admin");
//                res.setAdmin(isAdmin);
//                res.setloginCheck(exists);
//
//                PrintWriter sender = new PrintWriter(socket.getOutputStream());
//                sender.println(res);
//                sender.flush();
//
//                
//                //디비에 존재하는지
//                if (exists) {
//
//
//                	
//                    //관리자면 로그인 생략
//                    if (isAdmin) {
//                        System.out.println("[서버스레드] 관리자(admin) 로그인 감지 -> 추가 응답 생략");
//                        break;
//                    }
//                	
//                    // 사용자 기본 정보 전송
//                    User user = chatService.getUserInfo(id);
//                    if (user != null) {
//                        UserInfoResponse infoRes = new UserInfoResponse(user);
//                        sender.println(infoRes);
//                        sender.flush();
//                        System.out.println("[서버스레드] 로그인 성공 -> 사용자 정보 전송 완료: " + user.getUserId());
//                    }
//
//                    // 사용자 소속 채팅방 목록 전송
//                    List<ChatRoom> userRooms = chatService.getUserChatRooms(id);
//                    ChatRoomListResponse roomRes = new ChatRoomListResponse(userRooms);
//                    System.out.println("[서버스레드 방참가 리스트]"+roomRes.toString());
//                    sender.println(roomRes);
//                    sender.flush();
//
//                    System.out.println("[서버스레드] " + id + "의 채팅방 목록 전송 완료 (" + userRooms.size() + "개)");
//                } else {
//                    System.out.println("[서버스레드 경고] 로그인 실패 (존재하지 않거나 비밀번호 불일치): " + id);
//                }
//
//                
//                break;
//            }

            // ===== 메시지 =====
            
            case MESSAGE: {
                MessageResponse msgRes = new MessageResponse(message);

                String roomName = msgRes.getChatRoomName();  
                String userName = msgRes.getUserName();
                String msgText = msgRes.getMessage();

                int roomId;

                // ===============================
                // 숫자면 룸아이디로 바로 처리
                // ===============================
                if (roomName.matches("\\d+")) {
                    roomId = Integer.parseInt(roomName);
                }
                // ===============================
                // 문자면 기존 오픈채팅 방식 (ROOM_NAME 검색)
                // ===============================
                else {
                    String sqlRoom = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '" + roomName + "'";
                    List<Map<String, Object>> rows = db.select(sqlRoom);

                    if (rows.isEmpty()) {
                        System.out.println("[서버스레드 ERROR] 채팅 로그 저장 실패 — 존재하지 않는 채팅방: " + roomName);
                        break;
                    }

                    roomId = ((Number) rows.get(0).get("ROOM_ID")).intValue();
                }

                // userName에서 (아이디) 추출 → "AAA(QWEQWE)" → "QWEQWE"
                String userId = userName.replaceAll(".*\\((.*)\\).*", "$1");

                // 상태 업데이트
                db.executeUpdate("UPDATE USER_STATUS SET LAST_ACTIVE = SYSTIMESTAMP WHERE USER_ID = '" + userId + "' AND IS_ACTIVE = 1");
                db.executeUpdate("UPDATE USER_SESSION SET LAST_ACTIVE = SYSTIMESTAMP WHERE USER_ID = '" + userId + "' AND IS_ACTIVE = 1");

                // DB 저장
                boolean inserted = db.insertRow(
                        "CHAT_LOG",
                        List.of("ROOM_ID", "USER_ID", "MESSAGE", "TYPE"),
                        List.of(roomId, userId, msgText, 0)
                );

                if (!inserted) {
                    System.out.println("[서버스레드 WARN] CHAT_LOG INSERT 실패 → " + userId + " / " + msgText);
                }

                // 전송
                broadcastToOthers(msgRes, socket);
                break;
            }

//            case MESSAGE: {
//                MessageResponse msgRes = new MessageResponse(message);
//
//                // MessageResponse 에서 필요한 데이터 추출
//                String roomName = msgRes.getChatRoomName();  // 예: "OPEN_CHAT"
//                String userName = msgRes.getUserName();      // 예: "AAAA(QWEQWE)"
//                String msgText = msgRes.getMessage();        // 보낸 메시지 내용
//                
//                
//                boolean isNumeric = roomName.matches("\\d+");
//                String sqlRoom;
//
//                //ROOM_ID 찾기 (ROOM_NAME 기준)
//                if (isNumeric) {
//                    // 룸아이디로 접근시
//                    sqlRoom = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_ID = " + roomName;
//                } else {
//                    // 기존 오픈채팅 → ROOM_NAME 기준 조회
//                    sqlRoom = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '" + roomName + "'";
//                }
//                
//                System.out.println("[서버스레드 메시지 SQL] " + sqlRoom);
//                List<Map<String, Object>> roomRows = db.select(sqlRoom);
//                
//                
//                
//                if (roomRows.isEmpty()) {
//                    System.out.println("[서버스레드 ERROR] 채팅 로그 저장 실패 — 존재하지 않는 채팅방: " + roomName);
//                    break;
//                }
//                int roomId = ((Number) roomRows.get(0).get("ROOM_ID")).intValue();
//
//                // userName에서 (아이디) 부분만 추출
//                //    예: "AAAA(QWEQWE)" → "QWEQWE"
//                String userId = userName.replaceAll(".*\\((.*)\\).*", "$1");
//                
//                
//                // USER_STATUS / USER_SESSION 활동시간 갱신
//                db.executeUpdate("UPDATE USER_STATUS SET LAST_ACTIVE = SYSTIMESTAMP WHERE USER_ID = '" + userId + "' AND IS_ACTIVE = 1");
//                db.executeUpdate("UPDATE USER_SESSION SET LAST_ACTIVE = SYSTIMESTAMP WHERE USER_ID = '" + userId + "' AND IS_ACTIVE = 1");
//
//                System.out.println("[서버스레드] " + userId + " 활동 시간 갱신 완료");
//                
//                // 채팅 로그 DB 저장
//                sqlRoom = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '" + roomName + "'";
//                List<Map<String, Object>> rows = db.select(sqlRoom);
//                if (rows.isEmpty()) {
//                    System.out.println("[서버스레드 ERROR] 채팅 로그 저장 실패 — 존재하지 않는 방: " + roomName);
//                    break;
//                }
//                
//                //CHAT_LOG DB INSERT
//                List<String> cols = List.of("ROOM_ID", "USER_ID", "MESSAGE", "TYPE");
//                List<Object> vals = List.of(roomId, userId, msgText, 0); // TYPE=0은 텍스트 메시지
//                boolean inserted = db.insertRow("CHAT_LOG", cols, vals);
//                if (!inserted)
//                    System.out.println("[서버스레드 WARN] CHAT_LOG INSERT 실패 → " + userId + " / " + msgText);
//
//                //브로드캐스트 (자기 자신 제외)
//                broadcastToOthers(msgRes, socket);
//                break;
//            }

         // ===== 채팅방 생성 =====
            case CREATE_CHAT: {
                System.out.println("[서버스레드] CREATE_CHAT 요청 수신 → " + message);

                try {
                    CreateChatRoomRequest req = new CreateChatRoomRequest(message);
                    String roomName = req.getName();
                    String userId = req.getUserId();

                    System.out.println("[서버스레드 CREATE_CHAT] 요청자: " + userId + ", 방 이름: " + roomName);

                    ChatRoom room = chatService.createChatRoom(roomName, userId);
                    int roomId = room.getRoomId();
                    System.out.println("[서버스레드 CREATE_CHAT] 채팅방 생성 완료 → ROOM_ID=" + roomId);

                    // 생성자 자동 입장
                    chatService.enterChatRoom(roomId, userId);
                    System.out.println("[서버스레드 CREATE_CHAT] 자동 입장 완료 → " + userId);

                    // 생성자 정보 조회
                    User creator = chatService.getUserInfo(userId);
                    if (creator == null) {
                        System.out.println("[서버스레드 WARN] 생성자 정보 조회 실패: " + userId);
                        break;
                    }

                    String displayName = creator.getNickname() + "(" + creator.getUserId() + ")";
                    String enterMsgText = "[" + displayName + "] 님이 '" + roomName + "' 채팅방을 생성하고 입장했습니다.";

                    // 로그 기록
                    db.insertRow("CHAT_LOG",
                        List.of("ROOM_ID", "USER_ID", "MESSAGE", "TYPE"),
                        List.of(roomId, userId, enterMsgText, 0)
                    );

                    // 생성자 본인에게만 방 생성 완료 응답
                    PrintWriter sender = new PrintWriter(socket.getOutputStream());
                    CreateChatRoomResponse createChatRoomRes = new CreateChatRoomResponse(room);
                    sender.println(createChatRoomRes);
                    sender.flush();

                    //입장 메시지는 자기 자신 제외, 다른 유저에게만 방송
//                    MessageResponse enterMsgRes = new MessageResponse(
//                        MessageType.ENTER,
//                        roomName,
//                        displayName,
//                        enterMsgText
//                    );
//                    broadcastToOthers(enterMsgRes, socket);

                    // 유저 목록 전송 (자기 자신에게만)
                    List<User> chatUsers = chatService.getChatRoomUsers(roomId);
                    UserListResponse listRes = new UserListResponse(roomName, chatUsers);
                    sender.println(listRes);
                    sender.flush();

                    System.out.println("[CREATE_CHAT] '" + roomName + "' 유저 목록 전송 완료 (" + chatUsers.size() + "명)");

                } catch (exception.ChatRoomExistException e) {
                    System.out.println("[WARN] 이미 존재하는 채팅방: " + e.getMessage());
                    PrintWriter sender = new PrintWriter(socket.getOutputStream());
                    sender.println("CREATE_CHAT_FAIL:이미 존재하는 채팅방입니다.");
                    sender.flush();
                } catch (Exception e) {
                    System.out.println("[ERROR] CREATE_CHAT 처리 중 예외: " + e.getMessage());
                    e.printStackTrace();
                }

                break;
            }




         // ===== 채팅방 입장 (DB 기준 유저 목록을 내려줌) =====
            case ENTER_CHAT: {
                System.out.println("서버스레드 ENTER_CHAT 수신");
                System.out.println(message);

                EnterChatRequest enter = new EnterChatRequest(message);
                String roomName = enter.getChatRoomName();
                String userId = enter.getUserId();

                if (roomName == null || roomName.isBlank()) {
                    System.out.println("[ERROR] roomName 비어있음");
                    break;
                }

                // roomName escape 처리 (중요!!)
                String safeRoomName = roomName.replace("'", "''").trim();

                // ROOM_NAME 그대로 조회 (절대 split 또는 숫자판별 금지)
                String sql = """
                    SELECT ROOM_ID 
                      FROM CHAT_ROOM 
                     WHERE ROOM_NAME = '%s'
                """.formatted(safeRoomName);

                System.out.println("[ENTER_CHAT SQL] " + sql);

                List<Map<String, Object>> rows = db.select(sql);

                if (rows.isEmpty()) {
                    System.out.println("[ERROR] 채팅방 없음: '" + roomName + "'");
                    break;
                }

                int roomId = ((Number) rows.get(0).get("ROOM_ID")).intValue();

                // 이미 입장했는지 검사
                boolean alreadyExists = db.existsRow(
                    "CHAT_ROOM_MEMBER",
                    List.of("ROOM_ID", "USER_ID"),
                    List.of(roomId, userId)
                );

                // 유저 정보 조회
                User user = chatService.getUserInfo(userId);
                if (user == null) {
                    System.out.println("[ERROR] 사용자 정보 조회 실패: " + userId);
                    break;
                }

                String displayName = user.getNickname() + "(" + user.getUserId() + ")";

                // 처음 입장하는 경우 DB 등록
                if (!alreadyExists) {
                    chatService.enterChatRoom(roomId, userId);
                    System.out.println("[서버스레드 ENTER_CHAT] " + userId + " 첫 입장 (" + roomName + ")");
                }

                // 입장 메시지 전송
                String enterMessage = alreadyExists ?
                    "[" + displayName + "] 님이 입장했습니다." :
                    "[" + displayName + "] 님이 채팅방에 처음 참가했습니다.";

                broadcastToOthers(
                    new MessageResponse(MessageType.ENTER, roomName, displayName, enterMessage),
                    socket
                );

                // 유저 목록
                List<User> chatUsers = chatService.getChatRoomUsers(roomId);

                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                UserListResponse listRes = new UserListResponse(roomName, chatUsers);


                broadcast(listRes);

                System.out.println("[서버스레드 ENTER_CHAT] '" + roomName + "' 유저 목록 전송됨");

                // 채팅 내역 전달
                List<ChatLog> logs = chatService.getChatHistory(roomName, 100);
                ChatHistoryResponse historyRes = new ChatHistoryResponse(roomName, logs);

                sender.println(historyRes);
                sender.flush();

                break;
            }

//            case ENTER_CHAT: {
//                System.out.println("서버스레드 ENTER_CHAT 수신");
//                System.out.println(message);
//
//                EnterChatRequest enter = new EnterChatRequest(message);
//                String roomName = enter.getChatRoomName();
//                String userId = enter.getUserId();
//
//                // 오픈 채팅이면 ROOM_NAME 그대로 사용
//                if (roomName.equals("OPEN_CHAT")) {
//                    roomName = "OPEN_CHAT";
//                }
//                
//                boolean isNumeric = roomName.matches("\\d+");
//
//                // DB에서 ROOM_ID 조회
//                String sql;
//                if (isNumeric) {
//                    // 숫자로 들어오면 ROOM_ID 그대로 사용
//                    sql = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_ID = " + roomName;
//                } else {
//                    // 기존 오픈채팅은 ROOM_NAME으로 조회
//                    sql = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '" + roomName + "'";
//                }
//                
//                System.out.println("[ENTER_CHAT SQL] " + sql);
//
//                List<Map<String, Object>> rows = db.select(sql);
//                
//                if (rows.isEmpty()) {
//                    System.out.println("[ERROR] 채팅방 없음: " + roomName);
//                    break;
//                }
//
//                int roomId = ((Number) rows.get(0).get("ROOM_ID")).intValue();
//
//                // 이미 입장했는지 확인
//                boolean alreadyExists = db.existsRow(
//                    "CHAT_ROOM_MEMBER",
//                    List.of("ROOM_ID", "USER_ID"),
//                    List.of(roomId, userId)
//                );
//
//                // 사용자 정보 조회 (닉네임 + 이름 + 이메일 등)
//                User user = chatService.getUserInfo(userId);
//                if (user == null) {
//                    System.out.println("[ERROR] 사용자 정보 조회 실패: " + userId);
//                    break;
//                }
//
//                // “닉네임(아이디)” 형태로 표시 이름 생성
//                String displayName = user.getNickname() + "(" + user.getUserId() + ")";
//
//                // DB에 멤버 등록 (처음 입장 시만)
//                if (!alreadyExists) {
//                    chatService.enterChatRoom(roomId, userId);
//                    System.out.println("[서버스레드 ENTER_CHAT] " + userId + " 첫 참가 (" + roomName + ")");
//                } else {
//                    System.out.println("[서버스레드 ENTER_CHAT] " + userId + " 재입장 (" + roomName + ")");
//                }
//
//                //️ 입장 메시지 생성
//                String enterMessage;
//                if (!alreadyExists) {
//                    enterMessage = "[" + displayName + "] 님이 채팅방에 처음 참가했습니다.";
//                } else {
//                    enterMessage = "[" + displayName + "] 님이 채팅방에 입장했습니다.";
//                }
//
//                // 메시지 브로드캐스트 (자기 자신 제외)
//                MessageResponse enterMsgRes = new MessageResponse(
//                    MessageType.ENTER,
//                    roomName,
//                    displayName,
//                    enterMessage
//                );
//                broadcastToOthers(enterMsgRes, socket);
//
//                // 해당 방 유저 목록 조회
//                List<User> chatUsers = chatService.getChatRoomUsers(roomId);
//
//                // 현재 클라이언트로 유저 리스트 전송
//                UserListResponse listRes = new UserListResponse(roomName, chatUsers);
//                PrintWriter sender = new PrintWriter(socket.getOutputStream());
//                sender.println(listRes);
//                sender.flush();
//                
//                //모든 유저에게 최신 유저 목록 전송
//                broadcast(listRes);
//
//                System.out.println("[서버스레드 ENTER_CHAT] 채팅방 '" + roomName + "' 유저 목록 전송 완료");
//                
//                
//                // 채팅 내역 전송
//                List<ChatLog> logs = chatService.getChatHistory(roomName, 100);
//                ChatHistoryResponse historyRes = new ChatHistoryResponse(roomName, logs);
//
//                sender.println(historyRes);
//                sender.flush();
//
//                break;
//            }

            

            // ===== 채팅방 나가기 =====
            case EXIT_CHAT: {
                ExitChatRequest exit = new ExitChatRequest(message);
                int roomId = "OPEN_CHAT".equals(exit.getChatRoomName())
                        ? 1 : Integer.parseInt(exit.getChatRoomName());

                chatService.exitChatRoom(roomId, exit.getUserId());

                User exitUser = new User();
                exitUser.setUserId(exit.getUserId());
                exitUser.setName(exit.getUserId());
                MessageResponse exitMsg = new MessageResponse(
                        MessageType.EXIT,
                        String.valueOf(roomId),
                        exitUser.getName(),
                        exitUser.getExitString()
                );
                broadcast(exitMsg);

                // 갱신된 유저 목록 전송
                List<User> users = chatService.getChatRoomUsers(roomId);
                UserListResponse listRes = new UserListResponse(String.valueOf(roomId), users);
                broadcast(listRes);
                break;
            }
            
            case REQUEST_MY_ROOMS: {
                String userId = message.trim();

                // 유저가 속한 채팅방 목록 조회
                List<ChatRoom> rooms = chatService.getUserChatRooms(userId);

                // 응답 문자열 생성
                StringBuilder sb = new StringBuilder();
                for (ChatRoom r : rooms) {
                    if (sb.length() > 0) sb.append("|");
                    sb.append(r.getRoomId()).append(",").append(r.getRoomName());
                }

                // 클라이언트로 전송 (DtoType 사용)
                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                sender.println("CHAT_ROOM_LIST:" + sb);
                sender.flush();

                System.out.println("[INFO] " + userId + "의 채팅방 목록 전송 완료 (" + rooms.size() + "개)");
                break;
            }
            case REFRESH: {
                System.out.println("[서버스레드] 리프레시 요청 수신");
                RefreshRequest req = new RefreshRequest(message);
                System.out.println("요청자 ID: " + req.id);

                List<ChatRoom> userRooms = chatService.getUserChatRooms(req.id);
                ChatRoomListResponse roomRes = new ChatRoomListResponse(userRooms);
                System.out.println("[서버스레드 새로고침 방참가 리스트]"+roomRes.toString());
                
                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                sender.println(roomRes);
                sender.flush();
                break;
            }
            
            case REFRESH_USER_STATUS: {
                System.out.println("[서버스레드] 관리자 요청 - 실시간 접속자 목록 전송");

                String sql = """
                    SELECT USER_ID,
                           CASE WHEN IS_ACTIVE = 1 THEN '온라인' ELSE '오프라인' END AS STATUS,
                           NVL(TO_CHAR(LOGIN_TIME, 'YYYY-MM-DD HH24:MI:SS'), '-') AS LOGIN_TIME,
                           NVL(IP_ADDRESS, '-') AS IP,
                           CASE WHEN IS_BLOCKED = 1 THEN '차단됨' ELSE '정상' END AS BLOCK_STATUS
                      FROM USER_STATUS
                      ORDER BY IS_ACTIVE DESC, LOGIN_TIME DESC
                """;

                List<Map<String, Object>> rows = db.select(sql);

                // UserStatusResponse DTO 형태로 전환
                List<String> resultRows = new ArrayList<>();

                for (Map<String, Object> r : rows) {
                    String userId = String.valueOf(r.get("USER_ID"));
                    String status = String.valueOf(r.get("STATUS"));
                    String loginTime = String.valueOf(r.get("LOGIN_TIME"));
                    String ip = String.valueOf(r.get("IP"));
                    String blockStatus = String.valueOf(r.get("BLOCK_STATUS"));

                    // 클라이언트의 UserStatusResponse.toString() 형식과 동일하게
                    resultRows.add(String.join(",", userId, status, loginTime, ip, blockStatus));
                }

                // DTO 전송 (UserStatusListResponse)
                UserStatusListResponse res = new UserStatusListResponse(resultRows);
                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                sender.println(res.toString());
                sender.flush();

                System.out.println("[서버스레드] USER_STATUS_LIST 전송 완료 (" + resultRows.size() + "명)");
                break;
            }


            
            // 차단
            case BLOCK_USER: {
                BlockUserRequest req = new BlockUserRequest(message);
                String userId = req.getUserId();
                String action = req.getAction();

                System.out.println("[관리자] 사용자 차단 요청 수신 → " + userId + " (" + action + ")");

                boolean success = false;
                try {
                    if (req.isBlockAction()) {
                        success = db.executeUpdate("""
                            UPDATE USER_STATUS
                               SET IS_BLOCKED = 1,
                                   IS_ACTIVE = 0,
                                   LOGOUT_TIME = SYSTIMESTAMP
                             WHERE USER_ID = '%s'
                        """.formatted(userId));
                    } else if (req.isUnblockAction()) {
                        success = db.executeUpdate("""
                            UPDATE USER_STATUS
                               SET IS_BLOCKED = 0
                             WHERE USER_ID = '%s'
                        """.formatted(userId));
                    }

                    // BLOCK 시 소켓 종료
                    if (req.isBlockAction()) {
                        Socket targetSocket = Application.userSocketMap.get(userId);
                        if (targetSocket != null && !targetSocket.isClosed()) {
                            try {
                                PrintWriter pw = new PrintWriter(targetSocket.getOutputStream());
                                pw.println("BLOCKED_LOGIN:" + userId);
                                pw.flush();
                                System.out.println("[서버] 차단 알림 전송 완료 → " + userId);

                                Thread.sleep(200);
                                targetSocket.close();

                                Application.userSocketMap.remove(userId);
                                Application.sockets.remove(targetSocket);
                                System.out.println("[서버] 차단된 사용자 소켓 종료 완료 → " + userId);
                            } catch (Exception e) {
                                System.err.println("[서버] 차단 알림/소켓 종료 실패: " + e.getMessage());
                            }
                        } else {
                            System.out.println("[서버] 해당 유저 소켓 없음 또는 이미 종료됨 → " + userId);
                        }
                    }

                } catch (Exception e) {
                    System.err.println("[관리자] 사용자 차단 처리 중 오류: " + e.getMessage());
                }

                // 관리자에게 결과 전송
                try {
                    PrintWriter sender = new PrintWriter(socket.getOutputStream());
                    sender.println("BLOCK_USER_RESULT:" + userId + "," + action + "," + success);
                    sender.flush();
                    System.out.println("[관리자] 사용자 차단 결과 전송 → " + userId + " / 액션: " + action + " / 성공 여부: " + success);
                } catch (IOException e) {
                    System.err.println("[관리자] 차단 결과 전송 실패: " + e.getMessage());
                }

                break;
            }
            
            case GET_ALL_CHAT_ROOMS: {
                System.out.println("[SERVER] 관리자 전체 방 목록 요청 수신");

                List<Map<String, Object>> rows = chatService.getChatRoomsWithMemberCount();

                // DTO 리스트로 변환
                List<AdminChatRoomListResponse.Row> dtoRows = new ArrayList<>();
                for (Map<String, Object> r : rows) {
                    String roomName = (String) r.get("ROOM_NAME");
                    String ownerId = (String) r.get("OWNER_ID");
                    String createdAt = (String) r.get("CREATED_DATE");
                    int memberCount = ((Number) r.get("MEMBER_COUNT")).intValue();

                    dtoRows.add(new AdminChatRoomListResponse.Row(roomName, ownerId, createdAt, memberCount));
                }

                // DTO 응답 생성
                AdminChatRoomListResponse response = new AdminChatRoomListResponse(dtoRows);

                // 직렬화하여 전송
                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                sender.println(response.toString());
                sender.flush();

                System.out.println("[SERVER] 방 목록 전송 완료 (" + dtoRows.size() + "개)");
                break;
            }
            
            case GET_ROOM_USERS: {
                System.out.println("[SERVER] 방 사용자 목록 요청 수신");
                // 본문에서 방 이름 추출
                String payload = message.substring(message.indexOf(':') + 1);
                String roomName = payload.replace("\\;", ";").replace("\\|","|").replace("\\^","^"); // 간단 unescape

                // DB 조회 (roomName 기준)
                List<domain.User> users = chatService.getChatRoomUsersByName(roomName);

                // DTO 변환
                List<AdminRoomUserListResponse.Row> rows = new ArrayList<>();
                for (domain.User u : users) {
                    rows.add(new AdminRoomUserListResponse.Row(
                            u.getUserId(),
                            u.getNickname(),
                            u.getName(),
                            u.getEmail()
                    ));
                }

                AdminRoomUserListResponse res = new AdminRoomUserListResponse(roomName, rows);

                PrintWriter sender = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
                sender.println(res.toString());
                sender.flush();
                System.out.println("[SERVER] 방 사용자 목록 전송 완료: " + roomName + " (" + rows.size() + "명)");
                break;
            }
            
            case FORCE_EXIT_USER: {
            	ForceExitUserRequest req = new ForceExitUserRequest(message);
                String roomName = req.getRoomName();
                String targetUserId = req.getUserId();

                System.out.println("[ADMIN] 강제퇴장 요청 수신 → 방: " + roomName + ", 대상: " + targetUserId);

                // 1️⃣ ROOM_ID 조회
                String sql = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '" + roomName + "'";
                List<Map<String, Object>> rows = db.select(sql);
                if (rows.isEmpty()) {
                    System.err.println("[SERVER] 방 없음 → " + roomName);
                    break;
                }
                int roomId = ((Number) rows.get(0).get("ROOM_ID")).intValue();

                // 2️⃣ DB에서 멤버 삭제
                boolean deleted = chatService.exitChatRoom(roomId, targetUserId);
                PrintWriter sender = new PrintWriter(socket.getOutputStream());

                if (!deleted) {
                    sender.println("FORCE_EXIT_RESULT:" + roomName + "," + targetUserId + ",false");
                    sender.flush();
                    System.out.println("[SERVER] 강제퇴장 실패 → " + targetUserId);
                    break;
                }

                // 3️⃣ 대상 사용자에게만 '퇴장 통지' 전송
                Socket targetSocket = Application.userSocketMap.get(targetUserId);
                if (targetSocket != null && !targetSocket.isClosed()) {
                    try {
                        PrintWriter pw = new PrintWriter(targetSocket.getOutputStream());
                        pw.println("FORCE_EXIT_NOTICE:" + roomName);
                        pw.flush();
                        System.out.println("[SERVER] 강제퇴장 통지 전송 완료 → " + targetUserId);
                    } catch (Exception ex) {
                        System.err.println("[SERVER] 강제퇴장 통지 실패: " + ex.getMessage());
                    }
                } else {
                    System.out.println("[SERVER] 대상 유저 소켓 없음/종료됨 → " + targetUserId);
                }

                // 4️⃣ 남은 구성원에게 퇴장 알림 메시지 (MessageResponse 사용)
                String displayName = targetUserId; // 필요시 닉네임 조회 가능
                String exitMsg = "[" + displayName + "] 님이 강제퇴장되었습니다.";
                MessageResponse exitRes = new MessageResponse(
                        dto.type.MessageType.EXIT,
                        roomName,
                        displayName,
                        exitMsg
                );
                broadcastToRoom(roomId, exitRes, targetSocket);

                // 5️⃣ 방 구성원에게 최신 유저 목록 방송
                List<User> users = chatService.getChatRoomUsers(roomId);
                UserListResponse listRes = new UserListResponse(roomName, users);
                broadcast(listRes);
                System.out.println("[SERVER] 최신 유저 목록 방송 완료 (" + roomName + " / 인원: " + users.size() + ")");

                // 6️⃣ DB에 로그 남기기
                db.insertRow("CHAT_LOG",
                        List.of("ROOM_ID", "USER_ID", "MESSAGE", "TYPE"),
                        List.of(roomId, targetUserId, exitMsg, 0));

                // 7️⃣ 관리자에게 결과 회신
                sender.println("FORCE_EXIT_RESULT:" + roomName + "," + targetUserId + ",true");
                sender.flush();

                System.out.println("[SERVER] 강제퇴장 처리 완료 → 방:" + roomName + ", 유저:" + targetUserId);
                break;
            }
            
         // thread.ServerThread.processReceiveMessage(...)
            case GET_CHAT_LOGS: {
                System.out.println("[SERVER] 관리자 채팅 내역 요청 수신: " + message);
                dto.request.admin.GetChatLogsServerRequest req = new dto.request.admin.GetChatLogsServerRequest(message);
                String roomName = req.getRoomName();

                List<Map<String,Object>> logs = chatService.getChatLogsByRoomName(roomName);

                List<AdminChatLogListServerResponse.Row> rows = new java.util.ArrayList<>();
                for (Map<String,Object> r : logs) {
                    String ts = String.valueOf(r.get("TS"));
                    String userId = String.valueOf(r.get("USER_ID"));
                    String nick = String.valueOf(r.get("NICKNAME"));
                    int chattype = ((Number) r.get("TYPE")).intValue();
                    String msg = r.get("MESSAGE") == null ? "" : String.valueOf(r.get("MESSAGE"));
                    rows.add(new AdminChatLogListServerResponse.Row(ts, userId, nick, chattype, msg));
                }

                AdminChatLogListServerResponse res =
                    new AdminChatLogListServerResponse(roomName, rows);

                java.io.PrintWriter sender = new java.io.PrintWriter(socket.getOutputStream());
                sender.println(res.toString());
                sender.flush();

                System.out.println("[SERVER] 채팅 내역 전송 완료 (" + rows.size() + "건) room=" + roomName);
                break;
            }
            
            case DELETE_CHAT_LOG: {
                System.out.println("[SERVER] 관리자 채팅 삭제 요청 수신: " + message);

                DeleteChatLogServerRequest req = new DeleteChatLogServerRequest(message);

                String roomName = req.getRoomName();
                String userId   = req.getUserId();
                String ts       = req.getTimestamp();
                String chatmessage  = req.getChatMessage();

                boolean success = chatService.deleteChatLog(roomName, userId, ts, chatmessage);

                try {
                    PrintWriter sender = new PrintWriter(socket.getOutputStream());
                    // 간단한 결과 프로토콜: DELETE_CHAT_LOG_RESULT:roomName^userId^timestamp^true/false
                    sender.println("DELETE_CHAT_LOG_RESULT:" +
                            roomName + "^" + userId + "^" + ts + "^" + success);
                    sender.flush();
                } catch (Exception e) {
                    System.err.println("[SERVER] 삭제 결과 전송 실패: " + e.getMessage());
                }

                System.out.println("[SERVER] 채팅 삭제 결과 → room=" + roomName +
                        ", user=" + userId + ", ts=" + ts + ", success=" + success);

                break;
            }
            
            case DELETE_CHAT_ROOM: {
                System.out.println("[SERVER] 관리자 채팅방 삭제 요청 수신: " + message);

                dto.request.admin.DeleteChatRoomServerRequest req =
                        new dto.request.admin.DeleteChatRoomServerRequest(message);

                String roomName = req.getRoomName();

                // 1) 방 멤버 목록 조회 (알림용)
                String roomSql = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '" + roomName + "'";
                List<Map<String, Object>> roomRows = db.select(roomSql);
                int roomId = -1;
                if (!roomRows.isEmpty()) {
                    roomId = ((Number) roomRows.get(0).get("ROOM_ID")).intValue();
                }

                List<String> userIdsInRoom = new ArrayList<>();
                if (roomId != -1) {
                    String memberSql = "SELECT USER_ID FROM CHAT_ROOM_MEMBER WHERE ROOM_ID = " + roomId;
                    List<Map<String, Object>> memRows = db.select(memberSql);
                    for (Map<String,Object> r : memRows) {
                        userIdsInRoom.add(String.valueOf(r.get("USER_ID")));
                    }
                }

                // 2) 실제 DB 삭제 수행
                boolean success = chatService.deleteChatRoomDeep(roomName);

                // 3) 관리자에게 결과 전송
                try {
                    PrintWriter sender = new PrintWriter(socket.getOutputStream());
                    // DELETE_CHAT_ROOM_RESULT:roomName,true/false
                    sender.println("DELETE_CHAT_ROOM_RESULT:" + roomName + "," + success);
                    sender.flush();
                } catch (Exception e) {
                    System.err.println("[SERVER] 채팅방 삭제 결과 전송 실패: " + e.getMessage());
                }

                // 4) 방이 삭제되었다는 사실을 해당 방 멤버에게 알림
                if (success && !userIdsInRoom.isEmpty()) {
                    for (String uid : userIdsInRoom) {
                        java.net.Socket target = app.Application.userSocketMap.get(uid);
                        if (target == null || target.isClosed()) continue;
                        try {
                            PrintWriter pw = new PrintWriter(target.getOutputStream());
                            // CHAT_ROOM_DELETED:roomName
                            pw.println("CHAT_ROOM_DELETED:" + roomName);
                            pw.flush();
                            System.out.println("[SERVER] 방 삭제 알림 전송 → user=" + uid + ", room=" + roomName);
                        } catch (Exception ex) {
                            System.err.println("[SERVER] 방 삭제 알림 실패 → user=" + uid + " / " + ex.getMessage());
                        }
                    }
                }

                System.out.println("[SERVER] 채팅방 삭제 처리 완료 → room=" + roomName +
                        ", success=" + success + ", notifiedUsers=" + userIdsInRoom.size());

                break;
            }




            case SEND_EMAIL_CODE: {

                String[] arr = message.split(",");
                String name = arr[0];
                String birthday = arr[1];
                String email = arr[2];
                
                System.out.println("[서버스레드] SEND_EMAIL_CODE: 받은것 이름, 생일, 이메일"+name+birthday+email);

                ChatService service = new ChatService();

                PrintWriter out = new PrintWriter(socket.getOutputStream());

                // 1) DB에서 사용자 존재 여부 확인
                if (!service.existsUser(name, birthday, email)) {
                	System.out.println("[서버스래드] 해당하는 사용자가 없습니다.");
                    out.println("SEND_EMAIL_CODE_RESULT:NO_USER");
                    out.flush();
                    break;
                }

                // 2) 인증번호 생성
                String code = String.format("%06d", (int)(Math.random() * 1000000));

                // 3) 이메일 전송
                boolean success = EmailSenderUtil.sendVerificationCode(email, code);

                if (!success) {
                	System.out.println("[서버스레드] SEND_EMAIL_CODE 이메일 전송 오류");
                    out.println("SEND_EMAIL_CODE_RESULT:SEND_ERROR");
                    out.flush();
                    break;
                }

                // 4) 인증번호 DB 저장
                boolean saved = service.saveEmailAuth(email, code);

                if (saved) {
                	System.out.println("[서버스레드] SEND_EMAIL_CODE 이메일 전송 완료 및 디비에 저장");
                    out.println("SEND_EMAIL_CODE_RESULT:OK");
                } else {
                	System.out.println("[서버스레드] SEND_EMAIL_CODE 데이터베이스에 저장하지 못함");
                    out.println("SEND_EMAIL_CODE_RESULT:DB_ERROR");
                }

                out.flush();
                break;
            }


            
            
            case VERIFY_EMAIL_CODE: {
                String[] arr = message.split(",", 2);
                String email = arr[0];
                String code  = arr[1];

                String sql = """
                    SELECT 1 FROM EMAIL_AUTH
                    WHERE EMAIL='%s'
                    AND CODE='%s'
                    AND EXPIRE_AT > SYSTIMESTAMP
                """.formatted(email, code);

                boolean ok = !db.select(sql).isEmpty();

                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                sender.println("VERIFY_EMAIL_CODE_RESULT:" + ok);
                sender.flush();
                break;
            }
            
            case FIND_ID: {

                String[] arr = message.split(",");
                String name = arr[0];
                String birthday = arr[1];
                String email = arr[2];

                System.out.println("[SERVER] FIND_ID 요청 수신 → " + name + ", " + birthday + ", " + email);

                ChatService service = new ChatService();
                PrintWriter out = new PrintWriter(socket.getOutputStream());

                // DB에서 ID 조회
                String userId = service.findUserId(name, birthday, email);

                if (userId == null) {
                    out.println("FIND_ID_RESULT:NOT_FOUND");
                } else {
                    out.println("FIND_ID_RESULT:" + userId);
                }

                out.flush();
                break;
            }
            
            
            case SEND_PW_EMAIL_CODE: {
            	System.out.println("[서버스레드] SEND_PW_EMAIL_CODE: 메시지 "+ message);

                String[] arr = message.split(",");
                String id = arr[0];
                String name = arr[1];
                String email = arr[2];
                System.out.println("[서버스레드] SEND_PW_EMAIL_CODE: 받은것 아이디, 이름, 이메일"+id+name+email);

                ChatService service = new ChatService();
                PrintWriter out = new PrintWriter(socket.getOutputStream());

                // 1) 사용자 검증
                if (!service.existsUserForPw(id, name, email)) {
                    out.println("SEND_PW_EMAIL_CODE_RESULT:NO_USER");
                    out.flush();
                    break;
                }

                // 2) 인증번호 생성
                String code = String.format("%06d", (int)(Math.random() * 1000000));

                // 3) 이메일 발송
                boolean success = EmailSenderUtil.sendVerificationCode(email, code);
                if (!success) {
                    out.println("SEND_PW_EMAIL_CODE_RESULT:SEND_ERROR");
                    out.flush();
                    break;
                }

                // 4) 코드 저장
                service.saveEmailAuth(email, code);

                out.println("SEND_PW_EMAIL_CODE_RESULT:OK");
                out.flush();
                break;
            }


            
            
            case UPDATE_PASSWORD: {
            	System.out.println("[서버스레드] UPDATE_PASSWORD: 메시지 "+ message);

                String[] arr = message.split(",", 3);
                String userId = arr[0];
                String newPw = arr[1];

                ChatService service = new ChatService();
                PrintWriter out = new PrintWriter(socket.getOutputStream());

                boolean ok = service.updatePassword(userId, newPw);

                if (ok) {
                    out.println("UPDATE_PASSWORD_RESULT:OK");
                } else {
                    out.println("UPDATE_PASSWORD_RESULT:FAIL");
                }

                out.flush();
                break;
            }
            
            
            case FRIEND_SEARCH: {

                FriendSearchRequest req = new FriendSearchRequest(message);
                String myId = req.getMyId();
                String targetId = req.getTargetId();

                PrintWriter sender = new PrintWriter(socket.getOutputStream());

                // 1) 자기 자신 검색 → 실패
                if (myId.equalsIgnoreCase(targetId)) {
                    FriendSearchResultResponse res =
                            new FriendSearchResultResponse(false, "SELF");
                    sender.println(res.toString());
                    sender.flush();
                    break;
                }

                // 2) 유저 존재 여부
                User targetUser = chatService.getUserInfo(targetId);
                if (targetUser == null) {
                    FriendSearchResultResponse res =
                            new FriendSearchResultResponse(false, "NOT_FOUND");
                    sender.println(res.toString());
                    sender.flush();
                    break;
                }

                // 3) 성공 시 Base64 포함하여 구성
                String payload =
                        targetUser.getUserId() + "|" +
                        targetUser.getNickname() + "|" +
                        targetUser.getStatusMessage() + "|" +
                        targetUser.getProfilePhotoBase64();

                FriendSearchResultResponse res =
                        new FriendSearchResultResponse(true, payload);

                sender.println(res.toString());
                sender.flush();
                break;
            }

            
            case FRIEND_ADD: {

                FriendAddRequest req = new FriendAddRequest(message);
                String myId = req.getMyId();
                String friendId = req.getFriendId();

                boolean success = chatService.addFriend(myId, friendId);

                // 추가 성공 시 → 친구의 최신 정보 조회
                String nickname = "";
                String status = "";
                String base64 = "";

                if (success) {
                    Map<String, Object> user = db.selectOne(
                        "SELECT USER_ID, NICKNAME, STATUS_MESSAGE, PROFILE_PHOTO " +
                        "FROM USERS_JAVA_PROJECT WHERE USER_ID = '" + friendId + "'"
                    );

                    if (user != null) {
                        nickname = (String) user.get("NICKNAME");
                        status = (String) user.get("STATUS_MESSAGE");
                        System.out.println("[서버스레드] FRIEND_ADD 상태메시지 :" + status + ", " + nickname);
                        
                        byte[] photoBytes = (byte[]) user.get("PROFILE_PHOTO");
                        if (photoBytes != null) {
                            base64 = Base64.getEncoder().encodeToString(photoBytes);
                        }
                    }
                }

                // DTO 생성
                FriendAddResultResponse res =
                        new FriendAddResultResponse(success, friendId, nickname, status, base64);
                
                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                
                System.out.println("[서버스레드] 친구 추가 : " + res.toString());
                sender.println(res.toString());
                sender.flush();

                break;
            }
            
            case FRIEND_LIST_REQUEST: {
            	System.out.println("[서버스레드] FRIEND_LIST_REQUEST: 메시지 "+ message);
                FriendListServerRequest req = new FriendListServerRequest(message);
                
                String id = req.getMyId();
                
                

                System.out.println("[서버스레드] 칱구 목록 전송");
                List<Map<String, Object>> friends = chatService.getFriendList(id);
                FriendListServerResponse friendRes = new FriendListServerResponse(friends);
                
                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                
                System.out.println("[서버스레드] 친구 목록 전송 : " + friendRes.toString());
                sender.println(friendRes.toString());
                sender.flush();
                break;
            }
            
         // 1:1 채팅 생성 요청
            case PRIVATE_CHAT_CREATE: {
                dto.request.privatechat.PrivateChatCreateServerRequest req =
                    new dto.request.privatechat.PrivateChatCreateServerRequest(message);

                String myId = req.getMyId();
                String friendId = req.getFriendId();

                ChatRoom room = chatService.createPrivateChat(myId, friendId);

                PrintWriter out = new PrintWriter(socket.getOutputStream());
                dto.response.privatechat.PrivateChatCreateResponse res =
                    new dto.response.privatechat.PrivateChatCreateResponse(room);

                out.println(res.toString());
                out.flush();
                break;
            }

            // 내 1:1 채팅방 목록 요청
            case PRIVATE_CHAT_ROOM_LIST_REQUEST: {
                String myId = message.trim();

                List<Map<String,Object>> rooms = chatService.getPrivateChatRooms(myId);

                PrintWriter out = new PrintWriter(socket.getOutputStream());
                PrivateChatRoomListResponse res =
                    new PrivateChatRoomListResponse(rooms);
                System.out.println("PRIVATE_CHAT_ROOM_LIST_REQUEST : " + res.toString());
                out.println(res.toString());
                out.flush();
                break;
            }
            
            case GET_PRIVATE_CHAT_ROOMS: {
                System.out.println("[SERVER] 일반 채팅방 목록 요청 수신");

                // 1) DB에서 ROOM_TYPE != 0 목록 조회
                List<String> rows = chatService.getPrivateChatRoomRows();

                // 2) 응답 DTO 생성 후 전송
                GetPrivateChatRoomsResponse res = new GetPrivateChatRoomsResponse(rows);
                
                
                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                sender.println(res.toString());
                sender.flush();
                break;
            }
            
            case GET_ALL_USERS: {

                System.out.println("[SERVER] 전체 사용자 목록 요청 수신");

                List<User> users = chatService.adminGetAllUsers();

                AdminUserListResponse dto = new AdminUserListResponse(); // 서버 DTO

                for (User u : users) {
                    dto.addRow(new AdminUserListResponse.Row(
                            u.getUserId(),
                            u.getName(),
                            u.getNickname(),
                            u.getEmail(),
                            u.getGender(),
                            (u.getBirthday() != null ? u.getBirthday().toString() : ""),
                            u.getPhone(),
                            u.getAddress(),
                            u.getAddressDetail(),
                            u.getPostNumber(),
                            u.getStatusMessage(),
                            u.getProfilePhotoBase64()
                    ));
                }

                PrintWriter out = new PrintWriter(socket.getOutputStream());
                out.println(dto.toString());   // ← 반드시 GET_ALL_USERS_RESULT: 시작
                out.flush();

                break;
            }


            
            case ADMIN_ADD_USER: {

                AdminAddUserRequest req = new AdminAddUserRequest(message);
                String userId = req.getUserId();

                System.out.println("[SERVER] 관리자 - 사용자 추가 요청: " + userId);
                System.out.println("[서버스레드 ADMIN_ADD_USER 원문] : " + message);

                PrintWriter sender = new PrintWriter(socket.getOutputStream());

                try {
                    // 1) 중복 체크
                    String sqlCheck =
                        "SELECT COUNT(*) AS CNT FROM USERS_JAVA_PROJECT WHERE USER_ID = '" + userId + "'";

                    Map<String, Object> row = db.selectOne(sqlCheck);
                    long cnt = (row != null) ? Long.parseLong(row.get("CNT").toString()) : 0L;

                    if (cnt > 0) {
                        sender.println("ADMIN_ADD_USER_RESULT:" + userId + ",false,이미 존재하는 ID입니다.");
                        sender.flush();
                        break;
                    }

                    // 2) admin 사진 복사
                    String adminImgSql = "SELECT PROFILE_PHOTO FROM USERS_JAVA_PROJECT WHERE USER_ID = 'admin'";
                    Map<String, Object> imgMap = db.selectOne(adminImgSql);

                    byte[] adminImage = (imgMap != null && imgMap.get("PROFILE_PHOTO") instanceof byte[])
                            ? (byte[]) imgMap.get("PROFILE_PHOTO")
                            : null;

                    // 3) 이메일/이름 보정 (NOT NULL 컬럼)
                    String name  = (req.getName()  == null || req.getName().isBlank())
                                 ? req.getNickname()
                                 : req.getName();

                    String email = (req.getEmail() == null || req.getEmail().isBlank())
                                 ? (userId + "@example.com")
                                 : req.getEmail();

                    // 4) 생일 처리
                    java.sql.Date birth = null;
                    if (req.getBirthday() != null && !req.getBirthday().isBlank()) {
                        birth = java.sql.Date.valueOf(req.getBirthday());
                    }

                    // 5) INSERT
                    String sql =
                        "INSERT INTO USERS_JAVA_PROJECT (" +
                            "USER_ID, PASSWORD, NICKNAME, EMAIL, NAME, GENDER, BIRTHDAY," +
                            "PHONE, ADDRESS, ADDRESS_DETAIL, POSTNUMBER, PROFILE_PHOTO, STATUS_MESSAGE" +
                        ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

                    Connection conn = DatabaseUtil.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql);

                    ps.setString(1,  userId);
                    ps.setString(2,  "1234");                 // 비밀번호 고정
                    ps.setString(3,  req.getNickname());
                    ps.setString(4,  email);                  // EMAIL NOT NULL
                    ps.setString(5,  name);                   // NAME NOT NULL
                    ps.setString(6,  req.getGender());
                    if (birth != null) ps.setDate(7, birth);
                    else               ps.setNull(7, java.sql.Types.DATE);
                    ps.setString(8,  req.getPhone());
                    ps.setString(9,  req.getAddress());
                    ps.setString(10, req.getAddressDetail());
                    ps.setString(11, req.getPostNumber());

                    if (adminImage != null)
                        ps.setBytes(12, adminImage);
                    else
                        ps.setNull(12, java.sql.Types.BLOB);

                    ps.setString(13, req.getStatusMessage());

                    int rows = ps.executeUpdate();

                    ps.close();
                    conn.close();

                    if (rows > 0) {
                        sender.println("ADMIN_ADD_USER_RESULT:" + userId + ",true,등록 성공");
                    } else {
                        sender.println("ADMIN_ADD_USER_RESULT:" + userId + ",false,DB INSERT 실패");
                    }
                    sender.flush();

                } catch (Exception ex) {
                    ex.printStackTrace();
                    sender.println("ADMIN_ADD_USER_RESULT:" + userId + ",false,서버 오류:" + ex.getMessage());
                    sender.flush();
                }

                break;
            }



            
            case ADMIN_UPDATE_USER: {

                AdminUpdateUserRequest req = new AdminUpdateUserRequest(message);
                String userId = req.getUserId();

                System.out.println("[SERVER] 관리자 - 사용자 수정 요청: " + userId);
                System.out.println("[서버스레드 ADMIN_UPDATE_USER 원문] : " + message);

                PrintWriter sender = new PrintWriter(socket.getOutputStream());

                try {
                    // 이메일/이름 보정 (NOT NULL 방지)
                    String name  = (req.getName()  == null || req.getName().isBlank())
                                 ? req.getNickname()
                                 : req.getName();

                    String email = (req.getEmail() == null || req.getEmail().isBlank())
                                 ? (userId + "@example.com")
                                 : req.getEmail();

                    java.sql.Date birth = null;
                    if (req.getBirthday() != null && !req.getBirthday().isBlank()) {
                        birth = java.sql.Date.valueOf(req.getBirthday());
                    }

                    String sql =
                        "UPDATE USERS_JAVA_PROJECT SET " +
                            "NAME = ?, " +
                            "NICKNAME = ?, " +
                            "EMAIL = ?, " +
                            "GENDER = ?, " +
                            "BIRTHDAY = ?, " +
                            "PHONE = ?, " +
                            "ADDRESS = ?, " +
                            "ADDRESS_DETAIL = ?, " +
                            "POSTNUMBER = ?, " +
                            "STATUS_MESSAGE = ? " +
                        "WHERE USER_ID = ?";

                    Connection conn = DatabaseUtil.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql);

                    ps.setString(1, name);
                    ps.setString(2, req.getNickname());
                    ps.setString(3, email);
                    ps.setString(4, req.getGender());
                    if (birth != null) ps.setDate(5, birth);
                    else               ps.setNull(5, java.sql.Types.DATE);
                    ps.setString(6, req.getPhone());
                    ps.setString(7, req.getAddress());
                    ps.setString(8, req.getAddressDetail());
                    ps.setString(9, req.getPostNumber());
                    ps.setString(10, req.getStatusMessage());
                    ps.setString(11, userId);

                    int rows = ps.executeUpdate();

                    ps.close();
                    conn.close();

                    // 결과 DTO로 만들어서 전송 (클라에서 AdminUpdateUserResultResponse로 파싱)
                    AdminUpdateUserResultResponse resDto;
                    if (rows > 0) {
                        System.out.println("[SERVER] 사용자 정보 수정 완료");
                        resDto = new AdminUpdateUserResultResponse(userId, true, "수정 완료");
                    } else {
                        resDto = new AdminUpdateUserResultResponse(userId, false, "대상 없음");
                    }

                    sender.println(resDto.toString());
                    sender.flush();

                } catch (Exception ex) {
                    ex.printStackTrace();
                    AdminUpdateUserResultResponse err =
                            new AdminUpdateUserResultResponse(userId, false, "서버 오류: " + ex.getMessage());
                    sender.println(err.toString());
                    sender.flush();
                }

                break;
            }
            
            case ADMIN_MOVE_USER_TO_TRASH: {
                // payload = userId 하나라고 가정
                String userId = message.trim();
                boolean ok = chatService.moveUserToTrash(userId);

                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                String resultLine = "ADMIN_TRASH_ACTION_RESULT:MOVE_TO_TRASH|" +
                                    userId + "|" +
                                    ok + "|" +
                                    (ok ? "휴지통으로 이동 완료" : "휴지통 이동 실패");
                sender.println(resultLine);
                sender.flush();
                break;
            }

            case ADMIN_GET_TRASH_USERS: {
                System.out.println("[SERVER] 휴지통 사용자 목록 요청 수신");
                List<User> users = chatService.adminGetTrashUsers();

                AdminTrashUserListResponse dto = new AdminTrashUserListResponse();

                for (User u : users) {
                    dto.addRow(new AdminTrashUserListResponse.Row(
                            u.getUserId(),
                            u.getName(),
                            u.getNickname(),
                            u.getEmail(),
                            u.getGender(),
                            (u.getBirthday() != null ? u.getBirthday().toString() : ""),
                            u.getPhone(),
                            u.getAddress(),
                            u.getAddressDetail(),
                            u.getPostNumber(),
                            u.getStatusMessage(),
                            u.getProfilePhotoBase64()
                    ));
                }

                PrintWriter out = new PrintWriter(socket.getOutputStream());
                out.println(dto.toString());    // "GET_TRASH_USERS_RESULT:..."
                out.flush();
                break;
            }

            case ADMIN_RESTORE_USER: {
                String userId = message.trim();
                boolean ok = chatService.restoreUserFromTrash(userId);

                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                String resultLine = "ADMIN_TRASH_ACTION_RESULT:RESTORE|" +
                                    userId + "|" +
                                    ok + "|" +
                                    (ok ? "복원 완료" : "복원 실패");
                sender.println(resultLine);
                sender.flush();
                break;
            }

            case ADMIN_DELETE_USER_PERMANENT: {
                String userId = message.trim();
                boolean ok = chatService.deleteUserPermanently(userId);

                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                String resultLine = "ADMIN_TRASH_ACTION_RESULT:DELETE_ONE|" +
                                    userId + "|" +
                                    ok + "|" +
                                    (ok ? "영구 삭제 완료" : "영구 삭제 실패");
                sender.println(resultLine);
                sender.flush();
                break;
            }

            case ADMIN_DELETE_ALL_TRASH: {
                boolean ok = chatService.deleteAllTrashUsers();

                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                String resultLine = "ADMIN_TRASH_ACTION_RESULT:DELETE_ALL|" +
                                    "" + "|" +
                                    ok + "|" +
                                    (ok ? "휴지통 전체 삭제 완료" : "휴지통 전체 삭제 실패");
                sender.println(resultLine);
                sender.flush();
                break;
            }
            
            case GET_ROOM_USERS_USER: {
                System.out.println("[SERVER] 일반 유저 참여자 목록 요청: " + message);

                String roomName = message.trim();

                // 방 ID 조회
                String sql = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '" + roomName + "'";
                List<Map<String,Object>> rows = db.select(sql);

                if (rows.isEmpty()) {
                    System.err.println("[SERVER] 방을 찾을 수 없음: " + roomName);
                    break;
                }

                int roomId = ((Number) rows.get(0).get("ROOM_ID")).intValue();

                // 사용자 목록 조회
                List<User> users = chatService.getChatRoomUsers(roomId);

                // USER_LIST 응답 보내기
                UserListResponse res = new UserListResponse(roomName, users);

                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                out.println(res.toString());
                out.flush();

                break;
            }
            
         // processReceiveMessage(...) switch 문 안에 적당한 위치에 추가

            case GROUP_CHAT_CREATE: {
                System.out.println("[SERVER] GROUP_CHAT_CREATE 요청 수신: " + message);

                GroupChatCreateRequest req = new GroupChatCreateRequest(message);

                String ownerId  = req.getOwnerId();
                String roomName = req.getRoomName();
                List<String> memberIds = req.getMemberIds();

                System.out.println("[SERVER] 그룹 채팅 생성 요청 → owner=" + ownerId +
                        ", roomName=" + roomName + ", members=" + memberIds);

                ChatRoom room;
                try {
                    room = chatService.createGroupChat(ownerId, memberIds, roomName);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    // 간단한 에러 응답 (선택)
                    PrintWriter out = new PrintWriter(socket.getOutputStream());
                    out.println(DtoType.GROUP_CHAT_CREATE_RESULT + ":ERROR|" + ex.getMessage());
                    out.flush();
                    break;
                }

                GroupChatCreateResponse res = new GroupChatCreateResponse(room);

                PrintWriter out = new PrintWriter(socket.getOutputStream());
                out.println(res.toString());
                out.flush();

                System.out.println("[SERVER] 그룹 채팅 생성 완료 → roomId=" +
                        room.getRoomId() + ", name=" + room.getRoomName());
                break;
            }
            
         // thread.ServerThread.processReceiveMessage(...) 안의 switch(type) 에 추가

            case WHISPER_CHAT_CREATE: {
                System.out.println("[SERVER] WHISPER_CHAT_CREATE 요청 수신: " + message);

                WhisperChatCreateServerRequest req = new WhisperChatCreateServerRequest(message);
                String myId = req.getMyId();
                String targetId = req.getTargetId();
                String parentRoomName = req.getParentRoomName();

                System.out.println("[SERVER] 귓속말 요청 → my=" + myId + ", target=" + targetId +
                        ", parentRoom=" + parentRoomName);

                ChatRoom room;
                try {
                    room = chatService.createOrGetWhisperRoom(myId, targetId, parentRoomName);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    PrintWriter out = new PrintWriter(socket.getOutputStream());
                    out.println(DtoType.WHISPER_CHAT_CREATE_RESULT + ":ERROR|" + ex.getMessage());
                    out.flush();
                    break;
                }

                WhisperChatCreateResponse res = new WhisperChatCreateResponse(room);

                PrintWriter out = new PrintWriter(socket.getOutputStream());
                out.println(res.toString());
                out.flush();

                System.out.println("[SERVER] 귓속말 방 처리 완료 → roomId=" +
                        room.getRoomId() + ", name=" + room.getRoomName());

                break;
            }
            
            case EMOTICON_LIST_REQUEST: {

                List<Map<String,Object>> rows = chatService.getEmoticonList();

                // IMAGE(byte[]) → base64 문자열로 변환해서 새 리스트 구성
                List<Map<String,Object>> dtoRows = new java.util.ArrayList<>();

                for (Map<String,Object> r : rows) {
                    java.util.Map<String,Object> map = new java.util.HashMap<>();
                    map.put("EMO_ID", r.get("EMO_ID"));
                    map.put("NAME",   r.get("NAME"));

                    byte[] img = (byte[]) r.get("IMAGE");
                    String base64 = "";
                    if (img != null) {
                        base64 = java.util.Base64.getEncoder().encodeToString(img);
                    }
                    map.put("IMAGE_BASE64", base64);
                    dtoRows.add(map);
                }

                dto.response.emoticon.EmoticonListServerResponse res =
                        new dto.response.emoticon.EmoticonListServerResponse(dtoRows);
                PrintWriter sender = new PrintWriter(socket.getOutputStream());
                sender.println(res); // 이미 있는 MessageSender / broadcast 방식대로
                sender.flush();
                break;
            }

            
            case SEND_EMOTICON: {

                dto.request.emoticon.EmoticonSendRequest req =
                        new dto.request.emoticon.EmoticonSendRequest(message);

                String roomName = req.getRoomName();
                String userId   = req.getUserId();
                int emoId       = req.getEmoId();

                // ROOM_ID 찾기
                int roomId;
                if (roomName.matches("\\d+")) {
                    roomId = Integer.parseInt(roomName);
                } else {
                    String sqlRoom = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '" + roomName.replace("'", "''") + "'";
                    java.util.List<java.util.Map<String,Object>> rows = db.select(sqlRoom);
                    if (rows.isEmpty()) {
                        System.out.println("[SERVER] SEND_EMOTICON 방 없음: " + roomName);
                        break;
                    }
                    roomId = ((Number) rows.get(0).get("ROOM_ID")).intValue();
                }

                // DB 저장 (stub + BLOB)
                ChatLog log = chatService.saveEmoticonMessage(roomId, userId, emoId);

                // 발신자 표시명
                User senderUser = chatService.getUserInfo(userId);
                String display = (senderUser != null)
                        ? senderUser.getNickname() + "(" + senderUser.getUserId() + ")"
                        : userId;

                String base64 = "";
                if (log.getAttachData() != null) {
                    base64 = java.util.Base64.getEncoder().encodeToString(log.getAttachData());
                }

                dto.response.emoticon.EmoticonMessageServerResponse res =
                        new dto.response.emoticon.EmoticonMessageServerResponse(
                                roomName, display, emoId, base64
                        );

                broadcast(res);  // 방 인원 전체에게 전송 (이미 구현되어 있는 broadcast 활용)
                break;
            }

            
            case SEND_IMAGE: {

                dto.request.file.ImageSendRequest req =
                        new dto.request.file.ImageSendRequest(message);

                String roomName = req.getRoomName();
                String userId   = req.getUserId();
                String fileName = req.getFileName();
                String mimeType = req.getMimeType();
                String base64   = req.getBase64();

                int roomId = findRoomIdByName(roomName);
                if (roomId < 0) {
                    System.out.println("[SERVER] SEND_IMAGE 방 없음: " + roomName);
                    break;
                }

                byte[] data = new byte[0];
                if (base64 != null && !base64.isEmpty()) {
                    data = java.util.Base64.getDecoder().decode(base64);
                }

                // DB 저장 (TYPE=2, 메시지는 "[사진을 전송했습니다.]")
                ChatLog log = chatService.saveBinaryMessage(
                        roomId, userId, 2, fileName, mimeType, data
                );

                // 발신자 표시
                User senderUser = chatService.getUserInfo(userId);
                String display = (senderUser != null)
                        ? senderUser.getNickname() + "(" + senderUser.getUserId() + ")"
                        : userId;

                // 클라이언트에게 다시 보낼 때도 base64로
                String outBase64 = "";
                if (log.getAttachData() != null) {
                    outBase64 = java.util.Base64.getEncoder().encodeToString(log.getAttachData());
                }

                dto.response.file.ImageMessageServerResponse res =
                        new dto.response.file.ImageMessageServerResponse(
                                roomName, display, fileName, mimeType, outBase64
                        );

                broadcast(res);   // 해당 방 유저들 전체에게 보내기
                break;
            }

            case SEND_FILE: {

                dto.request.file.FileSendRequest req =
                        new dto.request.file.FileSendRequest(message);

                String roomName = req.getRoomName();
                String userId   = req.getUserId();
                String fileName = req.getFileName();
                String mimeType = req.getMimeType();
                String base64   = req.getBase64();

                int roomId = findRoomIdByName(roomName);
                if (roomId < 0) {
                    System.out.println("[SERVER] SEND_FILE 방 없음: " + roomName);
                    break;
                }

                byte[] data = new byte[0];
                if (base64 != null && !base64.isEmpty()) {
                    data = java.util.Base64.getDecoder().decode(base64);
                }

                // DB 저장 (TYPE=3, 메시지는 "[파일을 전송했습니다.]")
                ChatLog log = chatService.saveBinaryMessage(
                        roomId, userId, 3, fileName, mimeType, data
                );

                User senderUser = chatService.getUserInfo(userId);
                String display = (senderUser != null)
                        ? senderUser.getNickname() + "(" + senderUser.getUserId() + ")"
                        : userId;

                String outBase64 = "";
                if (log.getAttachData() != null) {
                    outBase64 = java.util.Base64.getEncoder().encodeToString(log.getAttachData());
                }

                int size = (log.getAttachData() == null) ? 0 : log.getAttachData().length;

                dto.response.file.FileMessageServerResponse res =
                        new dto.response.file.FileMessageServerResponse(
                                roomName, display, fileName, mimeType, outBase64, size
                        );

                broadcast(res);
                break;
            }
















            	
        }
        
    }

    // ====== 브로드캐스트 (현재는 방 필터링 없이 전체 전송) ======
    private void broadcast(DTO dto) {
        Iterator<Socket> it = Application.sockets.iterator();
        while (it.hasNext()) {
            Socket s = it.next();
            if (s == null || s.isClosed()) {
                it.remove();
                continue;
            }

            try {
                PrintWriter pw = new PrintWriter(s.getOutputStream());
                pw.println(dto);
                pw.flush();
            } catch (IOException ioe) {
                System.err.println("[BROADCAST ERROR] 소켓 전송 실패: " + s + " / " + ioe.getMessage());
                try {
                    s.close(); // 끊긴 소켓은 닫고
                } catch (IOException ignored) {}
                it.remove(); // 목록에서도 제거
            }
        }
    }
    
//    private void broadcast(DTO dto) {
//        try {
//            for (Socket s : Application.sockets) {
//                try {
//                    PrintWriter pw = new PrintWriter(s.getOutputStream());
//                    pw.println(dto);
//                    pw.flush();
//                } catch (IOException ioe) {
//                    System.err.println("[BROADCAST ERROR] " + ioe.getMessage());
//                }
//            }
//        } catch (Exception e) {
//            System.err.println("[BROADCAST FATAL] " + e.getMessage());
//        }
//    }
    
    private void broadcastToOthers(DTO dto, Socket exclude) {
    	System.out.println("[DEBUG] 현재 접속 중 소켓 수: " + Application.sockets.size());
        for (Socket s : Application.sockets) {
            if (s == null || s == exclude) continue; // 자기 자신 제외
            try {
                PrintWriter pw = new PrintWriter(s.getOutputStream());
                pw.println(dto);
                pw.flush();
            } catch (IOException ioe) {
                System.err.println("[BROADCAST ERROR] " + ioe.getMessage());
            }
        }
    }
    
    private void broadcastToRoom(int roomId, DTO dto, Socket excludeSocket) {
        try {
            // 현재 방에 속한 모든 유저 조회
            String sql = "SELECT USER_ID FROM CHAT_ROOM_MEMBER WHERE ROOM_ID = " + roomId;
            List<Map<String, Object>> members = db.select(sql);

            for (Map<String, Object> m : members) {
                String memberId = (String) m.get("USER_ID");
                Socket s = Application.userSocketMap.get(memberId);

                if (s != null && !s.isClosed() && s != excludeSocket) {
                    try {
                        PrintWriter pw = new PrintWriter(s.getOutputStream());
                        pw.println(dto);
                        pw.flush();
                        System.out.println("[SERVER] 메시지 전송 → " + memberId);
                    } catch (Exception ex) {
                        System.err.println("[SERVER] 메시지 전송 실패 → " + memberId + " / " + ex.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[SERVER] broadcastToRoom 예외 → " + e.getMessage());
        }
    }


    // ====== Base64 → byte[] ======
    private byte[] decodeBase64OrNull(String base64) {
        try {
            if (base64 == null || base64.isBlank()) return null;
            return java.util.Base64.getDecoder().decode(base64);
        } catch (IllegalArgumentException e) {
            System.out.println("이미지 Base64 디코딩 실패 (null로 처리): " + e.getMessage());
            return null;
        }
    }
    
 // ===== 사용자 연결 종료 시 자동 로그아웃 처리 =====
    private void handleDisconnect() {
        System.out.println("[DEBUG] handleDisconnect() 호출됨");
        try {
            if (socket == null) {
                System.out.println("[DEBUG] 소켓이 null → 종료 불필요");
                return;
            }
            if (socket.isClosed()) {
                System.out.println("[DEBUG] 이미 닫힌 소켓 → 종료 불필요");
                return;
            }
            

            String userIp = socket.getInetAddress().getHostAddress();
            System.out.println("[DEBUG] 종료된 소켓 IP: " + userIp);

            // DB에서 현재 연결된 유저 찾기
            String findSql = """
                SELECT USER_ID FROM USER_STATUS
                 WHERE IP_ADDRESS = '%s' AND IS_ACTIVE = 1
                 FETCH FIRST 1 ROWS ONLY
            """.formatted(userIp);

            List<Map<String, Object>> list = db.select(findSql);
            System.out.println("[DEBUG] USER_STATUS 검색 결과 수: " + list.size());

            if (list.isEmpty()) {
                System.out.println("[서버스레드] 종료된 소켓의 로그인 유저 없음 (" + userIp + ")");
                return;
            }

            String userId = (String) list.get(0).get("USER_ID");
            System.out.println("[DEBUG] 종료 대상 USER_ID = " + userId);
            
            // 나갈시 유저 소켓 맵에서 제거
            Application.userSocketMap.remove(userId);
            System.out.println("[서버스레드] userSocketMap에서 제거됨 → " + userId);

            // USER_STATUS 종료
            boolean statusUpdated = db.executeUpdate("""
                UPDATE USER_STATUS
                   SET IS_ACTIVE = 0,
                       LOGOUT_TIME = SYSTIMESTAMP
                 WHERE USER_ID = '%s'
            """.formatted(userId));

            System.out.println("[DEBUG] USER_STATUS 업데이트 결과: " + statusUpdated);

            // USER_SESSION 종료
            boolean sessionUpdated = db.executeUpdate("""
                UPDATE USER_SESSION
                   SET IS_ACTIVE = 0,
                       LOGOUT_TIME = SYSTIMESTAMP
                 WHERE USER_ID = '%s'
                   AND IS_ACTIVE = 1
            """.formatted(userId));

            System.out.println("[DEBUG] USER_SESSION 업데이트 결과: " + sessionUpdated);

            System.out.println("[서버스레드] 세션 종료 처리 완료 → " + userId);

        } catch (Exception e) {
            System.err.println("[서버스레드 ERROR] 세션 종료 처리 실패: " + e.getMessage());
        } finally {
            try {
                socket.close();
                System.out.println("[DEBUG] 소켓 정상 종료");
            } catch (IOException ignore) {}
            Application.sockets.remove(socket);
            System.out.println("[DEBUG] Application.sockets 목록에서 제거됨");
        }
    }
    
    private String n(Object o) {
        return (o == null) ? "" : o.toString();
    }
    
    private int findRoomIdByName(String roomName) {
        if (roomName.matches("\\d+")) {
            return Integer.parseInt(roomName);
        }
        String sql = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '"
                + roomName.replace("'", "''") + "'";
        java.util.List<java.util.Map<String,Object>> rows = chatService.db.select(sql);
        if (rows.isEmpty()) {
            return -1;
        }
        return ((Number) rows.get(0).get("ROOM_ID")).intValue();
    }

}

