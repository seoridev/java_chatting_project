package dto.response;

import domain.ChatRoom;
import dto.type.DtoType;

import java.util.List;
import java.util.StringJoiner;

/**
 * 특정 사용자가 속한 채팅방 목록 전송 DTO
 * 포맷 예시:
 * CHAT_ROOM_LIST:1,OPEN_CHAT|2,스터디방|3,테스트방
 */
public class ChatRoomListResponse extends DTO {

    private final List<ChatRoom> chatRooms;

    public ChatRoomListResponse(List<ChatRoom> chatRooms) {
        super(DtoType.CHAT_ROOM_LIST);
        this.chatRooms = chatRooms;
    }

    public List<ChatRoom> getChatRooms() {
        return chatRooms;
    }

    @Override
    public String toString() {
        // === 송신 문자열 ===
        // CHAT_ROOM_LIST:1,OPEN_CHAT|2,스터디방
        StringBuilder sb = new StringBuilder(super.toString());
        //sb.append(":");

        if (chatRooms == null || chatRooms.isEmpty()) {
            sb.append("empty");
        } else {
            StringJoiner joiner = new StringJoiner("|");
            for (ChatRoom room : chatRooms) {
                int id = room.getRoomId();
                String name = room.getRoomName();

                // null 안전 처리
                if (name == null) name = "(이름없음)";
                joiner.add(id + "," + name);
            }
            sb.append(joiner);
        }

        return sb.toString();
    }
}


//package dto.response;
//
//import domain.ChatRoom;
//import dto.type.DtoType;
//
//import java.util.List;
//import java.util.StringJoiner;
//
///**
// * 채팅방 목록 전송용 DTO
// * 서버 → 클라이언트로 "현재 존재하는 채팅방들" 정보를 보냄.
// */
//public class ChatRoomListResponse extends DTO {
//
//    private List<ChatRoom> chatRooms;
//
//    public ChatRoomListResponse(List<ChatRoom> chatRooms) {
//        super(DtoType.CHAT_ROOM_LIST);
//        this.chatRooms = chatRooms;
//    }
//
//    public List<ChatRoom> getChatRooms() {
//        return chatRooms;
//    }
//
//    @Override
//    public String toString() {
//        StringBuilder sb = new StringBuilder(super.toString());
//        sb.append(":");
//
//        if (chatRooms == null || chatRooms.isEmpty()) {
//            sb.append("empty");
//        } else {
//            StringJoiner joiner = new StringJoiner("|");
//            for (ChatRoom room : chatRooms) {
//                joiner.add(room.getRoomId() + "," + room.getRoomName());
//            }
//            sb.append(joiner);
//        }
//
//        return sb.toString();
//    }
//}
