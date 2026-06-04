package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

/**
 * 관리자 → 서버
 * 특정 유저 상태 요청 DTO
 */
public class UserStatusRequest extends DTO {

    private String userId;

    public UserStatusRequest(String userId) {
        super(DtoType.REFRESH_USER_STATUS); // or 다른 타입
        this.userId = userId;
    }

    public String getUserId() {
        return userId;
    }

    @Override
    public String toString() {
        return getType() + ":" + userId;
    }
}
