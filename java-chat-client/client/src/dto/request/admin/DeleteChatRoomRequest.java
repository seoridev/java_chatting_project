package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

public class DeleteChatRoomRequest extends DTO {

    private final String roomName;

    public DeleteChatRoomRequest(String roomName) {
        super(DtoType.DELETE_CHAT_ROOM);
        this.roomName = roomName;
    }

    public String getRoomName() {
        return roomName;
    }

    @Override
    public String toString() {
        // DELETE_CHAT_ROOM:roomName
        return getType() + ":" + escape(roomName);
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("^", "\\^")
                .replace("|", "\\|")
                .replace(":", "\\:");
    }
}