package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

public class GetPrivateChatRoomsRequest extends DTO {

    public GetPrivateChatRoomsRequest() {
        super(DtoType.GET_PRIVATE_CHAT_ROOMS);
    }

    @Override
    public String toString() {
        return super.toString(); // GET_PRIVATE_CHAT_ROOMS:
    }
}
