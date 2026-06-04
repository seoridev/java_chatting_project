package dto.request;

import dto.type.DtoType;

public class LoginRequest extends DTO {

    String id;

    String password;

    public LoginRequest(String id, String password) {
        super(DtoType.LOGIN);

        this.id = id;
        this.password = password;
    }

    @Override
    public String toString() {
        return super.toString() + id + "," + password;
    }
}
