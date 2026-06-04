package dto.response.admin;

import dto.response.DTO;
import dto.type.DtoType;
import java.util.List;

public class GetPrivateChatRoomsResponse extends DTO {

    private final List<String> rows; 
    // row 형식: roomName,createdAt,count

    public GetPrivateChatRoomsResponse(List<String> rows) {
        super(DtoType.GET_PRIVATE_CHAT_ROOMS_RESULT);
        this.rows = rows;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        for (int i = 0; i < rows.size(); i++) {
            sb.append(rows.get(i));
            if (i < rows.size() - 1) sb.append("|");
        }
        return sb.toString();
    }
}
