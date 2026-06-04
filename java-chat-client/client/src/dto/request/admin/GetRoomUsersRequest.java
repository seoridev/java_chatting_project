// package: dto.request.admin
package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

public class GetRoomUsersRequest extends DTO {
    private final String roomName;

    public GetRoomUsersRequest(String roomName) {
        super(DtoType.GET_ROOM_USERS);
        this.roomName = roomName;
    }

    public String getRoomName() { return roomName; }

    @Override
    public String toString() {
        // GET_ROOM_USERS:방이름  (간단 문자열 프로토콜)
        return super.toString() + escape(roomName);
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("|","\\|").replace("^","\\^").replace(";", "\\;");
    }
}
