package service;

import domain.ChatLog;
import domain.ChatRoom;
import domain.User;
import exception.ChatRoomExistException;
import exception.ChatRoomNotFoundException;
import util.DatabaseUtil;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.*;

import java.sql.Blob;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Oracle DB 기반 채팅 서비스
 * - 채팅방 생성, 입장, 퇴장, 조회
 */
public class ChatService {

    public final DatabaseUtil db;
    
    private String defaultAdminProfileBase64;

    public ChatService() {
        this.db = new DatabaseUtil(); // 직접 DatabaseUtil 생성
        
        try {
            Path p = Paths.get("admin/default_profile.png");
            byte[] data = Files.readAllBytes(p);
            defaultAdminProfileBase64 = Base64.getEncoder().encodeToString(data);
        } catch (Exception e) {
            defaultAdminProfileBase64 = null;
            System.out.println("챗서비스 기본 파일을 찾지 못함");
        }
   

    }

    /** 채팅방 생성 (중복 방지) */
    public ChatRoom createChatRoom(String roomName, String ownerId) throws ChatRoomExistException {
        boolean exists = db.existsRow("CHAT_ROOM", List.of("ROOM_NAME"), List.of(roomName));
        if (exists) throw new ChatRoomExistException(roomName);

        List<String> cols = List.of("ROOM_NAME", "OWNER_ID", "CREATED_AT");
        List<Object> vals = List.of(roomName, ownerId, new Date(System.currentTimeMillis()));
        boolean ok = db.insertRow("CHAT_ROOM", cols, vals);
        if (!ok) throw new RuntimeException("채팅방 생성 실패");

        // ROOM_ID 가져오기 (ROOM_NAME unique 가정)
        String sql = """
            SELECT ROOM_ID, ROOM_NAME, OWNER_ID, CREATED_AT
            FROM CHAT_ROOM
            WHERE ROOM_NAME = '%s'
        """.formatted(roomName);

        List<Map<String, Object>> rows = db.select(sql);
        if (rows.isEmpty()) throw new RuntimeException("채팅방 조회 실패");

        Map<String, Object> r = rows.get(0);
        ChatRoom room = new ChatRoom(((Number) r.get("ROOM_ID")).intValue(), (String) r.get("ROOM_NAME"));
        room.setOwnerId((String) r.get("OWNER_ID"));
        Timestamp ts = (Timestamp) r.get("CREATED_AT");
        Date createdAt = ts != null ? new Date(ts.getTime()) : null;
        return room;
    }

    /** 채팅방 입장 (멤버십 등록) */
    public boolean enterChatRoom(int roomId, String userId) {
        boolean exists = db.existsRow(
            "CHAT_ROOM_MEMBER",
            List.of("ROOM_ID", "USER_ID"),
            List.of(roomId, userId)
        );
        if (exists) return true;

        return db.insertRow(
            "CHAT_ROOM_MEMBER",
            List.of("ROOM_ID", "USER_ID"),
            List.of(roomId, userId)
        );
    }

    /** 채팅방 퇴장 (멤버십 제거) */
    public boolean exitChatRoom(int roomId, String userId) {
        String sql = "DELETE FROM CHAT_ROOM_MEMBER WHERE ROOM_ID = " + roomId + " AND USER_ID = '" + userId + "'";
        return db.executeUpdate(sql);
    }

    /** 해당 방의 유저 목록 */
    public List<User> getChatRoomUsers(int roomId) {
        List<Map<String, Object>> rows = db.getChatRoomMembers(roomId);
        List<User> users = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            User u = new User();
            u.setUserId((String) r.get("USER_ID"));
            u.setNickname((String) r.get("NICKNAME"));
            u.setName((String) r.get("NAME"));
            u.setEmail((String) r.get("EMAIL"));
            users.add(u);
        }
        return users;
    }
    
    /** 
     * 해당 방의 유저 목록 (ROOM_NAME 기준)
     * 1️⃣ ROOM_NAME → ROOM_ID 조회
     * 2️⃣ ROOM_ID로 getChatRoomUsers() 호출
     */
    public List<User> getChatRoomUsersByName(String roomName) {
        String sql = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '" + roomName + "'";
        List<Map<String, Object>> rows = db.select(sql);

        if (rows.isEmpty()) {
            System.err.println("[WARN] 채팅방 '" + roomName + "' 을(를) 찾을 수 없습니다.");
            return Collections.emptyList();
        }

        int roomId = ((Number) rows.get(0).get("ROOM_ID")).intValue();
        return getChatRoomUsers(roomId);
    }
    
    /** 관리자용 전체 채팅방 목록 (방 이름, 방장 아이디, 생성일자, 참여 인원 수 포함) */
    public List<Map<String, Object>> getChatRoomsWithMemberCount() {
        String sql = """
            SELECT
                CR.ROOM_ID,
                CR.ROOM_NAME,
                CR.OWNER_ID,
                TO_CHAR(CR.CREATED_AT, 'YYYY-MM-DD') AS CREATED_DATE,
                NVL(MC.MEMBER_COUNT, 0) AS MEMBER_COUNT
            FROM CHAT_ROOM CR
            LEFT JOIN (
                SELECT ROOM_ID, COUNT(*) AS MEMBER_COUNT
                FROM CHAT_ROOM_MEMBER
                GROUP BY ROOM_ID
            ) MC ON CR.ROOM_ID = MC.ROOM_ID
            ORDER BY CR.ROOM_ID
        """;

        List<Map<String, Object>> rows = db.select(sql);
        return rows;
    }


    /** 모든 채팅방 목록 */
    public List<ChatRoom> getChatRooms() {
        String sql = "SELECT ROOM_ID, ROOM_NAME, OWNER_ID, CREATED_AT FROM CHAT_ROOM ORDER BY ROOM_ID";
        List<Map<String, Object>> rows = db.select(sql);

        List<ChatRoom> rooms = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            ChatRoom room = new ChatRoom(((Number) r.get("ROOM_ID")).intValue(), (String) r.get("ROOM_NAME"));
            room.setOwnerId((String) r.get("OWNER_ID"));
            room.setCreatedAt((Date) r.get("CREATED_AT"));
            rooms.add(room);
        }
        return rooms;
    }

    /** 특정 채팅방 단건 조회 */
    public ChatRoom getChatRoom(int roomId) throws ChatRoomNotFoundException {
        String sql = "SELECT ROOM_ID, ROOM_NAME FROM CHAT_ROOM WHERE ROOM_ID = " + roomId;
        List<Map<String, Object>> rows = db.select(sql);
        if (rows.isEmpty()) throw new ChatRoomNotFoundException(String.valueOf(roomId));

        Map<String, Object> r = rows.get(0);
        return new ChatRoom(((Number) r.get("ROOM_ID")).intValue(), (String) r.get("ROOM_NAME"));
    }
    
    
    /** 나의 정보 참조 */
    public User getUserInfo(String userId) {
        String sql = """
            SELECT USER_ID, NAME, NICKNAME, EMAIL, GENDER, BIRTHDAY, PROFILE_PHOTO, STATUS_MESSAGE
            FROM USERS_JAVA_PROJECT
            WHERE USER_ID = '%s'
        """.formatted(userId);

        List<Map<String, Object>> rows = db.select(sql);
        if (rows.isEmpty()) return null;

        Map<String, Object> r = rows.get(0);
        User u = new User();
        u.setUserId((String) r.get("USER_ID"));
        u.setName((String) r.get("NAME"));
        u.setNickname((String) r.get("NICKNAME"));
        u.setEmail((String) r.get("EMAIL"));
        u.setGender((String) r.get("GENDER"));
        u.setStatusMessage((String) r.get("STATUS_MESSAGE"));

        // 날짜 처리
        Object birthObj = r.get("BIRTHDAY");
        if (birthObj instanceof java.sql.Timestamp ts)
            u.setBirthday(new java.sql.Date(ts.getTime()));
        else if (birthObj instanceof java.sql.Date d)
            u.setBirthday(d);

        // 사진(BLOB)을 Base64 문자열로 변환
        Object blobObj = r.get("PROFILE_PHOTO");
        System.out.println("[CHATSERVICE] 프로필사진 raw object = " + r.get("PROFILE_PHOTO") 
        + " / class = " + (r.get("PROFILE_PHOTO") == null ? "null" : r.get("PROFILE_PHOTO").getClass()));

        
        if (blobObj instanceof byte[] bytes) {
            String base64 = Base64.getEncoder().encodeToString(bytes);
            u.setProfilePhotoBase64(base64);
        }
        
        System.out.println("[CHATSERVICE] PROFILE_PHOTO raw = " + r.get("PROFILE_PHOTO"));
        System.out.println("[CHATSERVICE] PROFILE_PHOTO class = " + 
            (r.get("PROFILE_PHOTO") == null ? "null" : r.get("PROFILE_PHOTO").getClass()));

        return u;
    }

    
//    public User getUserInfo(String userId) {
//        String sql = """
//            SELECT USER_ID, NAME, NICKNAME, EMAIL, GENDER, BIRTHDAY
//            FROM USERS_JAVA_PROJECT
//            WHERE USER_ID = '%s'
//        """.formatted(userId);
//
//        List<Map<String, Object>> rows = db.select(sql);
//        if (rows.isEmpty()) return null;
//
//        Map<String, Object> r = rows.get(0);
//        User u = new User();
//        u.setUserId((String) r.get("USER_ID"));
//        u.setName((String) r.get("NAME"));
//        u.setNickname((String) r.get("NICKNAME"));
//        u.setEmail((String) r.get("EMAIL"));
//        u.setGender((String) r.get("GENDER"));
//        Object birthObj = r.get("BIRTHDAY");
//        //타임스탬프를 DATE로 변환하는 과정
//        if (birthObj instanceof java.sql.Timestamp ts) {
//            u.setBirthday(new java.sql.Date(ts.getTime()));
//        } else if (birthObj instanceof java.sql.Date d) {
//            u.setBirthday(d);
//        }
//        return u;
//    }


    /** 전체 유저 조회 */
    public List<User> getAllUsers() {
        String sql = "SELECT USER_ID, NAME, NICKNAME, EMAIL FROM USERS_JAVA_PROJECT";
        List<Map<String, Object>> rows = db.select(sql);

        List<User> list = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            User u = new User();
            u.setUserId((String) r.get("USER_ID"));
            u.setName((String) r.get("NAME"));
            u.setNickname((String) r.get("NICKNAME"));
            u.setEmail((String) r.get("EMAIL"));
            list.add(u);
        }
        return list;
    }
    
    
    // 참여하고 있는 모든 채팅방
    public List<ChatRoom> getUserChatRooms(String userId) {
        String sql = """
            SELECT CR.ROOM_ID, CR.ROOM_NAME
            FROM CHAT_ROOM CR
            JOIN CHAT_ROOM_MEMBER CRM ON CR.ROOM_ID = CRM.ROOM_ID
            WHERE CRM.USER_ID = '%s'
        		AND CR.ROOM_TYPE = 0
            ORDER BY CR.ROOM_ID
        """.formatted(userId);

        List<Map<String, Object>> rows = db.select(sql);
        List<ChatRoom> result = new ArrayList<>();

        for (Map<String, Object> r : rows) {
            ChatRoom room = new ChatRoom(
                    ((Number) r.get("ROOM_ID")).intValue(),
                    (String) r.get("ROOM_NAME")
            );
            result.add(room);
        }

        return result;
    }
    

    public List<Map<String,Object>> getChatLogsByRoomName(String roomName) {
        // ROOM_ID
        String roomSql = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '" + roomName + "'";
        List<Map<String, Object>> roomRows = db.select(roomSql);
        if (roomRows.isEmpty()) return java.util.Collections.emptyList();
        int roomId = ((Number) roomRows.get(0).get("ROOM_ID")).intValue();

        String sql = """
            SELECT
                TO_CHAR(cl.SENT_AT, 'YYYY-MM-DD HH24:MI:SS') AS TS,
                cl.USER_ID,
                NVL(u.NICKNAME, '-') AS NICKNAME,
                cl.TYPE,
                cl.MESSAGE
            FROM CHAT_LOG cl
            LEFT JOIN USERS_JAVA_PROJECT u ON u.USER_ID = cl.USER_ID
            WHERE cl.ROOM_ID = %d
            ORDER BY cl.SENT_AT ASC
        """.formatted(roomId);

        List<Map<String, Object>> rows = db.select(sql);
        List<Map<String,Object>> result = new ArrayList<>();

        for (Map<String,Object> r : rows) {
            Map<String,Object> row = new HashMap<>(r);

            Object messageObj = r.get("MESSAGE");
            String messageText = "";

            try {
                if (messageObj instanceof java.sql.Clob clob) {
                    messageText = clob.getSubString(1, (int) clob.length());
                } else if (messageObj instanceof oracle.sql.NCLOB nclob) {
                    messageText = nclob.getSubString(1, (int) nclob.length());
                } else if (messageObj != null) {
                    messageText = messageObj.toString();
                }
            } catch (Exception e) {
                messageText = "(CLOB 읽기 실패: " + e.getMessage() + ")";
            }

            row.put("MESSAGE", messageText);
            result.add(row);
        }

        return result;
    }
    
    //메시지 삭제
    public boolean deleteChatLog(String roomName, String userId, String tsString, String message) {
        // ROOM_ID 찾기
        String roomSql = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '" + roomName + "'";
        List<Map<String, Object>> roomRows = db.select(roomSql);
        if (roomRows.isEmpty()) {
            System.out.println("[ChatService] 방 없음 → " + roomName);
            return false;
        }
        int roomId = ((Number) roomRows.get(0).get("ROOM_ID")).intValue();

        // NCLOB 메시지 비교는 = 불가 → DBMS_LOB.SUBSTR() 사용해야 함
        String delSql = """
                DELETE FROM CHAT_LOG
                 WHERE ROOM_ID = %d
                   AND USER_ID = '%s'
                   AND TO_CHAR(SENT_AT, 'YYYY-MM-DD HH24:MI:SS') = '%s'
                   AND DBMS_LOB.SUBSTR(MESSAGE, 4000, 1) = '%s'
            """.formatted(
                roomId,
                userId,
                tsString,
                message.replace("'", "''") // SQL 인젝션 방지
            );

        System.out.println("[DEBUG DELETE SQL] " + delSql);

        return db.executeUpdate(delSql);
    }
    
    //채팅방 삭제
 // service.ChatService

    public boolean deleteChatRoomDeep(String roomName) {
        // ROOM_ID 찾기
        String roomSql = "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '" + roomName + "'";
        List<Map<String, Object>> rows = db.select(roomSql);
        if (rows.isEmpty()) {
            System.out.println("[ChatService] 삭제 대상 방 없음: " + roomName);
            return false;
        }
        int roomId = ((Number) rows.get(0).get("ROOM_ID")).intValue();

        // 자식 테이블 먼저 삭제 (CHAT_LOG, CHAT_ROOM_MEMBER)
        String delLogSql    = "DELETE FROM CHAT_LOG WHERE ROOM_ID = " + roomId;
        String delMemberSql = "DELETE FROM CHAT_ROOM_MEMBER WHERE ROOM_ID = " + roomId;
        String delRoomSql   = "DELETE FROM CHAT_ROOM WHERE ROOM_ID = " + roomId;

        boolean ok1 = db.executeUpdate(delLogSql);
        boolean ok2 = db.executeUpdate(delMemberSql);
        boolean ok3 = db.executeUpdate(delRoomSql);

        System.out.println("[ChatService] deleteChatRoomDeep result → room=" + roomName +
                ", roomId=" + roomId + ", logs=" + ok1 + ", members=" + ok2 + ", room=" + ok3);

        return ok3; // 방 삭제 여부를 최종 성공 기준으로
    }
    
    //채팅 기록 불러오기
 // service.ChatService

    public List<ChatLog> getChatHistory(String roomName, int limit) {

        // roomName에 ' 들어가면 SQL 깨지니까 escape
        String safeRoomName = roomName.replace("'", "''");

        String sql = """
            SELECT l.USER_ID,
                   u.NICKNAME,
                   l.MESSAGE,
                   TO_CHAR(l.SENT_AT, 'YYYY-MM-DD HH24:MI:SS') AS TS,  -- 🔥 여기서 문자열로 변환
                   l.TYPE,
                   l.ATTACH_NAME,
                   l.ATTACH_MIME,
                   l.ATTACH_DATA
              FROM CHAT_LOG l
              JOIN CHAT_ROOM r ON l.ROOM_ID = r.ROOM_ID
              JOIN USERS_JAVA_PROJECT u ON l.USER_ID = u.USER_ID
             WHERE r.ROOM_NAME = '%s'
             ORDER BY l.SENT_AT ASC
             FETCH FIRST %d ROWS ONLY
        """.formatted(safeRoomName, limit);

        List<Map<String, Object>> rows = db.select(sql);
        List<ChatLog> result = new ArrayList<>();

        for (Map<String,Object> r : rows) {
            ChatLog log = new ChatLog();
            log.setRoomName(roomName);
            log.setUserId((String) r.get("USER_ID"));
            log.setNickname((String) r.get("NICKNAME"));

            // MESSAGE는 DatabaseUtil에서 NCLOB → String으로 이미 변환됨
            log.setMessage((String) r.get("MESSAGE"));

            // 🔥 oracle.sql.TIMESTAMP → String 으로 받아서 Timestamp로 다시 파싱
            String tsStr = (String) r.get("TS");   // TO_CHAR로 뽑았으니까 String
            if (tsStr != null && !tsStr.isBlank()) {
                // 형식: 2025-12-08 13:45:12  → Timestamp.valueOf() OK
                log.setTs(java.sql.Timestamp.valueOf(tsStr));
            } else {
                log.setTs(null);
            }

            // TYPE 컬럼 (일반텍스트/이모티콘/이미지/파일용)
            Object typeObj = r.get("TYPE");
            log.setType(typeObj == null ? 0 : ((Number) typeObj).intValue());

            // 첨부 파일 메타데이터
            log.setAttachName((String) r.get("ATTACH_NAME"));
            log.setAttachMime((String) r.get("ATTACH_MIME"));

            // ATTACH_DATA는 DatabaseUtil에서 BLOB → byte[] 로 이미 변환됨
            Object dataObj = r.get("ATTACH_DATA");
            if (dataObj instanceof byte[] bytes) {
                log.setAttachData(bytes);
            } else {
                log.setAttachData(null);
            }

            result.add(log);
        }
        return result;
    }


//    public List<ChatLog> getChatHistory(String roomName, int limit) {
//        // roomName -> ROOM_ID 변환이 필요하면 JOIN 또는 서브쿼리 사용
//        String sql = """
//            SELECT l.USER_ID,
//                   u.NICKNAME,
//                   l.MESSAGE,
//                   l.SENT_AT
//            FROM CHAT_LOG l
//            JOIN CHAT_ROOM r ON l.ROOM_ID = r.ROOM_ID
//            JOIN USERS_JAVA_PROJECT u ON l.USER_ID = u.USER_ID
//            WHERE r.ROOM_NAME = '%s'
//            ORDER BY l.SENT_AT ASC
//            FETCH FIRST %d ROWS ONLY
//        """.formatted(roomName, limit);
//
//        List<Map<String, Object>> rows = db.select(sql);
//        List<ChatLog> result = new ArrayList<>();
//
//        for (Map<String,Object> r : rows) {
//            ChatLog log = new ChatLog();
//            log.setRoomName(roomName);
//            log.setUserId((String) r.get("USER_ID"));
//            log.setNickname((String) r.get("NICKNAME"));
//            log.setMessage((String) r.get("MESSAGE"));
//            log.setTs((Timestamp) r.get("TS"));
//            result.add(log);
//        }
//        return result;
//    }
    
    public boolean existsUser(String name, String birthday, String email) {
        String sql = """
            SELECT 1
              FROM USERS_JAVA_PROJECT
             WHERE NAME = ?
               AND BIRTHDAY = ?
               AND EMAIL = ?
             FETCH FIRST 1 ROWS ONLY
        """;

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, birthday);
            ps.setString(3, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    /**
     * 인증번호 저장 (MERGE INTO)
     */
    public boolean saveEmailAuth(String email, String code) {

        String sql = """
            MERGE INTO EMAIL_AUTH e
            USING (SELECT ? AS EMAIL FROM dual) src
               ON (e.EMAIL = src.EMAIL)
             WHEN MATCHED THEN
                UPDATE SET CODE = ?, EXPIRE_AT = SYSTIMESTAMP + (10/1440)
             WHEN NOT MATCHED THEN
                INSERT (EMAIL, CODE, EXPIRE_AT)
                VALUES (?, ?, SYSTIMESTAMP + (10/1440))
        """;

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);   // src.EMAIL
            ps.setString(2, code);    // update set CODE
            ps.setString(3, email);   // insert EMAIL
            ps.setString(4, code);    // insert CODE

            int result = ps.executeUpdate();
            return result > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    //아이디 찾기	
    public String findUserId(String name, String birthday, String email) {

        List<Map<String, Object>> rows = db.select("""
            SELECT USER_ID 
              FROM USERS_JAVA_PROJECT
             WHERE NAME = '%s'
               AND BIRTHDAY = '%s'
               AND EMAIL = '%s'
        """.formatted(name, birthday, email));

        if (rows.isEmpty()) return null;

        return rows.get(0).get("USER_ID").toString();
    }
    
    
    
    public boolean existsUserForPw(String id, String name, String email) {

        List<Map<String, Object>> rows = db.select("""
            SELECT 1 FROM USERS_JAVA_PROJECT
             WHERE USER_ID = '%s'
               AND NAME = '%s'
               AND EMAIL = '%s'
        """.formatted(id, name, email));

        return !rows.isEmpty();
    }
    
    public boolean updatePassword(String userId, String newPw) {

        String sql = """
            UPDATE USERS_JAVA_PROJECT
               SET PASSWORD = '%s'
             WHERE USER_ID = '%s'
        """.formatted(newPw, userId);

        return db.executeUpdate(sql);
    }
    
    
//    public boolean addFriend(String myId, String friendId) {
//        // 이미 친구인지 확인
//        boolean exists = db.existsRow(
//                "FRIENDS",
//                List.of("USER_ID", "FRIEND_ID"),
//                List.of(myId, friendId)
//        );
//        if (exists) {
//            System.out.println("[ChatService] 이미 친구입니다: " + myId + " -> " + friendId);
//            return false;
//        }
//
//        // 자기 자신은 방지 (DB 제약도 있지만 한 번 더 방지)
//        if (myId.equals(friendId)) {
//            System.out.println("[ChatService] 자기 자신은 친구로 추가할 수 없습니다.");
//            return false;
//        }
//
//        return db.insertRow(
//                "FRIENDS",
//                List.of("USER_ID", "FRIEND_ID"),
//                List.of(myId, friendId)
//        );
//    }
    //친구 추가
    public boolean addFriend(String myId, String friendId) {

        // 0) 자기 자신 추가 금지
        if (myId.equals(friendId)) {
            System.out.println("[ChatService] 자기 자신은 친구로 추가할 수 없습니다.");
            return false;
        }

        // 1) 이미 A→B 관계가 있는지
        boolean existsAB = db.existsRow(
                "FRIENDS",
                List.of("USER_ID", "FRIEND_ID"),
                List.of(myId, friendId)
        );

        // 2) 이미 B→A 관계가 있는지
        boolean existsBA = db.existsRow(
                "FRIENDS",
                List.of("USER_ID", "FRIEND_ID"),
                List.of(friendId, myId)
        );

        if (existsAB && existsBA) {
            System.out.println("[ChatService] 이미 서로 친구 상태입니다.");
            return false;
        }

        // 3) A→B 삽입
        boolean insertAB = false;
        if (!existsAB) {
            insertAB = db.insertRow(
                    "FRIENDS",
                    List.of("USER_ID", "FRIEND_ID"),
                    List.of(myId, friendId)
            );
        }

        // 4) B→A 삽입
        boolean insertBA = false;
        if (!existsBA) {
            insertBA = db.insertRow(
                    "FRIENDS",
                    List.of("USER_ID", "FRIEND_ID"),
                    List.of(friendId, myId)
            );
        }

        return insertAB || insertBA;
    }


    /** myId 기준으로 친구 목록 조회 */
    public List<User> getFriends(String myId) {
        String sql = """
            SELECT u.USER_ID, u.NICKNAME, u.NAME, u.EMAIL, u.PROFILE_PHOTO
              FROM FRIENDS f
              JOIN USERS_JAVA_PROJECT u ON f.FRIEND_ID = u.USER_ID
             WHERE f.USER_ID = '%s'
             ORDER BY u.NICKNAME
        """.formatted(myId);

        List<Map<String,Object>> rows = db.select(sql);
        List<User> list = new ArrayList<>();

        for (Map<String,Object> r : rows) {
            User u = new User();
            u.setUserId((String) r.get("USER_ID"));
            u.setNickname((String) r.get("NICKNAME"));
            u.setName((String) r.get("NAME"));
            u.setEmail((String) r.get("EMAIL"));

            // BLOB -> byte[] -> Base64 (DatabaseUtil이 byte[]로 넘겨줌)
            Object blobObj = r.get("PROFILE_PHOTO");
            if (blobObj instanceof byte[] bytes) {
                String base64 = java.util.Base64.getEncoder().encodeToString(bytes);
                u.setProfilePhotoBase64(base64);
            }
            list.add(u);
        }
        return list;
    }
    
    
    //친구 목록 조회
    public List<Map<String, Object>> getFriendList(String myId) {

        String sql = """
            SELECT u.USER_ID,
                   u.NICKNAME,
                   u.STATUS_MESSAGE,
                   u.PROFILE_PHOTO
            FROM FRIENDS f
            JOIN USERS_JAVA_PROJECT u
              ON f.FRIEND_ID = u.USER_ID
            WHERE f.USER_ID = ?
            ORDER BY u.NICKNAME
        """;

        List<Map<String, Object>> rows = db.select(sql.replace("?", "'" + myId + "'"));

        List<Map<String, Object>> result = new ArrayList<>();

        for (Map<String, Object> row : rows) {

            Map<String, Object> map = new HashMap<>();

            String userId = (String) row.get("USER_ID");
            String nickname = (String) row.get("NICKNAME");
            String status = (String) row.get("STATUS_MESSAGE");

            byte[] photoBytes = (byte[]) row.get("PROFILE_PHOTO");
            String base64 = "";
            if (photoBytes != null)
                base64 = Base64.getEncoder().encodeToString(photoBytes);

            map.put("userId", userId);
            map.put("nickname", nickname);
            map.put("status", status == null ? "" : status);
            map.put("photo", base64);

            result.add(map);
        }

        return result;
    }
    
 // 1:1 채팅방이 이미 있는지 찾기
    public ChatRoom getPrivateChatRoom(String user1, String user2) {
        String sql = """
            SELECT r.ROOM_ID, r.ROOM_NAME
            FROM CHAT_ROOM r
            JOIN CHAT_ROOM_MEMBER m1 ON r.ROOM_ID = m1.ROOM_ID
            JOIN CHAT_ROOM_MEMBER m2 ON r.ROOM_ID = m2.ROOM_ID
            WHERE r.ROOM_TYPE = 1
              AND m1.USER_ID = '%s'
              AND m2.USER_ID = '%s'
        """.formatted(user1, user2);

        List<Map<String,Object>> rows = db.select(sql);
        if (rows.isEmpty()) return null;

        return new ChatRoom(
            ((Number)rows.get(0).get("ROOM_ID")).intValue(),
            (String)rows.get(0).get("ROOM_NAME")
        );
    }

    // 1:1 채팅방 생성 (중복이면 기존 반환)
    public ChatRoom createPrivateChat(String me, String friendId) {

        ChatRoom exist = getPrivateChatRoom(me, friendId);
        if (exist != null) return exist;

        String roomName = me + "_" + friendId + "_CHAT";

        db.insertRow(
            "CHAT_ROOM",
            List.of("ROOM_NAME","OWNER_ID","ROOM_TYPE"),
            List.of(roomName, me, 1)
        );

        int roomId = ((Number) db.selectOne(
            "SELECT ROOM_ID FROM CHAT_ROOM WHERE ROOM_NAME = '" + roomName + "'"
        ).get("ROOM_ID")).intValue();

        enterChatRoom(roomId, me);
        enterChatRoom(roomId, friendId);

        return new ChatRoom(roomId, roomName);
    }

 // ChatService.java 내부

    public List<Map<String,Object>> getPrivateChatRooms(String myId) {

        // 1) 내가 속한 채팅방 (1:1, 그룹)만 조회
        String sql = """
            SELECT 
                ROOM_ID,
                ROOM_NAME,
                ROOM_TYPE,
                OWNER_ID,
                CREATED_AT
            FROM CHAT_ROOM
            WHERE ROOM_TYPE IN (1, 2)   -- 1:1, 그룹 채팅만
              AND ROOM_ID IN (
                    SELECT ROOM_ID
                      FROM CHAT_ROOM_MEMBER
                     WHERE USER_ID = '%s'
              )
            ORDER BY ROOM_ID DESC
        """.formatted(myId);

        List<Map<String,Object>> rows = db.select(sql);
        List<Map<String,Object>> result = new ArrayList<>();

        for (Map<String,Object> r : rows) {

            Map<String,Object> map = new HashMap<>();

            int roomId   = ((Number) r.get("ROOM_ID")).intValue();
            int roomType = ((Number) r.get("ROOM_TYPE")).intValue();
            String roomName = (String) r.get("ROOM_NAME");

            map.put("roomId",   roomId);
            map.put("roomName", roomName);
            map.put("roomType", roomType);   // 🔥 클라이언트에 보낼 roomType

            // ==========================================================
            // 2) 대표 멤버 1명(사진/닉네임) - 목록에서 크게 보이는 정보
            // ==========================================================
            if (roomType == 1) {
                // 1:1 채팅 → 나 말고 "상대방 1명" 정보
                String repSql = """
                    SELECT u.USER_ID, u.NICKNAME, u.PROFILE_PHOTO
                    FROM CHAT_ROOM_MEMBER m
                    JOIN USERS_JAVA_PROJECT u ON u.USER_ID = m.USER_ID
                    WHERE m.ROOM_ID = %d AND m.USER_ID != '%s'
                    FETCH FIRST 1 ROWS ONLY
                """.formatted(roomId, myId);

                Map<String,Object> rep = db.selectOne(repSql);

                if (rep != null) {
                    map.put("friendId", rep.get("USER_ID"));
                    map.put("nickname", rep.get("NICKNAME"));

                    String base64 = "";
                    Object p = rep.get("PROFILE_PHOTO");
                    if (p instanceof byte[] bytes) {
                        base64 = java.util.Base64.getEncoder().encodeToString(bytes);
                    }
                    map.put("photo", base64);
                } else {
                    // 상대방이 없을 일은 거의 없지만, 혹시 모를 대비용
                    map.put("friendId", "");
                    map.put("nickname", roomName);
                    map.put("photo", "");
                }

            } else {
                // 그룹 채팅
                map.put("friendId", "");          // 그룹은 특정 한 사람과 1:1이 아님
                map.put("nickname", roomName);    // 방 이름 자체를 타이틀로 사용

                // 🔹 대표 이미지 1장 (그룹 썸네일 말고, 기본 대표 이미지용)
                String repSql = """
                    SELECT PROFILE_PHOTO
                    FROM USERS_JAVA_PROJECT
                    WHERE USER_ID = (
                        SELECT USER_ID
                          FROM CHAT_ROOM_MEMBER 
                         WHERE ROOM_ID = %d AND USER_ID != '%s'
                         FETCH FIRST 1 ROWS ONLY
                    )
                """.formatted(roomId, myId);

                Map<String,Object> rep = db.selectOne(repSql);

                String base64 = "";
                if (rep != null) {
                    Object p = rep.get("PROFILE_PHOTO");
                    if (p instanceof byte[] bytes) {
                        base64 = java.util.Base64.getEncoder().encodeToString(bytes);
                    }
                }
                map.put("photo", base64);
            }

            // ==========================================================
            // 3) 최근 메시지 / 시간
            // ==========================================================
            String lastTime = "-";
            String lastMsg  = "";

            String timeSql = """
                SELECT TO_CHAR(SENT_AT, 'HH24:MI') AS LAST_TIME
                  FROM CHAT_LOG
                 WHERE ROOM_ID = %d
                 ORDER BY SENT_AT DESC
                 FETCH FIRST 1 ROWS ONLY
            """.formatted(roomId);

            Map<String,Object> trow = db.selectOne(timeSql);
            if (trow != null && trow.get("LAST_TIME") != null) {
                lastTime = trow.get("LAST_TIME").toString();
            }

            String msgSql = """
                SELECT DBMS_LOB.SUBSTR(MESSAGE, 4000, 1) AS LAST_MSG
                  FROM CHAT_LOG
                 WHERE ROOM_ID = %d
                 ORDER BY SENT_AT DESC
                 FETCH FIRST 1 ROWS ONLY
            """.formatted(roomId);

            Map<String,Object> mrow = db.selectOne(msgSql);
            if (mrow != null && mrow.get("LAST_MSG") != null) {
                lastMsg = mrow.get("LAST_MSG").toString();
            }

            map.put("lastTime", lastTime);
            map.put("lastMsg",  lastMsg);

            // ==========================================================
            // 4) 모든 멤버 사진/닉네임 리스트 (그룹 썸네일용)
            // ==========================================================
            String memSql = """
                SELECT u.NICKNAME, u.PROFILE_PHOTO
                  FROM CHAT_ROOM_MEMBER m
                  JOIN USERS_JAVA_PROJECT u ON u.USER_ID = m.USER_ID
                 WHERE m.ROOM_ID = %d
                 ORDER BY u.NICKNAME
            """.formatted(roomId);

            List<Map<String,Object>> members = db.select(memSql);

            List<String> photos = new ArrayList<>();
            List<String> names  = new ArrayList<>();

            for (Map<String,Object> m : members) {
                names.add((String) m.get("NICKNAME"));

                Object p = m.get("PROFILE_PHOTO");
                if (p instanceof byte[] bytes) {
                    photos.add(java.util.Base64.getEncoder().encodeToString(bytes));
                } else {
                    photos.add("");
                }
            }

            map.put("memberPhotos", photos);      // 🔥 List<String> 그대로
            map.put("memberNicknames", names);    // 🔥 List<String> 그대로

            result.add(map);
        }

        return result;
    }


    
    
    // 내 1:1 채팅방 목록
 // ChatService 기존 getPrivateChatRooms(String myId) 메서드를 아래처럼 수정
//    public List<Map<String,Object>> getPrivateChatRooms(String myId) {
//
//        // 1) 내가 속한 모든 방 ID + 방 기본 정보만 가져옴 (중복 절대 없음)
//        String sql = """
//            SELECT 
//                ROOM_ID,
//                ROOM_NAME,
//                ROOM_TYPE,
//                OWNER_ID,
//                CREATED_AT
//            FROM CHAT_ROOM
//            WHERE ROOM_ID IN (
//                SELECT ROOM_ID FROM CHAT_ROOM_MEMBER WHERE USER_ID = '%s'
//            )
//            ORDER BY ROOM_ID DESC
//        """.formatted(myId);
//
//        List<Map<String,Object>> rows = db.select(sql);
//        List<Map<String,Object>> result = new ArrayList<>();
//
//        for (Map<String,Object> r : rows) {
//
//            Map<String,Object> map = new HashMap<>();
//
//            int roomId = ((Number) r.get("ROOMID")).intValue();
//            int roomType = ((Number) r.get("ROOMTYPE")).intValue();
//            String roomName = (String) r.get("ROOMNAME");
//
//            map.put("roomId", roomId);
//            map.put("roomName", roomName);
//
//            // ==========================================================
//            // 2) 대표 멤버 1명 가져오기 (UI 표시용)
//            // ==========================================================
//            if (roomType == 1) {
//                // 1:1 채팅 → 상대방 1명을 가져오면 됨
//                String repSql = """
//                    SELECT u.USER_ID, u.NICKNAME, u.PROFILE_PHOTO
//                    FROM CHAT_ROOM_MEMBER m
//                    JOIN USERS_JAVA_PROJECT u ON u.USER_ID = m.USER_ID
//                    WHERE m.ROOM_ID = %d AND m.USER_ID != '%s'
//                    FETCH FIRST 1 ROWS ONLY
//                """.formatted(roomId, myId);
//
//                Map<String,Object> rep = db.selectOne(repSql);
//
//                if (rep != null) {
//                    map.put("friendId", rep.get("USER_ID"));
//                    map.put("nickname", rep.get("NICKNAME"));
//
//                    String base64 = "";
//                    Object p = rep.get("PROFILE_PHOTO");
//                    if (p instanceof byte[] bytes)
//                        base64 = Base64.getEncoder().encodeToString(bytes);
//
//                    map.put("photo", base64);
//                }
//
//            } else {
//                // 그룹 채팅은 방 이름을 그대로 사용
//                map.put("friendId", "");
//                map.put("nickname", roomName);
//
//                // 대표 사진은 멤버 리스트에서 첫 1명을 사용
//                String repSql = """
//                    SELECT PROFILE_PHOTO
//                    FROM USERS_JAVA_PROJECT
//                    WHERE USER_ID = (
//                        SELECT USER_ID FROM CHAT_ROOM_MEMBER 
//                        WHERE ROOM_ID = %d AND USER_ID != '%s'
//                        FETCH FIRST 1 ROWS ONLY
//                    )
//                """.formatted(roomId, myId);
//
//                Map<String,Object> rep = db.selectOne(repSql);
//
//                String base64 = "";
//                if (rep != null) {
//                    Object p = rep.get("PROFILE_PHOTO");
//                    if (p instanceof byte[] bytes)
//                        base64 = Base64.getEncoder().encodeToString(bytes);
//                }
//
//                map.put("photo", base64);
//            }
//
//            // ==========================================================
//            // 3) 마지막 메시지 기록
//            // ==========================================================
//            String lastTimeSql = """
//                SELECT TO_CHAR(SENT_AT,'HH24:MI') AS TM
//                FROM CHAT_LOG
//                WHERE ROOM_ID = %d
//                ORDER BY SENT_AT DESC FETCH FIRST 1 ROWS ONLY
//            """.formatted(roomId);
//
//            Map<String,Object> tm = db.selectOne(lastTimeSql);
//            map.put("lastTime", tm == null ? "-" : tm.get("TM"));
//
//            String lastMsgSql = """
//                SELECT DBMS_LOB.SUBSTR(MESSAGE,4000,1) AS MSG
//                FROM CHAT_LOG
//                WHERE ROOM_ID = %d
//                ORDER BY SENT_AT DESC FETCH FIRST 1 ROWS ONLY
//            """.formatted(roomId);
//
//            Map<String,Object> msg = db.selectOne(lastMsgSql);
//            map.put("lastMsg", msg == null ? "" : msg.get("MSG"));
//
//            // ==========================================================
//            // 4) 전체 멤버 목록 (UI 썸네일용)
//            // ==========================================================
//            String memberSql = """
//                SELECT u.NICKNAME, u.PROFILE_PHOTO
//                FROM CHAT_ROOM_MEMBER m
//                JOIN USERS_JAVA_PROJECT u ON u.USER_ID = m.USER_ID
//                WHERE m.ROOM_ID = %d
//                ORDER BY u.NICKNAME
//            """.formatted(roomId);
//
//            List<Map<String,Object>> members = db.select(memberSql);
//
//            List<String> photos = new ArrayList<>();
//            List<String> nicks = new ArrayList<>();
//
//            for (Map<String,Object> m : members) {
//                nicks.add((String)m.get("NICKNAME"));
//
//                Object p = m.get("PROFILE_PHOTO");
//                if (p instanceof byte[] bytes) {
//                    photos.add(Base64.getEncoder().encodeToString(bytes));
//                } else {
//                    photos.add("");
//                }
//            }
//
//            map.put("memberPhotos", photos);
//            map.put("memberNicknames", nicks);
//
//            result.add(map);
//        }
//
//        return result;
//    }


    
    public List<String> getPrivateChatRoomRows() {
    	List<String> rows = new ArrayList<>();

        String sql =
            "SELECT r.ROOM_NAME, r.CREATED_AT, " +
            "       (SELECT COUNT(*) FROM CHAT_ROOM_MEMBER m WHERE m.ROOM_ID = r.ROOM_ID) AS CNT " +
            "FROM CHAT_ROOM r " +
            "WHERE r.ROOM_TYPE != 0 " +
            "ORDER BY r.CREATED_AT DESC";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String roomName = rs.getString("ROOM_NAME");
                String createdAt = rs.getDate("CREATED_AT").toString();
                int cnt = rs.getInt("CNT");

                // row: roomName,createdAt,cnt
                rows.add(roomName + "," + createdAt + "," + cnt);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return rows;
    }
    
    
 // ChatService.java 안

    public List<User> adminGetAllUsers() {
        List<User> list = new ArrayList<>();

        String sql =
            "SELECT USER_ID, NAME, NICKNAME, EMAIL, GENDER, BIRTHDAY, PHONE, " +
            "       ADDRESS, ADDRESS_DETAIL, POSTNUMBER, STATUS_MESSAGE, PROFILE_PHOTO " +
            "FROM USERS_JAVA_PROJECT";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                User u = new User();
                u.setUserId(rs.getString("USER_ID"));
                u.setName(rs.getString("NAME"));
                u.setNickname(rs.getString("NICKNAME"));
                u.setEmail(rs.getString("EMAIL"));
                u.setGender(rs.getString("GENDER"));
                u.setBirthday(rs.getDate("BIRTHDAY"));
                u.setPhone(rs.getString("PHONE"));
                u.setAddress(rs.getString("ADDRESS"));
                u.setAddressDetail(rs.getString("ADDRESS_DETAIL"));
                u.setPostNumber(rs.getString("POSTNUMBER"));
                u.setStatusMessage(rs.getString("STATUS_MESSAGE"));

                // BLOB → Base64
                Blob blob = rs.getBlob("PROFILE_PHOTO");
                if (blob != null) {
                    byte[] bytes = blob.getBytes(1, (int) blob.length());
                    u.setProfilePhotoBase64(
                            java.util.Base64.getEncoder().encodeToString(bytes)
                    );
                }

                list.add(u);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    
//    public List<User> adminGetAllUsers() {
//    	List<User> list = new ArrayList<>();
//        String sql = "SELECT USER_ID, NICKNAME, GENDER, BIRTHDAY, PHONE, " +
//                     "ADDRESS, ADDRESS_DETAIL, POSTNUMBER, STATUS_MESSAGE, PROFILE_PHOTO " +
//                     "FROM USERS_JAVA_PROJECT";
//
//        try (Connection conn = DatabaseUtil.getConnection();
//             PreparedStatement ps = conn.prepareStatement(sql);
//             ResultSet rs = ps.executeQuery()) {
//
//            while (rs.next()) {
//                User u = new User();
//                u.setUserId(rs.getString("USER_ID"));
//                u.setNickname(rs.getString("NICKNAME"));
//                u.setGender(rs.getString("GENDER"));
//                u.setBirthday(rs.getDate("BIRTHDAY"));
//                u.setPhone(rs.getString("PHONE"));
//                u.setAddress(rs.getString("ADDRESS"));
//                u.setAddressDetail(rs.getString("ADDRESS_DETAIL"));
//                u.setPostNumber(rs.getString("POSTNUMBER"));
//                u.setStatusMessage(rs.getString("STATUS_MESSAGE"));
//
//                // blob → base64
//                Blob blob = rs.getBlob("PROFILE_PHOTO");
//                if (blob != null) {
//                    byte[] bytes = blob.getBytes(1, (int) blob.length());
//                    u.setProfilePhotoBase64(java.util.Base64.getEncoder().encodeToString(bytes));
//                }
//
//                list.add(u);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return list;
//    }

    
    public List<String> selectPrivateChatRooms() {

        List<String> list = new ArrayList<>();

        String sql = "SELECT ROOM_NAME, CREATED_AT, " +
                     "(SELECT COUNT(*) FROM CHAT_ROOM_MEMBER m WHERE m.ROOM_ID = r.ROOM_ID) AS CNT " +
                     "FROM CHAT_ROOM r WHERE ROOM_TYPE <> 0 ORDER BY CREATED_AT DESC";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(
                    rs.getString("ROOM_NAME")       + "," +
                    rs.getDate("CREATED_AT")        + "," +
                    rs.getInt("CNT")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    
//    public void adminAddUser(String msg) {
//        // userId|name|nickname|email|gender|birthday|phone|addr|detail|post|status|base64
//        String[] t = msg.split("\\|", -1);
//
//        String userId = t[0];
//
//        List<String> cols = List.of(
//                "USER_ID", "PASSWORD", "NAME", "NICKNAME", "EMAIL",
//                "GENDER", "BIRTHDAY", "PHONE",
//                "ADDRESS", "ADDRESS_DETAIL", "POSTNUMBER",
//                "STATUS_MESSAGE", "PROFILE_PHOTO"
//        );
//
//        List<Object> vals = List.of(
//                userId,
//                "1234", // 기본 비밀번호
//                t[1], t[2], t[3],
//                t[4],
//                Date.valueOf(t[5]),
//                t[6],
//                t[7], t[8], t[9],
//                t[10],
//                Base64.getDecoder().decode(t[11])
//        );
//
//        boolean ok = db.insertRow("USERS_JAVA_PROJECT", cols, vals);
//
//        sendToAdmin("ADMIN_ADD_USER_RESULT:" + ok);
//    }
//
//    public void adminUpdateUser(String msg) {
//        String[] t = msg.split("\\|", -1);
//
//        String userId = t[0];
//
//        String sql = """
//            UPDATE USERS_JAVA_PROJECT
//               SET NAME='%s',
//                   NICKNAME='%s',
//                   EMAIL='%s',
//                   GENDER='%s',
//                   BIRTHDAY=DATE '%s',
//                   PHONE='%s',
//                   ADDRESS='%s',
//                   ADDRESS_DETAIL='%s',
//                   POSTNUMBER='%s',
//                   STATUS_MESSAGE='%s'
//             WHERE USER_ID='%s'
//            """.formatted(
//            t[1], t[2], t[3], t[4], t[5],
//            t[6], t[7], t[8], t[9], t[10],
//            userId
//        );
//
//        boolean ok = db.executeUpdate(sql);
//
//        sendToAdmin("ADMIN_UPDATE_USER_RESULT:" + ok);
//    }
 // ChatService.java 내부

    public List<User> adminGetTrashUsers() {
        List<User> list = new ArrayList<>();

        String sql = "SELECT USER_ID, NAME, NICKNAME, EMAIL, GENDER, BIRTHDAY, " +
                     "PHONE, ADDRESS, ADDRESS_DETAIL, POSTNUMBER, STATUS_MESSAGE, PROFILE_PHOTO " +
                     "FROM USERS_JAVA_PROJECT_TRASH";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                User u = new User();
                u.setUserId(rs.getString("USER_ID"));
                u.setName(rs.getString("NAME"));
                u.setNickname(rs.getString("NICKNAME"));
                u.setEmail(rs.getString("EMAIL"));
                u.setGender(rs.getString("GENDER"));
                u.setBirthday(rs.getDate("BIRTHDAY"));
                u.setPhone(rs.getString("PHONE"));
                u.setAddress(rs.getString("ADDRESS"));
                u.setAddressDetail(rs.getString("ADDRESS_DETAIL"));
                u.setPostNumber(rs.getString("POSTNUMBER"));
                u.setStatusMessage(rs.getString("STATUS_MESSAGE"));

                Blob blob = rs.getBlob("PROFILE_PHOTO");
                if (blob != null) {
                    byte[] bytes = blob.getBytes(1, (int) blob.length());
                    u.setProfilePhotoBase64(
                        java.util.Base64.getEncoder().encodeToString(bytes)
                    );
                }

                list.add(u);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    /**
     * 기존 테이블 → 휴지통으로 이동
     */
    public boolean moveUserToTrash(String userId) {
        String insertSql =
            "INSERT INTO USERS_JAVA_PROJECT_TRASH (" +
            "USER_ID, PASSWORD, NICKNAME, EMAIL, NAME, GENDER, BIRTHDAY, " +
            "PHONE, ADDRESS, ADDRESS_DETAIL, POSTNUMBER, PROFILE_PHOTO, STATUS_MESSAGE" +
            ") SELECT USER_ID, PASSWORD, NICKNAME, EMAIL, NAME, GENDER, BIRTHDAY, " +
            "PHONE, ADDRESS, ADDRESS_DETAIL, POSTNUMBER, PROFILE_PHOTO, STATUS_MESSAGE " +
            "FROM USERS_JAVA_PROJECT WHERE USER_ID = ?";

        String deleteSql =
            "DELETE FROM USERS_JAVA_PROJECT WHERE USER_ID = ?";

        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psInsert = conn.prepareStatement(insertSql);
                 PreparedStatement psDelete = conn.prepareStatement(deleteSql)) {

                psInsert.setString(1, userId);
                int inserted = psInsert.executeUpdate();

                if (inserted == 0) {
                    conn.rollback();
                    return false;
                }

                psDelete.setString(1, userId);
                int deleted = psDelete.executeUpdate();

                if (deleted == 0) {
                    conn.rollback();
                    return false;
                }

                conn.commit();
                return true;
            } catch (Exception ex) {
                conn.rollback();
                ex.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 휴지통 → 기존 테이블로 복원
     */
    public boolean restoreUserFromTrash(String userId) {
        String insertSql =
            "INSERT INTO USERS_JAVA_PROJECT (" +
            "USER_ID, PASSWORD, NICKNAME, EMAIL, NAME, GENDER, BIRTHDAY, " +
            "PHONE, ADDRESS, ADDRESS_DETAIL, POSTNUMBER, PROFILE_PHOTO, STATUS_MESSAGE" +
            ") SELECT USER_ID, PASSWORD, NICKNAME, EMAIL, NAME, GENDER, BIRTHDAY, " +
            "PHONE, ADDRESS, ADDRESS_DETAIL, POSTNUMBER, PROFILE_PHOTO, STATUS_MESSAGE " +
            "FROM USERS_JAVA_PROJECT_TRASH WHERE USER_ID = ?";

        String deleteSql =
            "DELETE FROM USERS_JAVA_PROJECT_TRASH WHERE USER_ID = ?";

        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psInsert = conn.prepareStatement(insertSql);
                 PreparedStatement psDelete = conn.prepareStatement(deleteSql)) {

                psInsert.setString(1, userId);
                int inserted = psInsert.executeUpdate();
                if (inserted == 0) {
                    conn.rollback();
                    return false;
                }

                psDelete.setString(1, userId);
                int deleted = psDelete.executeUpdate();
                if (deleted == 0) {
                    conn.rollback();
                    return false;
                }

                conn.commit();
                return true;
            } catch (Exception ex) {
                conn.rollback();
                ex.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 휴지통에서 특정 유저 영구 삭제
     */
    public boolean deleteUserPermanently(String userId) {
        String sql = "DELETE FROM USERS_JAVA_PROJECT_TRASH WHERE USER_ID = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, userId);
            int deleted = ps.executeUpdate();
            return deleted > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 휴지통 전체 삭제
     */
    public boolean deleteAllTrashUsers() {
        String sql = "DELETE FROM USERS_JAVA_PROJECT_TRASH";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
 // service.ChatService 내부, 적당한 위치에 추가
    public ChatRoom createGroupChat(String ownerId, List<String> memberIds, String roomName) {

        if (memberIds == null || memberIds.isEmpty()) {
            throw new IllegalArgumentException("그룹 채팅은 최소 1명 이상 선택해야 합니다.");
        }

        // owner + 친구들 중복 제거
        java.util.Set<String> allMembers = new java.util.LinkedHashSet<>();
        allMembers.add(ownerId);
        allMembers.addAll(memberIds);

        // ==============================================================
        // 🔥 방 이름 자동 생성: "닉네임1, 닉네임2, 닉네임3"
        // ==============================================================

        if (roomName == null || roomName.isBlank()) {

            List<String> nicknames = new ArrayList<>();

            for (String uid : allMembers) {
                String sqlNick =
                        "SELECT NICKNAME FROM USERS_JAVA_PROJECT WHERE USER_ID = '%s'"
                                .formatted(uid);

                Map<String, Object> nrow = db.selectOne(sqlNick);

                if (nrow != null && nrow.get("NICKNAME") != null) {
                    nicknames.add(nrow.get("NICKNAME").toString());
                } else {
                    nicknames.add(uid); // 닉네임 없으면 ID로 대체
                }
            }

            // "철수, 영희, 민수"
            roomName = String.join("/ ", nicknames);
        }

        // 🔒 Oracle에서 "" → NULL 취급됨, 방지
        if (roomName == null || roomName.isBlank()) {
            roomName = "그룹채팅";
        }

        // ==============================================================
        //  CHAT_ROOM INSERT (ROOM_TYPE = 2)
        // ==============================================================

        boolean ok = db.insertRow(
                "CHAT_ROOM",
                List.of("ROOM_NAME", "OWNER_ID", "ROOM_TYPE", "CREATED_AT"),
                List.of(roomName, ownerId, 2, new java.sql.Timestamp(System.currentTimeMillis()))
        );

        if (!ok) {
            throw new RuntimeException("그룹 채팅방 생성 실패");
        }

        // ==============================================================
        // 생성된 방 다시 조회
        // ==============================================================

        String safeRoomName = roomName.replace("'", "''");

        String sql = """
                SELECT ROOM_ID, ROOM_NAME, OWNER_ID, CREATED_AT
                  FROM CHAT_ROOM
                 WHERE ROOM_NAME = '%s'
                 ORDER BY ROOM_ID DESC
                 FETCH FIRST 1 ROWS ONLY
            """.formatted(safeRoomName);

        Map<String, Object> row = db.selectOne(sql);

        if (row == null) {
            throw new RuntimeException("그룹 채팅방 조회 실패");
        }

        int roomId = ((Number) row.get("ROOM_ID")).intValue();

        // ==============================================================
        //   멤버 등록
        // ==============================================================

        for (String uid : allMembers) {
            enterChatRoom(roomId, uid);
        }

        // ==============================================================
        //   ChatRoom 객체 생성 + Timestamp → Date 변환 처리
        // ==============================================================

        ChatRoom room = new ChatRoom(roomId, roomName);
        room.setOwnerId((String) row.get("OWNER_ID"));

        Object createdObj = row.get("CREATED_AT");
        java.sql.Date createdAt = null;

        if (createdObj instanceof java.sql.Timestamp ts) {
            createdAt = new java.sql.Date(ts.getTime());
        } else if (createdObj instanceof java.sql.Date d) {
            createdAt = d;
        }

        room.setCreatedAt(createdAt);

        System.out.println("[ChatService] 그룹 채팅 생성 완료 → roomId=" + roomId +
                ", name=" + roomName + ", members=" + allMembers);

        return room;
    }
 // service.ChatService 내부 적당한 위치에 추가

    /**
     * 귓속말 1:1 채팅방 생성/조회
     * 방 이름 패턴:
     *  myId_targetId_parentRoom_WHISPER
     *  또는
     *  targetId_myId_parentRoom_WHISPER
     */
    
    public ChatRoom createOrGetWhisperRoom(String myId, String targetId, String parentRoomName) {

        if (myId == null || targetId == null || parentRoomName == null) {
            throw new IllegalArgumentException("myId/targetId/parentRoomName는 null이면 안 됩니다.");
        }

        if (myId.equals(targetId)) {
            throw new IllegalArgumentException("자기 자신과의 귓속말은 만들 수 없습니다.");
        }

        String safeParent = parentRoomName.replace("'", "''");

        String name1 = myId + "_" + targetId + "_" + parentRoomName + "_WHISPER";
        String name2 = targetId + "_" + myId + "_" + parentRoomName + "_WHISPER";

        String safeName1 = name1.replace("'", "''");
        String safeName2 = name2.replace("'", "''");

        // ====================================================
        // 1) 기존 귓속말 방 조회 (ROOM_TYPE = 3)
        // ====================================================
        String sqlFind = """
            SELECT ROOM_ID, ROOM_NAME, OWNER_ID, CREATED_AT
              FROM CHAT_ROOM
             WHERE ROOM_TYPE = 3
               AND ROOM_NAME IN ('%s', '%s')
             ORDER BY ROOM_ID FETCH FIRST 1 ROWS ONLY
        """.formatted(safeName1, safeName2);

        Map<String, Object> existRow = db.selectOne(sqlFind);

        if (existRow != null) {

            int roomId = ((Number) existRow.get("ROOM_ID")).intValue();
            String roomName = (String) existRow.get("ROOM_NAME");

            // 멤버십 보정
            enterChatRoom(roomId, myId);
            enterChatRoom(roomId, targetId);

            ChatRoom room = new ChatRoom(roomId, roomName);
            room.setOwnerId((String) existRow.get("OWNER_ID"));

            Object tsObj = existRow.get("CREATED_AT");
            java.sql.Date createdAt = null;

            if (tsObj instanceof java.sql.Timestamp ts) {
                createdAt = new java.sql.Date(ts.getTime());
            } else if (tsObj instanceof java.sql.Date d) {
                createdAt = d;
            }

            room.setCreatedAt(createdAt);

            System.out.println("[ChatService] 기존 WHISPER 방 재사용 → roomId=" + roomId + ", name=" + roomName);
            return room;
        }

        // ====================================================
        // 2) 기존 방 없음 → 새로 WHISPER 방 생성 (ROOM_TYPE = 3)
        // ====================================================
        String roomName = name1; // 기본 생성 이름

        boolean ok = db.insertRow(
                "CHAT_ROOM",
                List.of("ROOM_NAME", "OWNER_ID", "ROOM_TYPE", "CREATED_AT"),
                List.of(roomName, myId, 3, new java.sql.Date(System.currentTimeMillis()))
        );

        if (!ok) throw new RuntimeException("WHISPER 방 생성 실패");

        // 생성된 방 재조회
        String sql = """
            SELECT ROOM_ID, ROOM_NAME, OWNER_ID, CREATED_AT
              FROM CHAT_ROOM
             WHERE ROOM_NAME = '%s'
             ORDER BY ROOM_ID DESC FETCH FIRST 1 ROWS ONLY
        """.formatted(roomName.replace("'", "''"));

        Map<String, Object> row = db.selectOne(sql);
        if (row == null) throw new RuntimeException("WHISPER 방 조회 실패");

        int roomId = ((Number) row.get("ROOM_ID")).intValue();

        // 멤버 등록
        enterChatRoom(roomId, myId);
        enterChatRoom(roomId, targetId);

        ChatRoom room = new ChatRoom(roomId, roomName);
        room.setOwnerId((String) row.get("OWNER_ID"));

        Object tsObj2 = row.get("CREATED_AT");
        java.sql.Date createdAt2 = null;

        if (tsObj2 instanceof java.sql.Timestamp ts) {
            createdAt2 = new java.sql.Date(ts.getTime());
        } else if (tsObj2 instanceof java.sql.Date d) {
            createdAt2 = d;
        }

        room.setCreatedAt(createdAt2);

        System.out.println("[ChatService] 새 WHISPER 방 생성 → roomId=" + roomId + ", name=" + roomName);
        return room;
    }

    
    
    //    public ChatRoom createOrGetWhisperRoom(String myId, String targetId, String parentRoomName) {
//
//        if (myId == null || targetId == null || parentRoomName == null) {
//            throw new IllegalArgumentException("myId/targetId/parentRoomName는 null이면 안 됩니다.");
//        }
//
//        if (myId.equals(targetId)) {
//            throw new IllegalArgumentException("자기 자신과의 귓속말은 만들 수 없습니다.");
//        }
//
//        // SQL Injection 방지 이스케이프
//        String safeParent = parentRoomName.replace("'", "''");
//
//        // 1) 두 방향 이름 생성
//        String name1 = myId + "_" + targetId + "_" + parentRoomName + "_WHISPER";
//        String name2 = targetId + "_" + myId + "_" + parentRoomName + "_WHISPER";
//
//        String safeName1 = name1.replace("'", "''");
//        String safeName2 = name2.replace("'", "''");
//
//        // ============================================
//        // 1) 기존 방 조회
//        // ============================================
//        String sqlFind = """
//            SELECT ROOM_ID, ROOM_NAME, OWNER_ID, CREATED_AT
//              FROM CHAT_ROOM
//             WHERE ROOM_TYPE = 1
//               AND ROOM_NAME IN ('%s', '%s')
//             ORDER BY ROOM_ID FETCH FIRST 1 ROWS ONLY
//        """.formatted(safeName1, safeName2);
//
//        Map<String, Object> existRow = db.selectOne(sqlFind);
//
//        if (existRow != null) {
//
//            int roomId = ((Number) existRow.get("ROOM_ID")).intValue();
//            String roomName = (String) existRow.get("ROOM_NAME");
//
//            // 멤버십 보정
//            enterChatRoom(roomId, myId);
//            enterChatRoom(roomId, targetId);
//
//            ChatRoom room = new ChatRoom(roomId, roomName);
//            room.setOwnerId((String) existRow.get("OWNER_ID"));
//
//            // === 날짜 변환 처리 (Timestamp → Date 변환) ===
//            Object tsObj = existRow.get("CREATED_AT");
//            Date createdAt = null;
//
//            if (tsObj instanceof Timestamp ts) {
//                createdAt = new java.sql.Date(ts.getTime());
//            } else if (tsObj instanceof java.sql.Date d) {
//                createdAt = d;
//            }
//
//            room.setCreatedAt(createdAt);
//
//            System.out.println("[ChatService] 기존 귓속말 방 재사용 → roomId=" + roomId + ", name=" + roomName);
//            return room;
//        }
//
//        // ============================================
//        // 2) 기존 방 없음 → 새로 생성
//        // ============================================
//        String roomName = name1; // 나_상대 순서로 생성
//
//        boolean ok = db.insertRow(
//                "CHAT_ROOM",
//                List.of("ROOM_NAME", "OWNER_ID", "ROOM_TYPE", "CREATED_AT"),
//                List.of(roomName, myId, 1, new java.sql.Date(System.currentTimeMillis()))
//        );
//
//        if (!ok) throw new RuntimeException("귓속말 방 생성 실패");
//
//        // 생성된 방 다시 조회
//        String sql = """
//            SELECT ROOM_ID, ROOM_NAME, OWNER_ID, CREATED_AT
//              FROM CHAT_ROOM
//             WHERE ROOM_NAME = '%s'
//             ORDER BY ROOM_ID DESC FETCH FIRST 1 ROWS ONLY
//        """.formatted(roomName.replace("'", "''"));
//
//        Map<String, Object> row = db.selectOne(sql);
//        if (row == null) throw new RuntimeException("귓속말 방 조회 실패");
//
//        int roomId = ((Number) row.get("ROOM_ID")).intValue();
//
//        enterChatRoom(roomId, myId);
//        enterChatRoom(roomId, targetId);
//
//        ChatRoom room = new ChatRoom(roomId, roomName);
//        room.setOwnerId((String) row.get("OWNER_ID"));
//
//        // === 날짜 변환 처리 (BUG FIX) ===
//        Object tsObj2 = row.get("CREATED_AT");
//        Date createdAt2 = null;
//
//        if (tsObj2 instanceof Timestamp ts) {
//            createdAt2 = new java.sql.Date(ts.getTime());
//        } else if (tsObj2 instanceof java.sql.Date d) {
//            createdAt2 = d;
//        }
//
//        room.setCreatedAt(createdAt2);
//
//        System.out.println("[ChatService] 새 귓속말 방 생성 → roomId=" + roomId + ", name=" + roomName);
//        return room;
//    }

    public List<Map<String, Object>> getEmoticonList() {
        String sql = """
            SELECT EMO_ID, NAME, IMAGE
              FROM CHAT_EMOTICON
             WHERE ENABLED = 1
             ORDER BY EMO_ID
        """;

        return db.select(sql); // IMAGE 는 byte[] 로 넘어옴 (DatabaseUtil이 BLOB 처리함)
    }
    
    public ChatLog saveEmoticonMessage(int roomId, String userId, int emoId) {

        // 이모티콘 BLOB 가져오기
        String sql = "SELECT NAME, IMAGE FROM CHAT_EMOTICON WHERE EMO_ID = " + emoId;
        Map<String,Object> row = db.selectOne(sql);
        if (row == null) throw new RuntimeException("이모티콘 없음: " + emoId);

        String emoName = (String) row.get("NAME");
        byte[] image   = (byte[]) row.get("IMAGE");

        String stub = "[이모티콘을 전송했습니다.]";

        boolean ok = db.insertRow(
            "CHAT_LOG",
            List.of("ROOM_ID","USER_ID","MESSAGE","TYPE","ATTACH_DATA","ATTACH_NAME","ATTACH_MIME"),
            List.of(roomId, userId, stub, 1, image, emoName, "image/png") // PNG 가정
        );

        if (!ok) throw new RuntimeException("이모티콘 로그 저장 실패");

        ChatLog log = new ChatLog();
        log.setRoomName(String.valueOf(roomId));
        log.setUserId(userId);
        log.setMessage(stub);
        log.setType(1);
        log.setAttachName(emoName);
        log.setAttachMime("image/png");
        log.setAttachData(image);

        return log;
    }
    
    public ChatLog saveBinaryMessage(
            int roomId,
            String userId,
            int contentType,     // 2=사진, 3=파일
            String fileName,
            String mimeType,
            byte[] data
    ) {
        String stub;
        if (contentType == 2) {
            stub = "[사진을 전송했습니다.]";
        } else if (contentType == 3) {
            stub = "[파일을 전송했습니다.]";
        } else {
            throw new IllegalArgumentException("contentType must be 2 or 3");
        }

        boolean ok = db.insertRow(
            "CHAT_LOG",
            List.of("ROOM_ID","USER_ID","MESSAGE","TYPE","ATTACH_DATA","ATTACH_NAME","ATTACH_MIME"),
            List.of(roomId, userId, stub, contentType, data, fileName, mimeType)
        );

        if (!ok) throw new RuntimeException("첨부 로그 저장 실패");

        ChatLog log = new ChatLog();
        log.setRoomName(String.valueOf(roomId));
        log.setUserId(userId);
        log.setMessage(stub);
        log.setType(contentType);
        log.setAttachName(fileName);
        log.setAttachMime(mimeType);
        log.setAttachData(data);

        return log;
    }
    
    










}
