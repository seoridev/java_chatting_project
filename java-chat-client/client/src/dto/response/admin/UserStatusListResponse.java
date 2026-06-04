//package dto.response.admin;
//
//import java.util.*;
//
///**
// * 클라이언트 측에서 서버의 USER_STATUS_LIST 응답을 파싱하는 DTO
// * (별도 상위 DTO 상속 없이 독립적으로 동작)
// */
//public class UserStatusListResponse {
//
//    private final List<String> rows = new ArrayList<>();
//
//    // 서버 → 클라이언트 (문자열 수신 시)
//    public UserStatusListResponse(String message) {
//        if (message == null || message.isBlank()) return;
//        String[] split = message.split("\\|");
//        rows.addAll(Arrays.asList(split));
//    }
//
//    // 서버 → 문자열 전송용 (테스트용)
//    public UserStatusListResponse(List<String> rows) {
//        this.rows.addAll(rows);
//    }
//
//    public List<String> getRows() {
//        return rows;
//    }
//
//    @Override
//    public String toString() {
//        return "USER_STATUS_LIST:" + String.join("|", rows);
//    }
//}


package dto.response.admin;

import java.util.*;

public class UserStatusListResponse {

    private final List<UserStatusResponse> userList = new ArrayList<>();

    public UserStatusListResponse(String message) {
        if (message == null || message.isBlank()) return;
        String[] split = message.split("\\|");
        for (String s : split) {
            UserStatusResponse dto = UserStatusResponse.fromString(s);
            if (dto != null) userList.add(dto);
        }
    }

    public List<UserStatusResponse> getUserList() {
        return userList;
    }
}
