package dto.response.admin;

import java.util.*;
import java.util.stream.Collectors;

public class AdminChatRoomListResponse {

    // 내부 Row 구조 (1행)
    public static class Row {
        private final String roomName;
        private final String ownerId;
        private final String createdAt;
        private final int memberCount;

        public Row(String roomName, String ownerId, String createdAt, int memberCount) {
            this.roomName = roomName;
            this.ownerId = ownerId;
            this.createdAt = createdAt;
            this.memberCount = memberCount;
        }

        public String getRoomName() { return roomName; }
        public String getOwnerId() { return ownerId; }
        public String getCreatedAt() { return createdAt; }
        public int getMemberCount() { return memberCount; }

        /** 직렬화 (한 행) */
        public String serialize() {
            return String.join("^",
                    safe(roomName),
                    safe(ownerId),
                    safe(createdAt),
                    String.valueOf(memberCount));
        }

        private static String safe(String s) {
            return s == null ? "" : s.replace("^", "\\^").replace("|", "\\|");
        }

        /** 역직렬화 */
        public static Row parse(String line) {
            String[] parts = line.split("\\^");
            return new Row(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]));
        }
    }

    private final List<Row> rows;

    public AdminChatRoomListResponse(List<Row> rows) {
        this.rows = rows;
    }

    public List<Row> getRows() {
        return rows;
    }

    /** ✅ 전송 문자열로 변환 */
    @Override
    public String toString() {
        return "ADMIN_CHAT_ROOM_LIST:" +
                rows.stream().map(Row::serialize).collect(Collectors.joining("|"));
    }

    /** ✅ 문자열에서 역파싱 */
    public AdminChatRoomListResponse(String message) {
        this.rows = new ArrayList<>();
        if (!message.contains(":")) return;
        String body = message.substring(message.indexOf(':') + 1);
        if (body.isEmpty()) return;
        for (String line : body.split("\\|")) {
            if (!line.isEmpty()) rows.add(Row.parse(line));
        }
    }
}
