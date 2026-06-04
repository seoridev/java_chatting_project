package dto.response.admin;

import dto.response.DTO;
import dto.type.DtoType;
import java.util.*;

public class UserStatusListResponse extends DTO {

    private final List<String> rows = new ArrayList<>();

    // 서버에서 직접 생성할 때 사용
    public UserStatusListResponse(List<String> rows) {
        super(DtoType.USER_STATUS_LIST);
        if (rows != null) this.rows.addAll(rows);
    }

    // 클라이언트에서 문자열로 수신 시 사용 (디버깅/테스트용)
    public UserStatusListResponse(String message) {
        super(DtoType.USER_STATUS_LIST);
        if (message == null || message.isBlank()) return;
        String[] split = message.split("\\|");
        rows.addAll(Arrays.asList(split));
    }

    public List<String> getRows() {
        return rows;
    }

    @Override
    public String toString() {
        // USER_STATUS_LIST:USER_ID,상태,로그인시간,최근활동,IP|USER_ID2,...
        return getType() + ":" + String.join("|", rows);
    }
}
