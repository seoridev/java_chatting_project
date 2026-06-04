// dto.request.admin.AdminMoveUserToTrashRequest
package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

public class AdminMoveUserToTrashRequest extends DTO {

    private String userId;

    public AdminMoveUserToTrashRequest(String userId) {
        super(DtoType.ADMIN_MOVE_USER_TO_TRASH);
        this.userId = userId;
    }

    public String getUserId() { return userId; }

    @Override
    public String toString() {
        return super.toString() + (userId == null ? "" : userId);
    }
}
