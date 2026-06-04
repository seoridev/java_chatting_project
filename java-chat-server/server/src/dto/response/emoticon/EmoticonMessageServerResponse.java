// server: dto.response.emoticon.EmoticonMessageServerResponse
package dto.response.emoticon;

import dto.response.DTO;
import dto.type.DtoType;

public class EmoticonMessageServerResponse extends DTO {

    private final String roomName;
    private final String senderDisplay; // "닉네임(id)"
    private final int    emoId;
    private final String base64;        // 이모티콘 이미지

    public EmoticonMessageServerResponse(
            String roomName,
            String senderDisplay,
            int emoId,
            String base64
    ) {
        super(DtoType.SEND_EMOTICON);
        this.roomName       = roomName;
        this.senderDisplay  = senderDisplay;
        this.emoId          = emoId;
        this.base64         = base64;
    }

    @Override
    public String toString() {
        String safeBase64 = (base64 == null ? "" :
                base64.replace("\n","").replace("\r",""));
        return super.toString()
                + roomName + "|"
                + senderDisplay + "|"
                + emoId + "|"
                + safeBase64;
    }
}
