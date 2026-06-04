package dto.request.friend;

public class FriendAddRequest {

    private final String myId;
    private final String friendId;

    public FriendAddRequest(String raw) {
        // raw = "myId,friendId"
        String[] arr = raw.split(",", 2);
        this.myId = arr.length > 0 ? arr[0] : "";
        this.friendId = arr.length > 1 ? arr[1] : "";
    }

    public String getMyId() { return myId; }
    public String getFriendId() { return friendId; }
}
