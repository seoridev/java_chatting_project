package dto.response.admin;

import java.util.*;

public class AdminChatRoomListResponse {

    public static class Row {
        public final String roomName;
        public final String ownerId;
        public final String createdAt;
        public final int memberCount;

        public Row(String roomName, String ownerId, String createdAt, int memberCount) {
            this.roomName = roomName;
            this.ownerId = ownerId;
            this.createdAt = createdAt;
            this.memberCount = memberCount;
        }
    }

    private final List<Row> rows;

    public AdminChatRoomListResponse(String message) {
        // message 예: "CHAT_ROOM_LIST:방이름^방장^2025-11-12^3|..."
        String body = message.substring(message.indexOf(':') + 1);
        if (body.isEmpty()) {
            this.rows = Collections.emptyList();
            return;
        }
        String[] parts = body.split("\\|");
        List<Row> list = new ArrayList<>();
        for (String line : parts) {
            String[] cols = line.split("\\^");
            if (cols.length < 4) continue;
            list.add(new Row(cols[0], cols[1], cols[2], Integer.parseInt(cols[3])));
        }
        this.rows = list;
    }

    public List<Row> getRows() {
        return rows;
    }
}
