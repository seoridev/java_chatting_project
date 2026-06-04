

package dto.request.find;

import dto.request.DTO;
import dto.type.DtoType;

public class SendEmailCodeRequest extends DTO{

    private final String name;
    private final String birthday;
    private final String email;

    public SendEmailCodeRequest(String name, String birthday, String email) {
    	super(DtoType.SEND_EMAIL_CODE);
        this.name = name;
        this.birthday = birthday;
        this.email = email;
    }

    @Override
    public String toString() {
        return super.toString() + name + "," + birthday + "," + email;
    }
}