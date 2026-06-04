package dto.response;

import domain.User;
import dto.type.DtoType;

public class UserInfoResponse {
    private User user;

    public UserInfoResponse(String message) {

        // message 예시: "user01,닉네임,이름,email@x.com,M,2000-01-01"
        String[] parts = message.split(",");
        user = new User();
        user.setId(parts[0]);
        user.setName(parts[1]);
        user.setNickname(parts[2]);
        user.setEmail(parts[3]);
        user.setGender(parts[4]);
        user.setBirthday(java.sql.Date.valueOf(parts[5]));
        user.setStatusMessage(parts[6]);
        user.setProfilePhotoBase64(parts[7]);
    }

    public User getUser() {
        return user;
    }
}
