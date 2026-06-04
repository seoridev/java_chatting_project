package dto.response.admin;

import java.util.*;

public class AdminChatLogListResponse {
    public static class Row {
        public final String ts, userId, nickname, message;
        public final int type;
        public Row(String ts, String userId, String nickname, int type, String message){
            this.ts=ts; this.userId=userId; this.nickname=nickname; this.type=type; this.message=message;
        }
    }

    private final String roomName;
    private final List<Row> rows;

    public AdminChatLogListResponse(String message){
        // "ADMIN_CHAT_LOG_LIST:" 이후 payload
        String payload = message;
        // split by '|' first item is roomName
        List<String> parts = splitTop(payload, '|');
        if (parts.isEmpty()) throw new IllegalArgumentException("empty payload");
        this.roomName = unescape(parts.get(0));

        this.rows = new ArrayList<>();
        for (int i=1;i<parts.size();i++){
            String line = parts.get(i);
            List<String> cols = splitTop(line, '^');
            if (cols.size() < 5) continue;
            String ts   = unescape(cols.get(0));
            String uid  = unescape(cols.get(1));
            String nick = unescape(cols.get(2));
            int type    = Integer.parseInt(cols.get(3));
            String msg  = unescape(cols.get(4));
            rows.add(new Row(ts, uid, nick, type, msg));
        }
    }

    public String getRoomName(){ return roomName; }
    public List<Row> getRows(){ return rows; }

    private static List<String> splitTop(String s, char delim){
        ArrayList<String> out = new ArrayList<>();
        StringBuilder b=new StringBuilder();
        boolean esc=false;
        for(char c: s.toCharArray()){
            if(esc){ b.append(c); esc=false; }
            else if(c=='\\'){ esc=true; }
            else if(c==delim){ out.add(b.toString()); b.setLength(0); }
            else b.append(c);
        }
        out.add(b.toString());
        return out;
    }
    private static String unescape(String s){
        StringBuilder out=new StringBuilder();
        boolean esc=false;
        for(char c: s.toCharArray()){
            if(esc){ 
                if(c=='n') out.append('\n');
                else if(c=='r') out.append('\r');
                else out.append(c);
                esc=false; 
            }
            else if(c=='\\'){ esc=true; }
            else out.append(c);
        }
        return out.toString();
    }
}
