package dto.request.admin;

/**
 * 관리자 → 서버 : 사용자 차단/해제 요청을 표현하는 DTO
 * 예시 메시지:
 *   "QWEQWE,BLOCK"
 *   "ABC123,UNBLOCK"
 */
public class BlockUserRequest {

    private final String userId;
    private final String action; // "BLOCK" or "UNBLOCK"

    /**
     * 서버에서 수신된 메시지를 파싱하는 생성자
     * @param message 예: "USER123,BLOCK"
     */
    public BlockUserRequest(String message) {
        if (message == null || message.isEmpty()) {
            this.userId = "";
            this.action = "BLOCK";
            return;
        }

        String[] parts = message.split(",", 2);
        this.userId = parts.length > 0 ? parts[0].trim() : "";
        this.action = (parts.length > 1 ? parts[1].trim().toUpperCase() : "BLOCK");
    }

    public String getUserId() {
        return userId;
    }

    public String getAction() {
        return action;
    }

    public boolean isBlockAction() {
        return "BLOCK".equalsIgnoreCase(action);
    }

    public boolean isUnblockAction() {
        return "UNBLOCK".equalsIgnoreCase(action);
    }

    @Override
    public String toString() {
        return "BlockUserRequest{" +
                "userId='" + userId + '\'' +
                ", action='" + action + '\'' +
                '}';
    }
}
