package dto.request.privatechat;

import dto.request.DTO;
import dto.type.DtoType;

/**
 * FriendProfile에서 1:1 채팅 버튼 누를 때 보내는 요청
 * 형식: PRIVATE_CHAT_CREATE:myId,friendId
 */
public class PrivateChatCreateRequest extends DTO {

    private final String myId;
    private final String friendId;

    public PrivateChatCreateRequest(String myId, String friendId) {
        super(DtoType.PRIVATE_CHAT_CREATE);
        this.myId = myId;
        this.friendId = friendId;
    }

    @Override
    public String toString() {
        return super.toString() + myId + "," + friendId;
    }
}
