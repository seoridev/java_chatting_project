// dto/response/group/GroupChatCreateResponse.java
package dto.response.group;

import dto.response.DTO;
import dto.type.DtoType;
import domain.ChatRoom;

public class GroupChatCreateResponse extends DTO {

    private int roomId;
    private String roomName;

    public GroupChatCreateResponse(ChatRoom room) {
        super(DtoType.GROUP_CHAT_CREATE_RESULT);
        this.roomId = room.getRoomId();
        this.roomName = room.getRoomName();
    }

    // 클라이언트에서 역파싱할 때 사용
    public GroupChatCreateResponse(String payload) {
        super(DtoType.GROUP_CHAT_CREATE_RESULT);
        String[] parts = payload.split("\\|", -1);
        this.roomId = Integer.parseInt(parts[0]);
        this.roomName = (parts.length > 1) ? parts[1] : "";
    }

    public int getRoomId() {
        return roomId;
    }
    public String getRoomName() {
        return roomName;
    }

    @Override
    public String toString() {
        return super.toString() +   // "GROUP_CHAT_CREATE_RESULT:"
                roomId + "|" + roomName;
    }
}
