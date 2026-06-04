// dto/response/whisper/WhisperChatCreateResponse.java
package dto.response.whisper;

import dto.response.DTO;
import dto.type.DtoType;
import domain.ChatRoom;

public class WhisperChatCreateResponse extends DTO {

    private int roomId;
    private String roomName;

    public WhisperChatCreateResponse(ChatRoom room) {
        super(DtoType.WHISPER_CHAT_CREATE_RESULT);
        this.roomId = room.getRoomId();
        this.roomName = room.getRoomName();
    }

    public WhisperChatCreateResponse(String payload) {
        super(DtoType.WHISPER_CHAT_CREATE_RESULT);
        String[] arr = payload.split("\\|", -1);
        this.roomId = Integer.parseInt(arr[0]);
        this.roomName = arr.length > 1 ? arr[1] : "";
    }

    public int getRoomId() {
        return roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    @Override
    public String toString() {
        return super.toString() + roomId + "|" + roomName;
    }
}
