package dto.request;

import dto.type.DtoType;

public class EnterChatRequest extends DTO {

    String chatRoomName;
    String userId;

    public EnterChatRequest(String chatRoomName, String userId) {
        super(DtoType.ENTER_CHAT);
        this.chatRoomName = chatRoomName;
        this.userId = userId;
    }

    public String getChatRoomName() {
        return chatRoomName;
    }

    public String getUserId() {
        return userId;
    }

    @Override
    public String toString() {
        // 안전하게 | 로 구분자 설정
        return super.toString() + chatRoomName + "|" + userId;
    }
}
