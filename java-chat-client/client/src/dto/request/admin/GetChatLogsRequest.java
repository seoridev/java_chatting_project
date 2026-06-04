// package: dto.request.admin
package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

public class GetChatLogsRequest extends DTO {
    private final String roomName;

    public GetChatLogsRequest(String roomName) {
        super(DtoType.GET_CHAT_LOGS);
        this.roomName = roomName;
    }

    public GetChatLogsRequest(String message, boolean parseOnly) {
        super(DtoType.GET_CHAT_LOGS);
        this.roomName = message; // 단순 포맷: roomName만 전달
    }

    public String getRoomName() { return roomName; }

    @Override
    public String toString() {
        // 단순 포맷: GET_CHAT_LOGS:방이름
        return getType() + ":" + escape(roomName);
    }

    private static String escape(String s){
        if (s == null) return "";
        return s.replace("\\","\\\\").replace(":","\\:").replace("|","\\|").replace("^","\\^");
    }
}
