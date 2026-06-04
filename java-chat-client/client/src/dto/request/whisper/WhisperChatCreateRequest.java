// dto/request/whisper/WhisperChatCreateRequest.java
package dto.request.whisper;

import dto.request.DTO;
import dto.type.DtoType;

public class WhisperChatCreateRequest extends DTO {

    private final String myId;
    private final String targetId;
    private final String parentRoomName;  // 오픈채팅방 이름

    public WhisperChatCreateRequest(String myId, String targetId, String parentRoomName) {
        super(DtoType.WHISPER_CHAT_CREATE);
        this.myId = myId;
        this.targetId = targetId;
        this.parentRoomName = parentRoomName;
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

    @Override
    public String toString() {
        return super.toString() +    // "WHISPER_CHAT_CREATE:"
                myId + "|" +
                targetId + "|" +
                parentRoomName;
    }
}
