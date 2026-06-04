package dto.request;

import dto.type.DtoType;

public class GetRoomUsersUserRequest extends DTO {

    private String roomName;

    public GetRoomUsersUserRequest(String roomName) {
        super(DtoType.GET_ROOM_USERS_USER);
        this.roomName = roomName;
    }

    @Override
    public String toString() {
        return getType() + ":" + roomName;
    }

    public String getRoomName() {
        return roomName;
    }
}
