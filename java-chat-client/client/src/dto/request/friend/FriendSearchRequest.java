// client 쪽
package dto.request.friend;

import dto.request.DTO;
import dto.type.DtoType;

public class FriendSearchRequest extends DTO {

    private String myId;
    private String targetId;

    public FriendSearchRequest(String myId, String targetId) {
        super(DtoType.FRIEND_SEARCH);
        this.myId = myId;
        this.targetId = targetId;
    }

    

    public String getMyId() {
        return myId;
    }

    public String getTargetId() {
        return targetId;
    }
    
    @Override
    public String toString() {
        // FRIEND_SEARCH:myId,targetId
        return super.toString() + myId + "," + targetId;
    }
}
