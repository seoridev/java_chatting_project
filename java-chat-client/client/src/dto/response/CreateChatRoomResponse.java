package dto.response;

public class CreateChatRoomResponse {

    private int roomId;
    private String name;

    //서버에서 수신할 때 실행되는 생성자
    public CreateChatRoomResponse(String message) {
        //message 예시: "64,TESTETSTE"
        if (message.contains(",")) {
            String[] parts = message.split(",", 2);
            this.roomId = Integer.parseInt(parts[0].trim());
            this.name = parts[1].trim();
        } else {
            //콤마가 없으면 그냥 문자열 저장
            this.name = message.trim();
        }
    }

    public int getRoomId() {
        return roomId;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        //서버에서 송신할 때 사용될 수 있음
        return roomId + "," + name;
    }
}