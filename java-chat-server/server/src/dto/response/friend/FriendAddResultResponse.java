package dto.response.friend;

import dto.response.DTO;
import dto.type.DtoType;

public class FriendAddResultResponse extends DTO {

    private final boolean success;
    private final String friendId;
    private final String nickname;
    private final String status;
    private final String base64;

    public FriendAddResultResponse(
            boolean success,
            String friendId,
            String nickname,
            String status,
            String base64
    ) {
        super(DtoType.FRIEND_ADD_RESULT);
        this.success = success;
        this.friendId = friendId;
        this.nickname = nickname;
        this.status = status;
        this.base64 = base64;
    }

    @Override
    public String toString() {
        return super.toString()
                + success + ","
                + friendId + ","
                + nickname + ","
                + (status == null ? "" : status) + ","
                + (base64 == null ? "" : base64);
    }
}
