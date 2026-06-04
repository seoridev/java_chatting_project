package dto.response.friend;

import dto.response.DTO;
import dto.type.DtoType;

public class FriendSearchResultResponse extends DTO {

    private final boolean success;
    private final String payload; // 단일 문자열로 결합됨

    public FriendSearchResultResponse(boolean success, String payload) {
        super(DtoType.FRIEND_SEARCH_RESULT);
        this.success = success;
        this.payload = payload;
    }

    @Override
    public String toString() {
        // 예: FRIEND_SEARCH_RESULT:true|id|nick|status|base64
        return super.toString() + (success ? "true" : "false") + "|" + payload;
    }
}
