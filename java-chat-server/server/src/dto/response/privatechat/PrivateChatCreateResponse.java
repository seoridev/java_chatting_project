package dto.response.privatechat;

import domain.ChatRoom;
import dto.response.DTO;
import dto.type.DtoType;

/**
 * 서버 → 클라 : 1:1 채팅방 생성/기존방 반환 결과
 * 형식: PRIVATE_CHAT_CREATE_RESULT:roomId,roomName
 */
public class PrivateChatCreateResponse extends DTO {

    private final int roomId;
    private final String roomName;

    public PrivateChatCreateResponse(ChatRoom room) {
        super(DtoType.PRIVATE_CHAT_CREATE_RESULT);
        this.roomId = room.getRoomId();
        this.roomName = room.getRoomName();
    }

    @Override
    public String toString() {
        return super.toString() + roomId + "," + roomName;
    }
}
