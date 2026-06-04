//package thread;
//
//import app.Application;
//
//import java.io.IOException;
//import java.io.PrintWriter;
//import java.net.Socket;
//import java.nio.charset.StandardCharsets;
//import java.sql.Date;
//import java.time.LocalDate;
//import java.util.ArrayList;
//import java.util.List;
//
//import dao.ChatDao;
//import domain.ChatRoom;
//import domain.User;
//import dto.request.*;
//import dto.request.register.IdCheckRequest;
//import dto.request.register.NicknameCheckRequest;
//import dto.request.register.RegisterRequest;
//import dto.response.*;
//import dto.response.login.LoginResponse;
//import dto.response.register.*;
//import dto.type.DtoType;
//import dto.type.MessageType;
//import exception.ChatRoomExistException;
//import exception.ChatRoomNotFoundException;
//import exception.UserNotFoundException;
//import service.ChatService;
//import util.DatabaseUtil;   // ✅ 당신이 만든 DatabaseUtil 사용
//
//public class ServerThread extends Thread {
//
//    private final Socket socket; // 담당자 (not 문지기)
//    private final ChatService chatService;
//
//    // ✅ DB 유틸
//    private final DatabaseUtil db;
//
//    public ServerThread(Socket socket, ChatService chatService) {
//        this.socket = socket;
//        this.chatService = chatService;
//        this.db = new DatabaseUtil(); // DB 접속정보는 DatabaseUtil 내부 상수 사용
//    }
//
//    @Override
//    public void run() {
//        super.run();
//
//        try {
//            // 🔹 스트림 한 번만 생성
//            java.io.DataInputStream dis = new java.io.DataInputStream(socket.getInputStream());
//
//            while (true) {
//                // 🔹 1. 먼저 길이(int 4바이트)를 읽음
//                int length;
//                try {
//                    length = dis.readInt();
//                } catch (IOException e) {
//                    System.out.println("클라이언트 연결 종료됨: " + socket);
//                    Application.sockets.remove(socket);
//                    socket.close();
//                    return;
//                }
//
//                // 🔹 2. 지정된 길이만큼 데이터를 정확히 읽음
//                byte[] data = new byte[length];
//                dis.readFully(data);
//
//                // 🔹 3. UTF-8 문자열로 변환
//                String str = new String(data, StandardCharsets.UTF_8);
//
//                // 🔹 4. DtoType과 메시지 분리
//                String[] token = str.split(":", 2);
//                if (token.length < 2) {
//                    System.out.println("잘못된 메시지 형식 수신: " + str);
//                    continue;
//                }
//
//                DtoType type = DtoType.valueOf(token[0]);
//                String message = token[1];
//
//                // 🔹 5. 메시지 처리 (DB 작업은 DatabaseUtil로)
//                processReceiveMessage(type, message);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//            System.out.println("서버 스레드 예외: " + e.getMessage());
//        }
//    }
//
//    private void processReceiveMessage(DtoType type, String message)
//            throws UserNotFoundException, ChatRoomNotFoundException, ChatRoomExistException, IOException {
//
//        switch (type) {
//
//            // 아이디 중복 체크
//            case IDCHECK: {
//                IdCheckRequest idReq = new IdCheckRequest(message);
//
//                // ✅ 정확히 일치 여부(대소문 구분) — 필요에 따라 caseInsensitive=true로 바꿀 수 있음
//                boolean exists = db.exists("USERS_JAVA_PROJECT", "USER_ID", idReq.id, false);
//
//                IdCheckResponse idcheckresponse = new IdCheckResponse();
//                idcheckresponse.setIdCheck(!exists); // 존재하면 false, 없으면 true(사용 가능)
//
//                PrintWriter sender = new PrintWriter(socket.getOutputStream());
//                sender.println(idcheckresponse);
//                sender.flush();
//                break;
//            }
//
//            // 닉네임 중복 체크
//            case NICKNAMECHECK: {
//                NicknameCheckRequest nicknameReq = new NicknameCheckRequest(message);
//
//                boolean exists = db.exists("USERS_JAVA_PROJECT", "NICKNAME", nicknameReq.nickname, false);
//
//                NicknameCheckResponse nicknamecheckresponse = new NicknameCheckResponse();
//                nicknamecheckresponse.setNicknameCheck(!exists); // 존재하면 false, 없으면 true(사용 가능)
//
//                PrintWriter sender = new PrintWriter(socket.getOutputStream());
//                sender.println(nicknamecheckresponse);
//                sender.flush();
//                break;
//            }
//
//            // 회원가입 (다중 컬럼 + DATE + BLOB)
//            case REGISTER: {
//                RegisterRequest req = new RegisterRequest(message);
//
//                // BIRTHDAY: "YYYY-MM-DD" → java.sql.Date (컬럼이 DATE 타입 가정)
//                Date birthDate = null;
//                if (req.birthday != null && !req.birthday.isBlank()) {
//                    // 안전하게 파싱 — 형식 보장(YYYY-MM-DD) 전제
//                    LocalDate ld = LocalDate.parse(req.birthday);
//                    birthDate = Date.valueOf(ld);
//                }
//
//                // PROFILE_PHOTO: Base64 → byte[] (없으면 null)
//                byte[] profileBytes = decodeBase64OrNull(req.profilePhotoPath);
//
//                // insertRow로 한번에 삽입
//                List<String> columns = new ArrayList<>();
//                List<Object> values = new ArrayList<>();
//
//                columns.add("USER_ID");        values.add(req.id);
//                columns.add("PASSWORD");       values.add(req.password);
//                columns.add("NICKNAME");       values.add(req.nickname);
//                columns.add("EMAIL");          values.add(req.email);
//                columns.add("NAME");           values.add(req.name);
//                columns.add("GENDER");         values.add(req.gender);
//                columns.add("BIRTHDAY");       values.add(birthDate);      // java.sql.Date
//                columns.add("PHONE");          values.add(req.phone);
//                columns.add("ADDRESS");        values.add(req.address);
//                columns.add("ADDRESS_DETAIL"); values.add(req.addressDetail);
//                columns.add("POSTNUMBER");     values.add(req.postnumber);
//                columns.add("PROFILE_PHOTO");  values.add(profileBytes);   // byte[] (BLOB), null 가능
//
//                boolean success = db.insertRow("USERS_JAVA_PROJECT", columns, values);
//
//                System.out.println(success
//                        ? "회원가입 성공 (이미지 포함 가능): " + req.id
//                        : "회원가입 실패: " + req.id);
//
//                // 필요 시 회원가입 결과 응답 DTO를 만들어 클라이언트에 보내세요.
//                break;
//            }
//
//            case LOGIN: {
//                // 사용자 추가
//                LoginRequest loginReq = new LoginRequest(message);
//                User user = new User(socket, loginReq);
//                
//                List<String> columns = new ArrayList<>();
//                List<Object> values = new ArrayList<>();
//                
//                String id = loginReq.getId();
//                String password = loginReq.getPassword();
//                
//                boolean exists = db.existsRow(
//                	    "USERS_JAVA_PROJECT",
//                	    List.of("USER_ID", "PASSWORD"),
//                	    List.of(id, password)
//                	);
//                
//                //테스트 출력
//                System.out.println(id);
//                System.out.println(password);
//                System.out.println("로그인정보 유무: "+exists);
//                
//                LoginResponse loginresponse = new LoginResponse();
//                loginresponse.setloginCheck(exists);
//                PrintWriter sender = new PrintWriter(socket.getOutputStream());
//                sender.println(loginresponse);
//                sender.flush();
//                
//                
////                chatService.addUser(user);
////                chatService.enterLobby(user); // 처음 채팅방에 들어가면 로비로
////
////                // [to 채팅방에 있는 다른 사용자] 입장 메시지 전송
////                MessageResponse lobbyEnterMessageRes = new MessageResponse(
////                        MessageType.ENTER, ChatDao.LOBBY_CHAT_NAME, user.getName(), user.getEnterString());
////                sendMessage(lobbyEnterMessageRes);
////
////                // [to 로그인 사용자] 초기 데이터 전송 (전체 사용자 리스트, 채팅방 리스트)
////                List<ChatRoom> chatRooms = chatService.getChatRooms();
////                List<User> users = chatService.getUsers();
////
////                InitDataResponse initRes = new InitDataResponse(chatRooms, users);
////                sendMessage(initRes);
////
////                // [to 채팅방에 있는 다른 사용자] 사용자 리스트 전송
////                UserListResponse userListRes = new UserListResponse(ChatDao.LOBBY_CHAT_NAME, chatService.getUsers());
////                sendMessage(userListRes);
//                break;
//            }
//
//            case MESSAGE: {
//                // [to 채팅방에 있는 다른 사용자] 메시지 전송
//                MessageResponse messageResponse = new MessageResponse(message);
//                sendMessage(messageResponse);
//                break;
//            }
//
//            case CREATE_CHAT: {
//                CreateChatRoomRequest createChatRoomReq = new CreateChatRoomRequest(message);
//
//                ChatRoom chatRoom = chatService.createChatRoom(
//                        createChatRoomReq.getName(), createChatRoomReq.getUserId());
//                chatService.enterChatRoom(chatRoom.getName(), createChatRoomReq.getUserId());
//
//                // 새로 생성된 방 정보 전송
//                CreateChatRoomResponse createChatRoomRes = new CreateChatRoomResponse(chatRoom);
//                sendMessage(createChatRoomRes);
//
//                // [to 채팅방에 있는 모든 사용자 (나 자신 포함)] 사용자 리스트 전송
//                UserListResponse chatRoomUserListRes = new UserListResponse(
//                        chatRoom.getName(), chatService.getChatRoomUsers(chatRoom.getName()));
//                sendMessage(chatRoomUserListRes);
//                break;
//            }
//            
//            case ENTER_CHAT: {
//                System.out.println("엔터 메시지: ---- " + message);
//                EnterChatRequest enterChatReq = new EnterChatRequest(message);
//                String enterChatRoomName = enterChatReq.getChatRoomName();
//                String userId = enterChatReq.getUserId();
//
//                //오픈 채팅이면 ROOM_ID = 1로 고정
//                if (enterChatRoomName.equals("OPEN_CHAT")) {
//                    enterChatRoomName = "1";
//                }
//
//                //이미 존재하는지 확인 (중복 방지)
//                boolean exists = db.existsRow(
//                    "CHAT_ROOM_MEMBER",
//                    List.of("ROOM_ID", "USER_ID"),
//                    List.of(enterChatRoomName, userId)
//                );
//
//                PrintWriter sender = new PrintWriter(socket.getOutputStream());
//
//                if (!exists) {
//                    //없으면 DB에 새로 추가
//                	System.out.println("디비에 추가");
//                	System.out.println(enterChatRoomName);
//                	System.out.println(userId);
//                    List<String> columns = new ArrayList<>();
//                    List<Object> values = new ArrayList<>();
//                    columns.add("ROOM_ID"); values.add(Integer.parseInt(enterChatRoomName));
//                    columns.add("USER_ID"); values.add(userId);
//
//                    boolean success = db.insertRow("CHAT_ROOM_MEMBER", columns, values);
//                    System.out.println("채팅방 입장 기록 저장 성공: " + success);
//
//                    // 채팅 서비스 내에서도 입장 처리
//                    chatService.enterChatRoom(enterChatRoomName, userId);
//
//                    // [to 채팅방에 있는 다른 사용자] 입장 메시지 전송
//                    User enterUser = chatService.getUser(userId);
//                    MessageResponse enterChatRoomEnterMessageRes = new MessageResponse(
//                        MessageType.ENTER, enterChatRoomName, enterUser.getName(), enterUser.getEnterString()
//                    );
//                    sendMessage(enterChatRoomEnterMessageRes);
//
//                    // [to 채팅방에 있는 모든 사용자 (나 자신 포함)] 사용자 리스트 전송
//                    UserListResponse enterChatRoomUserListRes = new UserListResponse(
//                        enterChatRoomName, chatService.getChatRoomUsers(enterChatRoomName)
//                    );
//                    sendMessage(enterChatRoomUserListRes);
//
//                    // ✅ 클라이언트에게 성공 응답 전송
//                    sender.println("ENTER_SUCCESS:" + enterChatRoomName);
//                    sender.flush();
//
//                } else {
//                    //이미 입장 기록이 있으면, 단순히 접속 허용 응답
//                	System.out.println("디비에 이미 있음");
//                	System.out.println(enterChatRoomName);
//                	System.out.println(userId);
//                    System.out.println("이미 DB에 존재하는 유저(" + userId + ")의 입장 요청");
//                    sender.println("ENTER_EXISTS:" + enterChatRoomName);
//                    sender.flush();
//
//                    // 메모리상 채팅방 사용자 목록에 재등록
//                    chatService.enterChatRoom(enterChatRoomName, userId);
//                }
//
//                break;
//            }
//
////            case ENTER_CHAT: {
////                // 서버에 채팅방에 들어온 사용자 설정
////            	System.out.println("엔터 메시지: ---- " + message);
////                EnterChatRequest enterChatReq = new EnterChatRequest(message);
////                String enterChatRoomName = enterChatReq.getChatRoomName();
////                String userId = enterChatReq.getUserId();
////                
////                //오픝 채팅이면 1
////                if(enterChatRoomName.equals("OPEN_CHAT")) {
////                	enterChatRoomName = "1";
////                }
////                
////                //디비에 저장
////                List<String> columns = new ArrayList<>();
////                List<Object> values = new ArrayList<>();
////                
////                
////                
////                columns.add("ROOM_ID");       values.add(enterChatRoomName);
////                columns.add("USER_ID");       values.add(userId);
////                
////                
////                boolean success = db.insertRow("CHAT_ROOM_MEMBER", columns, values);
////                
////                chatService.enterChatRoom(enterChatRoomName, userId);
////
////                // [to 채팅방에 있는 다른 사용자] 입장 메시지 전송
////                User enterUser = chatService.getUser(userId);
////                MessageResponse enterChatRoomEnterMessageRes = new MessageResponse(
////                        MessageType.ENTER, enterChatRoomName, enterUser.getName(), enterUser.getEnterString());
////                sendMessage(enterChatRoomEnterMessageRes);
////
////                // [to 채팅방에 있는 모든 사용자 (나 자신 포함)] 사용자 리스트 전송
////                UserListResponse enterChatRoomUserListRes = new UserListResponse(
////                        enterChatRoomName, chatService.getChatRoomUsers(enterChatRoomName));
////                sendMessage(enterChatRoomUserListRes);
////                break;
////            }
//
//            case EXIT_CHAT: {
//                ExitChatRequest exitChatReq = new ExitChatRequest(message);
//                ChatRoom exitChatRoom = chatService.getChatRoom(exitChatReq.getChatRoomName());
//                String exitChatRoomName = exitChatRoom.getName();
//                User exitUser = chatService.exitChatRoom(exitChatReq.getChatRoomName(), exitChatReq.getUserId());
//
//                if (exitChatRoom.ieExistUser()) {
//                    // [to 채팅방에 있는 다른 사용자] 퇴장 메시지 전송
//                    MessageResponse chatRoomExitMessageRes = new MessageResponse(
//                            MessageType.EXIT, exitChatReq.getChatRoomName(),
//                            exitUser.getName(), exitUser.getExitString());
//                    sendMessage(chatRoomExitMessageRes);
//
//                    // [to 채팅방에 있는 모든 사용자 (나 자신 포함)] 사용자 리스트 전송
//                    UserListResponse exitChatRoomUserListRes = new UserListResponse(
//                            exitChatRoomName, chatService.getChatRoomUsers(exitChatRoomName));
//                    sendMessage(exitChatRoomUserListRes);
//                } else {
//                    // 채팅방에 더 이상 사용자가 없는 경우 → 채팅방 목록 갱신
//                    ChatRoomListResponse chatRoomListRes = new ChatRoomListResponse(chatService.getChatRooms());
//                    sendMessage(chatRoomListRes);
//                }
//                break;
//            }
//        }
//    }
//
//    private void sendMessage(DTO dto) {
//        DtoType type = dto.getType();
//
//        try {
//            PrintWriter sender = null;
//            switch (type) {
//
//            
//
//                case LOGIN: {
//                    InitDataResponse initDataResponse = (InitDataResponse) dto;
//
//                    // 로그인 한 자신에게만 전송
//                    sender = new PrintWriter(socket.getOutputStream());
//                    sender.println(initDataResponse);
//                    sender.flush();
//                    break;
//                }
//
//                // 채팅방에 표시되는 메시지 전송 (입장 메시지, 대화 메시지)
//                case MESSAGE: {
//                    MessageResponse messageReq = (MessageResponse) dto;
//
//                    ChatRoom chatRoom = chatService.getChatRoom(messageReq.getChatRoomName());
//                    List<User> chatUsers = chatRoom.getUsers();
//
//                    // 나를 제외한 사용자에게 모두 출력
//                    for (User user : chatUsers) {
//                        Socket s = user.getSocket();
//                        if (s != socket) {
//                            sender = new PrintWriter(s.getOutputStream());
//                            sender.println(messageReq);
//                            sender.flush();
//                        }
//                    }
//                    break;
//                }
//
//                case USER_LIST: {
//                    // dto 에 담긴 사용자 리스트에 따라 추가
//                    UserListResponse userListRes = (UserListResponse) dto;
//
//                    for (User user : userListRes.getUsers()) {
//                        Socket s = user.getSocket();
//                        sender = new PrintWriter(s.getOutputStream());
//                        sender.println(userListRes);
//                        sender.flush();
//                    }
//                    break;
//                }
//
//                case CREATE_CHAT: {
//                    CreateChatRoomResponse createChatRoomResponse = (CreateChatRoomResponse) dto;
//
//                    for (Socket s : Application.sockets) {
//                        sender = new PrintWriter(s.getOutputStream());
//                        sender.println(createChatRoomResponse);
//                        sender.flush();
//                    }
//                    break;
//                }
//
//                case CHAT_ROOM_LIST: {
//                    ChatRoomListResponse chatRoomListResponse = (ChatRoomListResponse) dto;
//
//                    for (Socket s : Application.sockets) {
//                        sender = new PrintWriter(s.getOutputStream());
//                        sender.println(chatRoomListResponse);
//                        sender.flush();
//                    }
//                    break;
//                }
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//    // ======== 헬퍼 ========
//
//    /** Base64 → byte[], 입력이 null/빈문자열이면 null 반환 */
//    private byte[] decodeBase64OrNull(String base64) {
//        try {
//            if (base64 == null || base64.isBlank()) return null;
//            return java.util.Base64.getDecoder().decode(base64);
//        } catch (IllegalArgumentException e) {
//            System.out.println("이미지 Base64 디코딩 실패 (null로 처리): " + e.getMessage());
//            return null;
//        }
//    }
//}
