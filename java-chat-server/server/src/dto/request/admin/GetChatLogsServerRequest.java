// package: dto.request.admin (서버 전용)
package dto.request.admin;

public class GetChatLogsServerRequest {
    private final String roomName;

    public GetChatLogsServerRequest(String message) {
        this.roomName = unescape(message.trim());
    }
    public String getRoomName(){ return roomName; }

    private static String unescape(String s){
        StringBuilder sb = new StringBuilder();
        boolean esc=false;
        for(char c: s.toCharArray()){
            if(esc){ sb.append(c); esc=false; }
            else if(c=='\\'){ esc=true; }
            else sb.append(c);
        }
        return sb.toString();
    }
}
