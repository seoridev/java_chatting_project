package dto.request.admin;

//dto.request.admin.DeleteChatLogServerRequest
public class DeleteChatLogServerRequest {

 private final String roomName;
 private final String userId;
 private final String timestamp;
 private final String message;

 public DeleteChatLogServerRequest(String message) {
     // message 형식: roomName^userId^timestamp
     String[] parts = message.split("\\^", 4);
     if (parts.length < 3) {
         throw new IllegalArgumentException("잘못된 DELETE_CHAT_LOG 메시지: " + message);
     }
     this.roomName = unescape(parts[0]);
     this.userId   = unescape(parts[1]);
     this.timestamp = unescape(parts[2]);
     this.message  = unescape(parts[3]);
 }

 public String getRoomName()  { return roomName; }
 public String getUserId()    { return userId; }
 public String getTimestamp() { return timestamp; }
 public String getChatMessage() { return message; }

 private static String unescape(String s) {
     StringBuilder out = new StringBuilder();
     boolean esc = false;
     for (char c : s.toCharArray()) {
         if (esc) {
             out.append(c);
             esc = false;
         } else if (c == '\\') {
             esc = true;
         } else {
             out.append(c);
         }
     }
     return out.toString();
 }
}
