package dto.request.friend;

import dto.request.DTO;
import dto.type.DtoType;

public class FriendAddRequest extends DTO {

    private String myId;
    private String friendId;

    public FriendAddRequest(String myId, String friendId) {
        super(DtoType.FRIEND_ADD);
        this.myId = myId;
        this.friendId = friendId;
    }

    @Override
    public String toString() {
        // FRIEND_ADD:myId,friendId
        return super.toString() + myId + "," + friendId;
    }

    public String getMyId() {
        return myId;
    }

    public String getFriendId() {
        return friendId;
    }
}