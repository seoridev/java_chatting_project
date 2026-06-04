package dto.response.friend;

import dto.response.DTO;
import dto.type.DtoType;

import java.util.List;
import java.util.Map;

public class FriendListServerResponse extends DTO {

    private final List<Map<String, Object>> friends;

    public FriendListServerResponse(List<Map<String, Object>> friends) {
        super(DtoType.FRIEND_LIST_RESULT);
        this.friends = friends;
    }

    @Override
    public String toString() {

        StringBuilder sb = new StringBuilder();
        sb.append(super.toString()); // FRIEND_LIST_RESULT:

        // 친구가 없으면 빈 문자열로 끝냄
        if (friends.isEmpty()) {
            return sb.toString();
        }

        for (int i = 0; i < friends.size(); i++) {
            Map<String, Object> f = friends.get(i);

            String base64 = (String) f.get("photo");
            if (base64 != null) {
                base64 = base64.replace("\n", "").replace("\r", "");
            }

            sb.append(f.get("userId")).append("|")
              .append(f.get("nickname")).append("|")
              .append(f.get("status")).append("|")
              .append(base64 == null ? "" : base64);

            if (i < friends.size() - 1)
                sb.append(";"); // 다음 친구와의 구분자
        }

        return sb.toString();
    }
}
