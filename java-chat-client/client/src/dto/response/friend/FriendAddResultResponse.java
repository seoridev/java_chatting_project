package dto.response.friend;


public class FriendAddResultResponse {

    private final boolean success;
    private final String friendId;
    private final String nickname;
    private final String status;
    private final String base64;

    public FriendAddResultResponse(String raw) {

        // raw = "true,id,nick,status,base64EncodedString"

        String[] arr = raw.split(",", 5);

        this.success = Boolean.parseBoolean(arr[0]);
        this.friendId = arr.length > 1 ? arr[1] : "";
        this.nickname = arr.length > 2 ? arr[2] : "";
        this.status   = arr.length > 3 ? arr[3] : "";
        this.base64   = arr.length > 4 ? arr[4] : "";
    }

    public boolean isSuccess() { return success; }
    public String getFriendId() { return friendId; }
    public String getNickname() { return nickname; }
    public String getStatus() { return status; }
    public String getBase64() { return base64; }
}
