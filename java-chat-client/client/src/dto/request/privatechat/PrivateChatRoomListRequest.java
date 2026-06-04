package dto.request.privatechat;

import dto.request.DTO;
import dto.type.DtoType;

/**
 * MainFrame에서 '채팅' 탭 눌렀을 때 내 1:1 방 목록 요청
 * 형식: PRIVATE_CHAT_ROOM_LIST_REQUEST:myId
 */
public class PrivateChatRoomListRequest extends DTO {

    private final String myId;

    public PrivateChatRoomListRequest(String myId) {
        super(DtoType.PRIVATE_CHAT_ROOM_LIST_REQUEST);
        this.myId = myId;
    }

    @Override
    public String toString() {
        return super.toString() + myId;
    }
}
