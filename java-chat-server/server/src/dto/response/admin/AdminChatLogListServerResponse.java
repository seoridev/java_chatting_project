// package: dto.response.admin (서버 전용)
package dto.response.admin;

import java.util.*;

public class AdminChatLogListServerResponse {
    public static class Row {
        public final String ts;
        public final String userId;
        public final String nickname;
        public final int type;
        public final String message;

        public Row(String ts, String userId, String nickname, int type, String message) {
            this.ts = ts; this.userId = userId; this.nickname = nickname; this.type = type; this.message = message;
        }
    }

    private final String roomName;
    private final List<Row> rows;

    public AdminChatLogListServerResponse(String roomName, List<Row> rows) {
        this.roomName = roomName;
        this.rows = rows;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("ADMIN_CHAT_LOG_LIST:");
        sb.append(escape(roomName));
        for (Row r : rows) {
            sb.append("|")
              .append(escape(r.ts)).append("^")
              .append(escape(r.userId)).append("^")
              .append(escape(r.nickname)).append("^")
              .append(r.type).append("^")
              .append(escape(r.message));
        }
        return sb.toString();
    }

    private static String escape(String s){
        if (s == null) return "";
        return s.replace("\\","\\\\")
                .replace("^","\\^")
                .replace("|","\\|")
                .replace(":","\\:")
                .replace("\n","\\n")
                .replace("\r","\\r");
    }
}
