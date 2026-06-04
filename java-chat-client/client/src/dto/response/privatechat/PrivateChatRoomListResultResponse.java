package dto.response.privatechat;

import java.util.ArrayList;
import java.util.List;

/**
 * PRIVATE_CHAT_ROOM_LIST_RESULT 파싱
 *
 * 서버 패킷 구조:
 * roomId|roomName|roomType|friendId|nickname|base64|lastTime|lastMsg|photoA,photoB,...|nickA,nickB,...
 * 아이템 구분: ^
 */
public class PrivateChatRoomListResultResponse {

    public static class Row {
        public int roomId;
        public String roomName;
        public int roomType;              // 🔥 1: 1대1, 2: 그룹

        public String friendId;
        public String nickname;
        public String base64;
        public String lastTime;
        public String lastMsg;

        public List<String> memberPhotos;      // 여러 사진
        public List<String> memberNicknames;   // 여러 멤버 이름
    }

    private final List<Row> rows = new ArrayList<>();

    public PrivateChatRoomListResultResponse(String message) {

        if (message == null || message.isBlank()) return;

        // ^ 로 여러 방 나눔
        String[] items = message.split("\\^");

        for (String item : items) {

            if (item == null || item.isBlank()) continue;

            String[] f = item.split("\\|", -1); // -1 옵션은 빈 값도 포함

            // 최소 8필드는 있어야 함
            if (f.length < 8) continue;

            Row r = new Row();
            try {
                r.roomId   = Integer.parseInt(f[0]);
            } catch (Exception e) {
                continue; // roomId가 숫자 아니면 스킵
            }

            r.roomName = f[1];

            try {
                r.roomType = Integer.parseInt(f[2]);
            } catch (Exception e) {
                r.roomType = 1; // 혹시 모르니 기본값 1
            }

            r.friendId = f[3];
            r.nickname = f[4];
            r.base64   = f[5];
            r.lastTime = f[6];
            r.lastMsg  = f[7];

            // ---------- 멤버 사진 ----------
            r.memberPhotos = new ArrayList<>();
            if (f.length > 8 && !f[8].isBlank()) {
                String[] photoArr = f[8].split(",");
                for (String p : photoArr) {
                    r.memberPhotos.add(p);
                }
            }

            // ---------- 멤버 닉네임 ----------
            r.memberNicknames = new ArrayList<>();
            if (f.length > 9 && !f[9].isBlank()) {
                String[] nameArr = f[9].split(",");
                for (String n : nameArr) {
                    r.memberNicknames.add(n);
                }
            }

            rows.add(r);
        }
    }

    public List<Row> getRows() {
        return rows;
    }
}
