package dto.response.admin;

import dto.response.DTO;
import dto.type.DtoType;

/**
 * 관리자: 사용자 추가 결과
 * 포맷: ADMIN_ADD_USER_RESULT:USER_ID|true|메시지
 */
public class AdminAddUserResultResponse extends DTO {

    private String userId;
    private boolean success;
    private String message;

    // 서버에서 사용할 생성자
    public AdminAddUserResultResponse(String userId, boolean success, String message) {
        super(DtoType.ADMIN_ADD_USER_RESULT);
        this.userId = userId;
        this.success = success;
        this.message = message;
    }

    // 클라이언트에서 파싱할 생성자
    public AdminAddUserResultResponse(String payload) {
        super(DtoType.ADMIN_ADD_USER_RESULT);

        // prefix 제거
        if (payload.startsWith("ADMIN_ADD_USER_RESULT:")) {
            payload = payload.substring("ADMIN_ADD_USER_RESULT:".length());
        }

        String[] parts = payload.split(",", 3);

        this.userId = parts.length > 0 ? parts[0].trim() : "";
        this.success = parts.length > 1 && Boolean.parseBoolean(parts[1].trim());
        this.message = parts.length > 2 ? parts[2].trim() : "";
    }

    @Override
    public String toString() {
        return super.toString()
                + (userId == null ? "" : userId) + "|"
                + success + "|"
                + (message == null ? "" : message);
    }

    public String getUserId() { return userId; }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}
