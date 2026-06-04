package dto.request.friend;


public class FriendListServerRequest {

    private final String myId;

    // raw = "myId"
    public FriendListServerRequest(String raw) {
        this.myId = raw.trim();
    }

    public String getMyId() {
        return myId;
    }
}