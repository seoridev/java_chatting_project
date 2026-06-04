// dto/request/group/GroupChatCreateRequest.java
package dto.request.group;

import dto.request.DTO;
import dto.type.DtoType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GroupChatCreateRequest extends DTO {

    private String ownerId;
    private String roomName;         // 빈 문자열이면 서버에서 자동 생성
    private List<String> memberIds;  // 친구들 ID 목록

    // 클라이언트에서 보낼 때 사용하는 생성자
    public GroupChatCreateRequest(String ownerId, String roomName, List<String> memberIds) {
        super(DtoType.GROUP_CHAT_CREATE);
        this.ownerId = ownerId;
        this.roomName = (roomName == null) ? "" : roomName;
        this.memberIds = (memberIds != null) ? memberIds : new ArrayList<>();
    }

    // 서버에서 수신할 때 payload 파싱용 생성자
    public GroupChatCreateRequest(String payload) {
        super(DtoType.GROUP_CHAT_CREATE);
        String[] parts = payload.split("\\|", -1);
        this.ownerId = parts.length > 0 ? parts[0] : "";
        this.roomName = parts.length > 1 ? parts[1] : "";
        this.memberIds = new ArrayList<>();

        if (parts.length > 2 && !parts[2].isBlank()) {
            this.memberIds.addAll(
                    Arrays.stream(parts[2].split(","))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .toList()
            );
        }
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getRoomName() {
        return roomName;
    }

    public List<String> getMemberIds() {
        return memberIds;
    }

    @Override
    public String toString() {
        String memberStr = String.join(",", memberIds);
        // DTO 부모 toString()은 "TYPE:" 이므로 그대로 활용
        return super.toString() +
                ownerId + "|" +
                roomName + "|" +
                memberStr;
    }
}
