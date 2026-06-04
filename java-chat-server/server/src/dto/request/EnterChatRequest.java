package dto.request;

public class EnterChatRequest {

    String chatRoomName;
    String userId;

    public EnterChatRequest(String message) {

        // | 로 안전 파싱
        String[] value = message.split("\\|", 2);

        chatRoomName = value[0];
        userId = value[1];
    }

    public String getChatRoomName() {
        return chatRoomName;
    }

    public String getUserId() {
        return userId;
    }
}
