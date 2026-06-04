package dto.request.find;

import dto.request.DTO;
import dto.type.DtoType;

public class UpdatePasswordRequest extends DTO{

    private final String userId;
    private final String newPassword;

    public UpdatePasswordRequest(String userId, String newPassword) {
    	super(DtoType.UPDATE_PASSWORD);
        this.userId = userId;
        this.newPassword = newPassword;
    }

    @Override
    public String toString() {
        return super.toString() + userId + "," + newPassword;
    }
}
