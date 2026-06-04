package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

public class RefreshUserStatusRequest extends DTO {

    public RefreshUserStatusRequest() {
        super(DtoType.REFRESH_USER_STATUS);
    }

    @Override
    public String toString() {
        return getType() + ":REFRESH"; // 서버가 ":" 기준으로 split해서 구분 가능
    }
}
