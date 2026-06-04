package dto.response.admin;

/**
 * 관리자 → 사용자 차단 결과 수신 DTO (클라이언트용)
 * 예: "BLOCK_USER_RESULT:QWEQWE,true"
 */
public class BlockUserResponse {
    private final String userId;
    private final String action;
    private final boolean success;

    public BlockUserResponse(String message) {
        String[] split = message.split(",", 3);
        this.userId = split.length > 0 ? split[0] : "";
        this.action = split.length > 1 ? split[1] : "";
        this.success = split.length > 2 && Boolean.parseBoolean(split[2]);
    }

    public String getUserId() { 
    	return userId; 
    }
    public String getAction() { 
    	return action;
    	}
    public boolean isSuccess() { 
    	return success;
    }

    @Override
    public String toString() {
        return "BLOCK_USER_RESULT:" + userId + "," + action + "," + success;
    }
}
