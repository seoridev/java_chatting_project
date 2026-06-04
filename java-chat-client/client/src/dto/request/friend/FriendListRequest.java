package dto.request.friend;


import dto.request.DTO;
import dto.type.DtoType;

public class FriendListRequest extends DTO {

    private final String myId;

    public FriendListRequest(String myId) {
        super(DtoType.FRIEND_LIST_REQUEST);
        this.myId = myId;
    }

    @Override
    public String toString() {
        // FRIEND_LIST_REQUEST:myId
        return super.toString() + myId;
    }
}
