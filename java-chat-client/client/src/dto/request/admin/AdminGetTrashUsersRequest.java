// dto.request.admin.AdminGetTrashUsersRequest
package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

public class AdminGetTrashUsersRequest extends DTO {

    public AdminGetTrashUsersRequest() {
        super(DtoType.ADMIN_GET_TRASH_USERS);
    }

    @Override
    public String toString() {
        return super.toString(); // payload 없음
    }
}
