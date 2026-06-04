package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

public class GetAllChatRoomsRequest extends DTO {

    public GetAllChatRoomsRequest() {
        super(DtoType.GET_ALL_CHAT_ROOMS); 
    }

    @Override
    public String toString() {
        return super.toString(); // "GET_ALL_CHAT_ROOMS:" 형식으로 전송됨
    }
}
