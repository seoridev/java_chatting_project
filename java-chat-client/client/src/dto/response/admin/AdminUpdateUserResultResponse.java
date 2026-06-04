package dto.response.admin;

import dto.response.DTO;
import dto.type.DtoType;

/**
 * 관리자: 사용자 수정 결과
 * 포맷: ADMIN_UPDATE_USER_RESULT:USER_ID|true|메시지
 */
public class AdminUpdateUserResultResponse extends DTO {

    private String userId;
    private boolean success;
    private String message;

    // 서버용
    public AdminUpdateUserResultResponse(String userId, boolean success, String message) {
        super(DtoType.ADMIN_UPDATE_USER_RESULT);
        this.userId = userId;
        this.success = success;
        this.message = message;
    }

    // 클라이언트용 파싱
    public AdminUpdateUserResultResponse(String payload) {
        super(DtoType.ADMIN_UPDATE_USER_RESULT);

        // prefix 제거
        if (payload.startsWith("ADMIN_UPDATE_USER_RESULT:")) {
            payload = payload.substring("ADMIN_UPDATE_USER_RESULT:".length());
        }

        payload = payload.trim();

        // 서버는 콤마 기준으로 보냄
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
