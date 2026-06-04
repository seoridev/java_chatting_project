//package dto.response;
//
//import domain.ChatRoom;
//import domain.User;
//import dto.type.DtoType;
//
//import java.util.List;
//import java.util.StringJoiner;
//
///**
// * 로그인 성공 후 초기 데이터(채팅방 목록 + 사용자 목록) 전달 DTO
// * 형식 예시:
// * LOGIN:1,OPEN_CHAT|2,스터디방+user01,홍길동|user02,이순신
// */
//public class InitDataResponse extends DTO {
//
//    private final List<ChatRoom> chatRooms;
//    private final List<User> users;
//
//    public InitDataResponse(List<ChatRoom> chatRooms, List<User> users) {
//        super(DtoType.LOGIN); // LOGIN 이후 초기화 전송
//        this.chatRooms = chatRooms;
//        this.users = users;
//    }
//
//    public List<ChatRoom> getChatRooms() {
//        return chatRooms;
//    }
//
//    public List<User> getUsers() {
//        return users;
//    }
//
//    @Override
//    public String toString() {
//        StringBuilder sb = new StringBuilder(super.toString());
//        sb.append(":");
//
//        // 1️⃣ 채팅방 목록 (roomId,roomName|...)
//        if (chatRooms == null || chatRooms.isEmpty()) {
//            sb.append("empty");
//        } else {
//            StringJoiner roomJoiner = new StringJoiner("|");
//            for (ChatRoom room : chatRooms) {
//                roomJoiner.add(room.getRoomId() + "," + room.getRoomName());
//            }
//            sb.append(roomJoiner);
//        }
//
//        // 2️⃣ 구분자 +
//        sb.append("+");
//
//        // 3️⃣ 유저 목록 (userId,userName|...)
//        if (users == null || users.isEmpty()) {
//            sb.append("empty");
//        } else {
//            StringJoiner userJoiner = new StringJoiner("|");
//            for (User user : users) {
//                userJoiner.add(user.getUserId() + "," + user.getName());
//            }
//            sb.append(userJoiner);
//        }
//
//        return sb.toString();
//    }
//}
