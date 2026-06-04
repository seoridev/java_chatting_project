package dto.response;

import domain.ChatLog;
import java.util.ArrayList;
import java.util.List;

public class ChatHistoryResponse {

    private String roomName;
    private List<ChatLog> logs = new ArrayList<>();

    // message = "룸명|userId,nick,msg;userId2,nick2,msg2"
    public ChatHistoryResponse(String message) {

        if (message == null || !message.contains("|")) {
            throw new IllegalArgumentException("Invalid CHAT_HISTORY body: " + message);
        }

        String[] parts = message.split("\\|", 2);
        this.roomName = unescape(parts[0]);

        if (parts.length > 1 && !parts[1].isEmpty()) {

            List<String> items = splitWithEscape(parts[1], ';');

            for (String item : items) {
                if (item.isBlank()) continue;

                List<String> cols = splitWithEscape(item, ',');

                if (cols.size() < 3) continue;

                ChatLog log = new ChatLog();
                
                log.setUserId(unescape(cols.get(0)));
                log.setNickname(unescape(cols.get(1)));
                log.setMessage(unescape(cols.get(2)));

                logs.add(log);
            }
        }
    }

    public String getRoomName() { return roomName; }
    public List<ChatLog> getLogs() { return logs; }

    private String unescape(String s) {
        return s.replace("\\|", "|")
                .replace("\\;", ";")
                .replace("\\,", ",")
                .replace("\\\\", "\\");
    }

    private List<String> splitWithEscape(String s, char delimiter) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escape = false;

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);

            if (escape) {
                current.append(c);
                escape = false;
            } else if (c == '\\') {
                escape = true;
            } else if (c == delimiter) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result;
    }
}


//package dto.response;
//
//import domain.ChatLog;
//import java.util.ArrayList;
//import java.util.List;
//
//public class ChatHistoryResponse {
//
//    private String roomName;
//    private List<ChatLog> logs = new ArrayList<>();
//
//    public ChatHistoryResponse(String raw) {
//
//        try {
//            int idx = raw.indexOf(":");
//            if (idx == -1) throw new IllegalArgumentException("Invalid CHAT_HISTORY: no colon");
//
//            String body = raw.substring(idx + 1);
//
//            // roomName | log1;log2;log3...
//            String[] parts = body.split("\\|", 2);
//
//            // roomName
//            roomName = unescape(parts[0]);
//
//            // 로그가 없는 경우
//            if (parts.length < 2 || parts[1].isBlank()) {
//                logs = new ArrayList<>();
//                return;
//            }
//
//            // logs parsing
//            String logPart = parts[1];
//
//            List<String> items = splitWithEscape(logPart, ';');
//
//            for (String item : items) {
//                if (item.isBlank()) continue;
//
//                List<String> cols = splitWithEscape(item, ',');
//
//                // 최소 3개 있어야 한다
//                String uid = cols.size() > 0 ? unescape(cols.get(0)) : "";
//                String nick = cols.size() > 1 ? unescape(cols.get(1)) : "";
//                String msg = cols.size() > 2 ? unescape(cols.get(2)) : "";
//                
//                ChatLog chatlog = new ChatLog();
//                chatlog.setUserId(uid);
//                chatlog.setNickname(nick);
//                chatlog.setMessage(msg);
//
//                logs.add(chatlog);
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            System.out.println("[ERROR] Invalid CHAT_HISTORY format: " + raw);
//
//            // 방어적으로 빈 값 세팅
//            roomName = "";
//            logs = new ArrayList<>();
//        }
//    }
//
//    public String getRoomName() { return roomName; }
//    public List<ChatLog> getLogs() { return logs; }
//
//    private String unescape(String s) {
//        return s.replace("\\|", "|")
//                .replace("\\;", ";")
//                .replace("\\,", ",")
//                .replace("\\\\", "\\");
//    }
//
//    private List<String> splitWithEscape(String s, char delimiter) {
//        List<String> result = new ArrayList<>();
//        StringBuilder current = new StringBuilder();
//        boolean escape = false;
//
//        for (int i = 0; i < s.length(); i++) {
//            char c = s.charAt(i);
//
//            if (escape) {
//                current.append(c);
//                escape = false;
//            } else if (c == '\\') {
//                escape = true;
//            } else if (c == delimiter) {
//                result.add(current.toString());
//                current.setLength(0);
//            } else {
//                current.append(c);
//            }
//        }
//
//        result.add(current.toString());
//        return result;
//    }
//}
