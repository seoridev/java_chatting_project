package dto.request.find;

import dto.request.DTO;
import dto.type.DtoType;

public class FindIdRequest extends DTO {

    private String name;
    private String birthday;
    private String email;

    public FindIdRequest(String name, String birthday, String email) {
        super(DtoType.FIND_ID);
        this.name = name;
        this.birthday = birthday;
        this.email = email;
    }

    @Override
    public String toString() {
        return super.toString() + name + "," + birthday + "," + email;
    }
}
