package dto.response;

import domain.ChatRoom;
import dto.type.DtoType;

/**
 * 새 채팅방 생성 응답 DTO
 * 서버 → 클라이언트 : 새로 만들어진 채팅방 정보를 전달
 */
public class CreateChatRoomResponse extends DTO {

    private int roomId;
    private String roomName;

    public CreateChatRoomResponse(ChatRoom chatRoom) {
        super(DtoType.CREATE_CHAT);
        this.roomId = chatRoom.getRoomId();
        this.roomName = chatRoom.getRoomName();
    }

    public int getRoomId() {
        return roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    @Override
    public String toString() {
        // 형식 예시: CREATE_CHAT:1,OPEN_CHAT
        return super.toString()  + roomId + "," + roomName;
    }
}
