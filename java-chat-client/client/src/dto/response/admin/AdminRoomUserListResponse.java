// package: dto.response.admin
package dto.response.admin;

import java.util.*;
import java.util.stream.Collectors;

public class AdminRoomUserListResponse {

    public static class Row {
        private final String userId;
        private final String nickname;
        private final String name;
        private final String email;

        public Row(String userId, String nickname, String name, String email) {
            this.userId = userId;
            this.nickname = nickname;
            this.name = name;
            this.email = email;
        }
        public String getUserId() { return userId; }
        public String getNickname() { return nickname; }
        public String getName() { return name; }
        public String getEmail() { return email; }

        public String serialize() {
            return String.join("^",
                    esc(userId), esc(nickname), esc(name), esc(email));
        }
        public static Row parse(String s) {
            String[] p = s.split("\\^", -1);
            return new Row(p[0], p[1], p[2], p[3]);
        }
        private static String esc(String v){ return v==null? "" : v.replace("^","\\^").replace("|","\\|").replace(";", "\\;"); }
    }

    private final String roomName;
    private final List<Row> rows;

    public AdminRoomUserListResponse(String roomName, List<Row> rows) {
        this.roomName = roomName;
        this.rows = rows;
    }
    public String getRoomName() { return roomName; }
    public List<Row> getRows() { return rows; }

    // 직렬화: ADMIN_ROOM_USER_LIST:방이름;row|row|row
    @Override public String toString() {
        String body = rows.stream().map(Row::serialize).collect(Collectors.joining("|"));
        return "ADMIN_ROOM_USER_LIST:" + esc(roomName) + ";" + body;
    }

    // 역직렬화
    public AdminRoomUserListResponse(String message) {
        // "ADMIN_ROOM_USER_LIST:방이름;row|row"
        String body = message.substring(message.indexOf(':') + 1);
        int semi = body.indexOf(';');
        this.roomName = semi < 0 ? "" : unesc(body.substring(0, semi));
        String listPart = semi < 0 ? "" : body.substring(semi + 1);
        if (listPart.isEmpty()) { this.rows = Collections.emptyList(); return; }

        String[] lines = listPart.split("\\|");
        List<Row> tmp = new ArrayList<>();
        for (String line : lines) if (!line.isEmpty()) tmp.add(Row.parse(line));
        this.rows = tmp;
    }

    private static String esc(String v){ return v==null? "" : v.replace("^","\\^").replace("|","\\|").replace(";", "\\;"); }
    private static String unesc(String v){ return v==null? "" : v.replace("\\;", ";").replace("\\|","|").replace("\\^","^"); }
}
