package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

/**
 * 관리자 → 서버 : 특정 사용자 차단 / 차단 해제 요청 DTO
 * 예: BLOCK_USER:QWEQWE,BLOCK
 */
public class BlockUserRequest extends DTO {
    private final String userId;
    private final String action; // "BLOCK" or "UNBLOCK"


    // 직접 생성용 (클라이언트에서 전송 시)
    public BlockUserRequest(String userId, String action) {
        super(DtoType.BLOCK_USER);
        this.userId = userId;
        this.action = action == null ? "BLOCK" : action;
    }

    public String getUserId() {
        return userId;
    }

    public String getAction() {
        return action;
    }

    @Override
    public String toString() {
        return getType() + ":" + userId + "," + action;
    }
}
