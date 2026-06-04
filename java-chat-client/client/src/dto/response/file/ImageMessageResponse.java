// client: dto.response.file.ImageMessageResponse
package dto.response.file;

public class ImageMessageResponse {

    private final String roomName;
    private final String senderDisplay;
    private final String fileName;
    private final String mimeType;
    private final String base64;

    // payload = "roomName|senderDisplay|fileName|mimeType|base64"
    public ImageMessageResponse(String payload) {
        String[] arr = payload.split("\\|", 5);
        this.roomName      = arr.length > 0 ? arr[0] : "";
        this.senderDisplay = arr.length > 1 ? arr[1] : "";
        this.fileName      = arr.length > 2 ? arr[2] : "";
        this.mimeType      = arr.length > 3 ? arr[3] : "";
        this.base64        = arr.length > 4 ? arr[4] : "";
    }

    public String getRoomName()      { return roomName; }
    public String getSenderDisplay() { return senderDisplay; }
    public String getFileName()      { return fileName; }
    public String getMimeType()      { return mimeType; }
    public String getBase64()        { return base64; }
}
