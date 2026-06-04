// dto.request.admin.AdminRestoreUserRequest
package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

public class AdminRestoreUserRequest extends DTO {

    private String userId;

    public AdminRestoreUserRequest(String userId) {
        super(DtoType.ADMIN_RESTORE_USER);
        this.userId = userId;
    }

    public String getUserId() { return userId; }

    @Override
    public String toString() {
        return super.toString() + (userId == null ? "" : userId);
    }
}
