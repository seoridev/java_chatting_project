// dto/request/whisper/WhisperChatCreateServerRequest.java
package dto.request.whisper;

import dto.request.DTO;
import dto.type.DtoType;

public class WhisperChatCreateServerRequest extends DTO {

    private final String myId;
    private final String targetId;
    private final String parentRoomName;

    // 서버에서 문자열 payload 파싱용
    public WhisperChatCreateServerRequest(String payload) {
        super(DtoType.WHISPER_CHAT_CREATE);
        String[] arr = payload.split("\\|", -1);
        this.myId = arr.length > 0 ? arr[0] : "";
        this.targetId = arr.length > 1 ? arr[1] : "";
        this.parentRoomName = arr.length > 2 ? arr[2] : "";
    }

    public String getMyId() {
        return myId;
    }

    public String getTargetId() {
        return targetId;
    }

    public String getParentRoomName() {
        return parentRoomName;
    }
}
