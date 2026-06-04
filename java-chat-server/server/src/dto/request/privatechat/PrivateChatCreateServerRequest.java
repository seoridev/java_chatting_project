package dto.request.privatechat;

/**
 * PRIVATE_CHAT_CREATE:myId,friendId 파싱용
 */
public class PrivateChatCreateServerRequest {

    private final String myId;
    private final String friendId;

    public PrivateChatCreateServerRequest(String message) {
        String[] p = message.split(",", 2);
        this.myId = p[0];
        this.friendId = p[1];
    }

    public String getMyId() { return myId; }
    public String getFriendId() { return friendId; }
}
