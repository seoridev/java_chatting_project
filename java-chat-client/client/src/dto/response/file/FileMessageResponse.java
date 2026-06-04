// client: dto.response.file.FileMessageResponse
package dto.response.file;

public class FileMessageResponse {

    private final String roomName;
    private final String senderDisplay;
    private final String fileName;
    private final String mimeType;
    private final int    size;
    private final String base64;

    // payload = "roomName|senderDisplay|fileName|mimeType|size|base64"
    public FileMessageResponse(String payload) {
        String[] arr = payload.split("\\|", 6);
        this.roomName      = arr.length > 0 ? arr[0] : "";
        this.senderDisplay = arr.length > 1 ? arr[1] : "";
        this.fileName      = arr.length > 2 ? arr[2] : "";
        this.mimeType      = arr.length > 3 ? arr[3] : "";
        this.size          = arr.length > 4 ? Integer.parseInt(arr[4]) : 0;
        this.base64        = arr.length > 5 ? arr[5] : "";
    }

    public String getRoomName()      { return roomName; }
    public String getSenderDisplay() { return senderDisplay; }
    public String getFileName()      { return fileName; }
    public String getMimeType()      { return mimeType; }
    public int    getSize()          { return size; }
    public String getBase64()        { return base64; }
}
