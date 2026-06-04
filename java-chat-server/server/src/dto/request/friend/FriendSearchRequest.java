package dto.request.friend;

public class FriendSearchRequest {

    private final String myId;
    private final String targetId;

    public FriendSearchRequest(String raw) {
        // raw = "myId,targetId"
        String[] arr = raw.split(",", 2);
        this.myId = arr.length > 0 ? arr[0] : "";
        this.targetId = arr.length > 1 ? arr[1] : "";
    }

    public String getMyId() { return myId; }
    public String getTargetId() { return targetId; }
}