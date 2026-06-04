package dto.response.privatechat;

public class PrivateChatCreateResultResponse {

    private final int roomId;
    private final String roomName;

    public PrivateChatCreateResultResponse(String message) {
        String[] p = message.split(",", 2);
        this.roomId = Integer.parseInt(p[0]);
        this.roomName = p[1];
    }

    public int getRoomId() { return roomId; }
    public String getRoomName() { return roomName; }
}
