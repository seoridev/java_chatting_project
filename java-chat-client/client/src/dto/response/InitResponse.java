package dto.response;

import domain.ChatRoom;
import domain.User;

import java.util.*;

public class InitResponse {

    private List<ChatRoom> chatRooms = new ArrayList<>();

    private List<User> users = new ArrayList<>();

    
    public InitResponse(String message) {
        System.out.println("InitResponse raw: " + message);
        String[] data = message.split("\\+", 2); // 최대 2조각으로만 split

        // 최소한의 안전 처리
        String chatRoomPart = data.length > 0 ? data[0] : "";
        String userPart     = data.length > 1 ? data[1] : "";

        // 1️ 채팅방 파싱
        if (!chatRoomPart.isEmpty()) {
            String[] chatRoomNames = chatRoomPart.split("\\|");
            for (String name : chatRoomNames) {
                if (!name.isEmpty()) {
                    chatRooms.add(new ChatRoom(name));
                }
            }
        }

        // 2️ 사용자 파싱
        if (!userPart.isEmpty()) {
            String[] userValues = userPart.split("\\|");
            for (String userValue : userValues) {
                if (userValue.isEmpty()) continue;
                String[] elem = userValue.split(",");
                if (elem.length >= 2) {
                    users.add(new User(elem[0], elem[1]));
                } else {
                    System.out.println("[클라이언트initresponse]잘못된 userValue: " + userValue);
                }
            }
        }
    }
    
    /*public InitResponse(String message) {
        System.out.println(message);
        String[] data = message.split("\\+");
        String[] chatRoomNames = data[0].split("\\|");

        for (String name : chatRoomNames) {
            if (name.isEmpty()) {
                break;
            }
            chatRooms.add(new ChatRoom(name));
        }

        String[] userValues = data[1].split("\\|");
        for (String userValue : userValues) {
            String[] elem = userValue.split(",");
            users.add(new User(elem[0], elem[1]));
        }
    }*/

    public List<User> getUsers() {
        return users;
    }

    public List<ChatRoom> getChatRooms() {
        return chatRooms;
    }
}
