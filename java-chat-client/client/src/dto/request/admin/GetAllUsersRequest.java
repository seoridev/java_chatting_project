package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

public class GetAllUsersRequest extends DTO {

    public GetAllUsersRequest() {
        super(DtoType.GET_ALL_USERS);
    }

    @Override
    public String toString() {
        return super.toString(); // GET_ALL_USERS:
    }
}
