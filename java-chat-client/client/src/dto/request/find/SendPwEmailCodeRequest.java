package dto.request.find;



import dto.request.DTO;
import dto.type.DtoType;

public class SendPwEmailCodeRequest extends DTO{

    private final String id;
    private final String name;
    private final String email;

    public SendPwEmailCodeRequest(String id, String name, String email) {
    	super(DtoType.SEND_PW_EMAIL_CODE);
        this.id = id;
        this.name = name;
        this.email = email;
    }

    @Override
    public String toString() {
        return super.toString() + id + "," + name + "," + email;
    }
}
