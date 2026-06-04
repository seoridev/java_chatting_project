// dto.request.admin.AdminDeleteUserPermanentRequest
package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

public class AdminDeleteUserPermanentRequest extends DTO {

    private String userId;

    public AdminDeleteUserPermanentRequest(String userId) {
        super(DtoType.ADMIN_DELETE_USER_PERMANENT);
        this.userId = userId;
    }

    public String getUserId() { return userId; }

    @Override
    public String toString() {
        return super.toString() + (userId == null ? "" : userId);
    }
}
