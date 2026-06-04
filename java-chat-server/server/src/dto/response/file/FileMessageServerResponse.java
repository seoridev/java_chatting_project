// server: dto.response.file.FileMessageServerResponse
package dto.response.file;

import dto.response.DTO;
import dto.type.DtoType;

public class FileMessageServerResponse extends DTO {

    private final String roomName;
    private final String senderDisplay;
    private final String fileName;
    private final String mimeType;
    private final String base64;
    private final int    size;

    public FileMessageServerResponse(String roomName,
                                     String senderDisplay,
                                     String fileName,
                                     String mimeType,
                                     String base64,
                                     int size) {
        super(DtoType.SEND_FILE);
        this.roomName      = roomName;
        this.senderDisplay = senderDisplay;
        this.fileName      = fileName;
        this.mimeType      = mimeType;
        this.base64        = base64;
        this.size          = size;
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
                + size          + "|"
                + safeBase64;
    }
}
