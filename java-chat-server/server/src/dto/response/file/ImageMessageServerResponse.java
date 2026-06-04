// server: dto.response.file.ImageMessageServerResponse
package dto.response.file;

import dto.response.DTO;
import dto.type.DtoType;

public class ImageMessageServerResponse extends DTO {

    private final String roomName;
    private final String senderDisplay;
    private final String fileName;
    private final String mimeType;
    private final String base64;

    public ImageMessageServerResponse(String roomName,
                                      String senderDisplay,
                                      String fileName,
                                      String mimeType,
                                      String base64) {
        super(DtoType.SEND_IMAGE);
        this.roomName      = roomName;
        this.senderDisplay = senderDisplay;
        this.fileName      = fileName;
        this.mimeType      = mimeType;
        this.base64        = base64;
    }

    @Override
    public String toString() {
        String safeBase64 = base64 == null ? "" :
                base64.replace("\n","").replace("\r","");
        return super.toString()
                + roomName      + "|"
                + senderDisplay + "|"
                + fileName      + "|"
                + mimeType      + "|"
                + safeBase64;
    }
}
