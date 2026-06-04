package dto.request.admin;

/**
 * 관리자 강제퇴장 요청 파싱용 DTO (서버 전용)
 * 포맷 예시: "OPEN_CHAT^user123"
 */
public class ForceExitUserRequest {

    private final String roomName;
    private final String userId;

    /** 서버 수신 문자열 파싱용 생성자 */
    public ForceExitUserRequest(String message) {
        String[] parts = message.split("\\^", 2); // "방이름^유저ID"
        if (parts.length < 2) {
            throw new IllegalArgumentException("잘못된 FORCE_EXIT_USER 메시지 형식: " + message);
        }
        this.roomName = parts[0].trim();
        this.userId = parts[1].trim();
    }

    public String getRoomName() {
        return roomName;
    }

    public String getUserId() {
        return userId;
    }

    @Override
    public String toString() {
        return "ForceExitUserRequest{" +
                "roomName='" + roomName + '\'' +
                ", userId='" + userId + '\'' +
                '}';
    }
}
