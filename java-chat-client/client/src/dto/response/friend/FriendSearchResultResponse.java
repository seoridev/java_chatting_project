package dto.response.friend;

public class FriendSearchResultResponse {

    private boolean found;
    private String errorType;   // SELF, NOT_FOUND, NONE
    private String userId;
    private String nickname;
    private String status;
    private String base64;

    public FriendSearchResultResponse(String raw) {

        // raw = "FRIEND_SEARCH_RESULT:true|id|nick|status|base64"
        String body = raw.substring(raw.indexOf(":") + 1);

        String[] parts = body.split("\\|");

        if (parts[0].equals("false")) {
            found = false;
            errorType = parts.length > 1 ? parts[1] : "NONE";
            return;
        }

        found = true;
        errorType = "NONE";

        userId = parts[1];
        nickname = parts[2];
        status = parts[3];
        base64 = parts.length > 4 ? parts[4] : "";
    }

    public boolean isFound() { return found; }
    public String getErrorType() { return errorType; }
    public String getUserId() { return userId; }
    public String getNickname() { return nickname; }
    public String getStatus() { return status; }
    public String getProfileBase64() { return base64; }
}
