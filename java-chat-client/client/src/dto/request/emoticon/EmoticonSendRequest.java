package dto.request.emoticon;

import dto.request.DTO;
import dto.type.DtoType;

public class EmoticonSendRequest extends DTO {

    private final String roomName;
    private final String userId;
    private final int    emoId;

    public EmoticonSendRequest(String roomName, String userId, int emoId) {
        super(DtoType.SEND_EMOTICON);
        this.roomName = roomName;
        this.userId   = userId;
        this.emoId    = emoId;
    }

    public EmoticonSendRequest(String payload) {
        super(DtoType.SEND_EMOTICON);
        // payload = "roomName|userId|emoId"
        String[] arr = payload.split("\\|");
        this.roomName = arr.length > 0 ? arr[0] : "";
        this.userId   = arr.length > 1 ? arr[1] : "";
        this.emoId    = arr.length > 2 ? Integer.parseInt(arr[2]) : -1;
    }

    public String getRoomName() { return roomName; }
    public String getUserId()   { return userId; }
    public int    getEmoId()    { return emoId; }

    @Override
    public String toString() {
        return super.toString() + roomName + "|" + userId + "|" + emoId;
    }
}
