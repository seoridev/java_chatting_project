package dto.request.find;

import dto.request.DTO;
import dto.type.DtoType;

public class VerifyEmailCodeRequest extends DTO {

    private String email;
    private String code;

    public VerifyEmailCodeRequest(String email, String code) {
        super(DtoType.VERIFY_EMAIL_CODE);
        this.email = email;
        this.code = code;
    }

    @Override
    public String toString() {
        return super.toString() + email + "," + code;
    }
}
