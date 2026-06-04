package dto.response;

import domain.User;
import dto.type.DtoType;

public class UserInfoResponse extends DTO {
    private User user;

    public UserInfoResponse(User user) {
        super(DtoType.USER_INFO);
        this.user = user;
    }

    public String toString() {
        return super.toString() + user.getUserId() + "," +
               user.getName() + "," +
               user.getNickname() + "," +
               user.getEmail() + "," +
               user.getGender() + "," +
               user.getBirthday()+ "," +
               user.getStatusMessage()+ "," +
               user.getProfilePhotoBase64();
    }
}
