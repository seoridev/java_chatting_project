// dto.request.admin.AdminDeleteAllTrashRequest
package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

public class AdminDeleteAllTrashRequest extends DTO {

    public AdminDeleteAllTrashRequest() {
        super(DtoType.ADMIN_DELETE_ALL_TRASH);
    }

    @Override
    public String toString() {
        return super.toString(); // payload 없음
    }
}
