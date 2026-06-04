package dto.request.admin;


public class DeleteChatRoomServerRequest {

 private final String roomName;

 public DeleteChatRoomServerRequest(String message) {
     // message 형식: roomName (escape 풀어주기)
     this.roomName = unescape(message.trim());
 }

 public String getRoomName() {
     return roomName;
 }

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
