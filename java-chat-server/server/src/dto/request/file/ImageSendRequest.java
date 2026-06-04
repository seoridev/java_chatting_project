// dto.request.file.ImageSendRequest
package dto.request.file;

import dto.request.DTO;
import dto.type.DtoType;

public class ImageSendRequest extends DTO {

    private final String roomName;
    private final String userId;
    private final String fileName;
    private final String mimeType;
    private final String base64;

    public ImageSendRequest(String roomName, String userId,
                            String fileName, String mimeType,
                            String base64) {
        super(DtoType.SEND_IMAGE);
        this.roomName = roomName;
        this.userId   = userId;
        this.fileName = fileName;
        this.mimeType = mimeType;
        this.base64   = base64;
    }

    // 서버에서 문자열로 파싱할 때 쓰는 생성자
    // payload = "roomName|userId|fileName|mimeType|base64"
    public ImageSendRequest(String payload) {
        super(DtoType.SEND_IMAGE);
        String[] arr = payload.split("\\|", 5);
        this.roomName = arr.length > 0 ? arr[0] : "";
        this.userId   = arr.length > 1 ? arr[1] : "";
        this.fileName = arr.length > 2 ? arr[2] : "";
        this.mimeType = arr.length > 3 ? arr[3] : "";
        this.base64   = arr.length > 4 ? arr[4] : "";
    }

    public String getRoomName() { return roomName; }
    public String getUserId()   { return userId; }
    public String getFileName() { return fileName; }
    public String getMimeType() { return mimeType; }
    public String getBase64()   { return base64; }

    @Override
    public String toString() {
        String safeBase64 = base64 == null ? "" :
                base64.replace("\n","").replace("\r","");
        return super.toString()
                + roomName + "|"
                + userId   + "|"
                + fileName + "|"
                + mimeType + "|"
                + safeBase64;
    }
}
