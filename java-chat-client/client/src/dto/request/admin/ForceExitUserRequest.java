package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

public class ForceExitUserRequest extends DTO {

    private final String roomName;
    private final String userId;

    public ForceExitUserRequest(String roomName, String userId) {
        super(DtoType.FORCE_EXIT_USER);
        this.roomName = roomName;
        this.userId = userId;
    }

    public String getRoomName() { return roomName; }
    public String getUserId() { return userId; }

    @Override
    public String toString() {
        // 전송 형태: FORCE_EXIT_USER:roomName^userId
        return super.toString() + roomName + "^" + userId;
    }
}
