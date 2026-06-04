package dto.response;

import domain.ChatLog;
import dto.type.DtoType;

import java.util.ArrayList;
import java.util.List;

public class ChatHistoryResponse extends DTO {

    private String roomName;
    private List<ChatLog> logs = new ArrayList<>();

    public ChatHistoryResponse(String roomName, List<ChatLog> logs) {
        super(DtoType.CHAT_HISTORY);
        this.roomName = roomName;
        if (logs != null) this.logs = logs;
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace(",", "\\,")
                .replace(";", "\\;")
                .replace("|", "\\|");
    }

    @Override
    public String toString() {
        // CHAT_HISTORY:roomName|userId,nick,msg;userId2,nick2,msg2;...
        StringBuilder sb = new StringBuilder();
        sb.append(super.toString()); // "CHAT_HISTORY:"
        sb.append(escape(roomName)).append("|");

        for (int i = 0; i < logs.size(); i++) {
            ChatLog log = logs.get(i);
            sb.append(escape(log.getUserId())).append(",")
              .append(escape(log.getNickname())).append(",")
              .append(escape(log.getMessage()));

            if (i < logs.size() - 1) sb.append(";");
        }
        return sb.toString();
    }
}
