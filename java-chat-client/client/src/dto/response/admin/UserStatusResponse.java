package dto.response.admin;

public class UserStatusResponse {

    private String userId;
    private String status;
    private String loginTime;
    private String ipAddress;
    private String blockStatus;

    public UserStatusResponse() {}

    public UserStatusResponse(String userId, String status, String loginTime, String ipAddress, String blockStatus) {
        this.userId = userId;
        this.status = status;
        this.loginTime = loginTime;
        this.ipAddress = ipAddress;
        this.blockStatus = blockStatus;
    }

    public String getUserId() { return userId; }
    public String getStatus() { return status; }
    public String getLoginTime() { return loginTime; }
    public String getIpAddress() { return ipAddress; }
    public String getBlockStatus() { return blockStatus; }

    public static UserStatusResponse fromString(String s) {
        String[] t = s.split(",", 5);
        if (t.length < 5) return null;
        return new UserStatusResponse(t[0], t[1], t[2], t[3], t[4]);
    }
}
