package dto.response;

import domain.User;
import dto.type.DtoType;

import java.util.ArrayList;
import java.util.List;

public class UserListResponse {

    String chatRoomName;

    List<User> users;

    public UserListResponse(String message) {
        users = new ArrayList<>();

        String[] parts = message.split("\\|");
        chatRoomName = parts[0];

        for (int i = 1; i < parts.length; i++) {
            String[] elem = parts[i].split(",");
            if (elem.length == 2) {
                String userId = elem[0];
                String nickname = elem[1];
                users.add(new User(userId, nickname));
            }
        }
    }


    public String getChatRoomName() {
        return chatRoomName;
    }

    public List<User> getUsers() {
        return users;
    }
}
