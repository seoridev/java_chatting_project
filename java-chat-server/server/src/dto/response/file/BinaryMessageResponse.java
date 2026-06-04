package dto.response.file;

import dto.response.DTO;
import dto.type.DtoType;

public class BinaryMessageResponse extends DTO {

    private final int    contentType; // 2 사진 / 3 파일
    private final String roomName;
    private final String userDisplayName;
    private final String fileName;
    private final String mimeType;
    private final String base64;

    public BinaryMessageResponse(
            int contentType,
            String roomName,
            String userDisplayName,
            String fileName,
            String mimeType,
            String base64
    ) {
        super(contentType == 2 ? DtoType.SEND_IMAGE : DtoType.SEND_FILE);
        this.contentType     = contentType;
        this.roomName        = roomName;
        this.userDisplayName = userDisplayName;
        this.fileName        = fileName;
        this.mimeType        = mimeType;
        this.base64          = base64;
    }

    public BinaryMessageResponse(DtoType type, String payload) {
        super(type);
        // payload = "type|roomName|userDisplayName|fileName|mimeType|base64"
        String[] arr = payload.split("\\|", 6);
        this.contentType     = Integer.parseInt(arr[0]);
        this.roomName        = arr.length > 1 ? arr[1] : "";
        this.userDisplayName = arr.length > 2 ? arr[2] : "";
        this.fileName        = arr.length > 3 ? arr[3] : "";
        this.mimeType        = arr.length > 4 ? arr[4] : "";
        this.base64          = arr.length > 5 ? arr[5] : "";
    }

    public int    getContentType()     { return contentType; }
    public String getRoomName()        { return roomName; }
    public String getUserDisplayName() { return userDisplayName; }
    public String getFileName()        { return fileName; }
    public String getMimeType()        { return mimeType; }
    public String getBase64()          { return base64; }

    @Override
    public String toString() {
        String safeBase64 = base64 == null ? "" :
                base64.replace("\n", "").replace("\r", "");
        return super.toString()
                + contentType + "|"
                + roomName + "|"
                + userDisplayName + "|"
                + fileName + "|"
                + mimeType + "|"
                + safeBase64;
    }
}
