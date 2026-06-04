package dto.response;

import domain.User;
import dto.type.DtoType;

import java.util.List;
import java.util.StringJoiner;

/**
 * 특정 채팅방의 사용자 목록 전송 DTO
 * 형식 예시:
 * USER_LIST:OPEN_CHAT|user01,홍길동|user02,이순신
 */
public class UserListResponse extends DTO {

    private String chatRoomName;
    private List<User> users;

    public UserListResponse(String chatRoomName, List<User> users) {
        super(DtoType.USER_LIST);
        this.chatRoomName = chatRoomName;
        this.users = users;
    }

    public String getChatRoomName() {
        return chatRoomName;
    }

    public List<User> getUsers() {
        return users;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        sb.append(chatRoomName).append("|");

        if (users == null || users.isEmpty()) {
            sb.append("empty");
        } else {
            StringJoiner joiner = new StringJoiner("|");
            for (User user : users) {
                //데이터 전송: 아이디,닉네임
                joiner.add(user.getUserId() + "," + user.getNickname());
            }
            sb.append(joiner);
        }

        return sb.toString();
    }
}
