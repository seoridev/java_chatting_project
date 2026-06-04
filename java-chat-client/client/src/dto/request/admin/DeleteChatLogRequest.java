package dto.request.admin;

import dto.request.DTO;

public class DeleteChatLogRequest extends DTO {

    private final String roomName;
    private final String userId;
    private final String timestamp; // "YYYY-MM-DD HH24:MI:SS"
    private final String message;

    public DeleteChatLogRequest(String roomName, String userId, String timestamp, String message) {
        super(dto.type.DtoType.DELETE_CHAT_LOG);
        this.roomName = roomName;
        this.userId = userId;
        this.timestamp = timestamp;
        this.message = message;
    }

    public String getRoomName()  { return roomName; }
    public String getUserId()    { return userId; }
    public String getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        // DELETE_CHAT_LOG:roomName^userId^timestamp
        return getType() + ":" +
                escape(roomName) + "^" +
                escape(userId)   + "^" +
                escape(timestamp) + "^" +
                escape(message);
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\","\\\\")
                .replace("^","\\^")
                .replace("|","\\|")
                .replace(":","\\:");
    }
}