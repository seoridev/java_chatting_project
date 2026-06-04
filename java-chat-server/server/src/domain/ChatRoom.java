package domain;

import java.sql.Date;

/**
 * CHAT_ROOM 테이블과 매핑되는 엔티티
 * DB 중심 구조로 설계되며, 메모리상 사용자 목록은 유지하지 않음.
 */
public class ChatRoom {

    private int roomId;          // ROOM_ID (PK)
    private String roomName;     // ROOM_NAME
    private String ownerId;      // OWNER_ID (FK → USERS_JAVA_PROJECT.USER_ID)
    private Date createdAt;      // CREATED_AT
    private Date updatedAt;      // UPDATED_AT
    private int maxUsers;        // MAX_USERS (옵션)

    // ===== 생성자 =====
    public ChatRoom() {}

    public ChatRoom(int roomId, String roomName) {
        this.roomId = roomId;
        this.roomName = roomName;
    }

    public ChatRoom(String roomName) {
        this.roomName = roomName;
    }

    // ===== Getter/Setter =====
    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getMaxUsers() {
        return maxUsers;
    }

    public void setMaxUsers(int maxUsers) {
        this.maxUsers = maxUsers;
    }

    // ===== toString =====
    @Override
    public String toString() {
        return "ChatRoom{" +
                "roomId=" + roomId +
                ", roomName='" + roomName + '\'' +
                ", ownerId='" + ownerId + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}


//package domain;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class ChatRoom {
//
//    String name; // 채팅방 이름
//
//    List<User> users;
//
//    public ChatRoom(String name) {
//        this.name = name;
//        this.users = new ArrayList<>();
//    }
//
//    public void addUser(User user) {
//        users.add(user);
//    }
//
//    public void removeUser(User user) {
//        try {
//            users.remove(user);
//        }
//        catch (Exception e) {
//            System.out.println("user = [" + user + "] is not exist in chat room = [" + name + "]" );
//            System.out.println(e.getMessage());
//        }
//
//    }
//
//    public String getName() {
//        return name;
//    }
//
//    public List<User> getUsers() {
//        return users;
//    }
//
//    public boolean ieExistUser() {
//        return users.size() != 0;
//    }
//}
