package dto.response.friend;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class FriendListResponse {

    public static class Friend {
        public String userId;
        public String nickname;
        public String status;
        public String base64;
    }

    private final List<Friend> list = new ArrayList<>();

    public FriendListResponse(String raw) {
        // raw = "123|nick|status|img;456|nick2|status2|img2"
        if (raw == null || raw.isEmpty()) return;

        String[] items = raw.split(";");
        for (String item : items) {
            String[] arr = item.split("\\|", 4); // 필드는 4개

            Friend f = new Friend();
            f.userId = arr.length > 0 ? arr[0] : "";
            f.nickname = arr.length > 1 ? arr[1] : "";
            f.status = arr.length > 2 ? arr[2] : "";
            f.base64 = arr.length > 3 ? arr[3] : "";

            list.add(f);
        }
    }

    public List<Friend> getList() {
        return list;
    }
}
