// dto.response.admin.AdminTrashActionResultResponse (클라이언트/서버 공용)
package dto.response.admin;

import dto.response.DTO;
import dto.type.DtoType;

/**
 * 포맷:
 *  ADMIN_TRASH_ACTION_RESULT:ACTION|USER_ID|true|메시지
 *  ACTION: MOVE_TO_TRASH / RESTORE / DELETE_ONE / DELETE_ALL
 *  USER_ID: DELETE_ALL 일 때는 빈 문자열
 */
public class AdminTrashActionResultResponse extends DTO {

    private String action;
    private String userId;
    private boolean success;
    private String message;

    // 서버용
    public AdminTrashActionResultResponse(String action, String userId, boolean success, String message) {
        super(DtoType.ADMIN_TRASH_ACTION_RESULT);
        this.action = action;
        this.userId = userId;
        this.success = success;
        this.message = message;
    }

    // 클라이언트용 파싱 생성자
    public AdminTrashActionResultResponse(String payload) {
        super(DtoType.ADMIN_TRASH_ACTION_RESULT);

        if (payload.startsWith("ADMIN_TRASH_ACTION_RESULT:")) {
            payload = payload.substring("ADMIN_TRASH_ACTION_RESULT:".length());
        }

        String[] parts = payload.split("\\|", 4);

        this.action = parts.length > 0 ? parts[0].trim() : "";
        this.userId = parts.length > 1 ? parts[1].trim() : "";
        this.success = parts.length > 2 && Boolean.parseBoolean(parts[2].trim());
        this.message = parts.length > 3 ? parts[3].trim() : "";
    }

    @Override
    public String toString() {
        return super.toString()
                + (action == null ? "" : action) + "|"
                + (userId == null ? "" : userId) + "|"
                + success + "|"
                + (message == null ? "" : message);
    }

    public String getAction() { return action; }
    public String getUserId() { return userId; }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}
