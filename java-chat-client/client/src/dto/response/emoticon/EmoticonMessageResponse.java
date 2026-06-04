// client: dto.response.emoticon.EmoticonMessageResponse
package dto.response.emoticon;

public class EmoticonMessageResponse {

    private final String roomName;
    private final String senderDisplay;
    private final int    emoId;
    private final String base64;

    // payload = "roomName|senderDisplay|emoId|base64"
    public EmoticonMessageResponse(String payload) {
        String[] arr = payload.split("\\|", 4);
        this.roomName      = arr.length > 0 ? arr[0] : "";
        this.senderDisplay = arr.length > 1 ? arr[1] : "";
        this.emoId         = arr.length > 2 ? Integer.parseInt(arr[2]) : -1;
        this.base64        = arr.length > 3 ? arr[3] : "";
    }

    public String getRoomName()      { return roomName; }
    public String getSenderDisplay() { return senderDisplay; }
    public int    getEmoId()         { return emoId; }
    public String getBase64()        { return base64; }
}
