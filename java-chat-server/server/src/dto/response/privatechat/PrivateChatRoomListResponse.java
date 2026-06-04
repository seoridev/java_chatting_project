package dto.response.privatechat;

import dto.response.DTO;
import dto.type.DtoType;

import java.util.List;
import java.util.Map;

/**
 * 서버 → 클라이언트 : 내 채팅방 목록 전달
 *
 * 패킷 구조 (한 방):
 * roomId | roomName | roomType | friendId | nickname | photo | lastTime | lastMsg | photoA,photoB,photoC | nickA,nickB,nickC
 *
 * 전체:
 * PRIVATE_CHAT_ROOM_LIST_RESULT:room1^room2^room3...
 *
 * 구분자:
 * - 아이템(방) 구분: ^
 * - 필드 구분: |
 */
public class PrivateChatRoomListResponse extends DTO {

    private final List<Map<String,Object>> rooms;

    public PrivateChatRoomListResponse(List<Map<String,Object>> rooms) {
        super(DtoType.PRIVATE_CHAT_ROOM_LIST_RESULT);
        this.rooms = rooms;
    }

    @Override
    public String toString() {

        StringBuilder sb = new StringBuilder();

        for (Map<String,Object> r : rooms) {

            if (sb.length() > 0) {
                sb.append("^");
            }

            // 기본 필드
            sb.append(r.get("roomId")).append("|")
              .append(r.get("roomName")).append("|")
              .append(r.get("roomType")).append("|")   // 🔥 roomType 추가
              .append(r.get("friendId")).append("|")
              .append(r.get("nickname")).append("|")
              .append(r.get("photo")).append("|")
              .append(r.get("lastTime")).append("|")
              .append(r.get("lastMsg")).append("|");

            // --------------------------
            // 🔥 그룹 멤버 사진 리스트
            // --------------------------
            List<String> photos = null;
            try {
                photos = (List<String>) r.get("memberPhotos");
            } catch (Exception ignored) {}

            if (photos != null && !photos.isEmpty()) {
                sb.append(String.join(",", photos));
            }
            sb.append("|");

            // --------------------------
            // 🔥 그룹 멤버 닉네임 리스트
            // --------------------------
            List<String> names = null;
            try {
                names = (List<String>) r.get("memberNicknames");
            } catch (Exception ignored) {}

            if (names != null && !names.isEmpty()) {
                sb.append(String.join(",", names));
            }
        }

        return super.toString() + sb;
    }
}
