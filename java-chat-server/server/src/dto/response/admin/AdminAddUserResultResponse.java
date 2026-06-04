package dto.response.admin;

import dto.response.DTO;
import dto.type.DtoType;

public class AdminAddUserResultResponse extends DTO {

    private String userId;
    private boolean success;
    private String message;

    public AdminAddUserResultResponse(String userId, boolean success, String message) {
        super(DtoType.ADMIN_ADD_USER_RESULT);
        this.userId = userId;
        this.success = success;
        this.message = message;
    }

    // 클라이언트 파싱용 (혹시 서버 내에서 사용될 경우 대비)
    public AdminAddUserResultResponse(String payload) {
        super(DtoType.ADMIN_ADD_USER_RESULT);

        // prefix 제거
        if (payload.startsWith("ADMIN_ADD_USER_RESULT:")) {
            payload = payload.substring("ADMIN_ADD_USER_RESULT:".length());
        }

        String[] p = payload.split(",", 3);

        this.userId  = p.length > 0 ? p[0].trim() : "";
        this.success = p.length > 1 && Boolean.parseBoolean(p[1].trim());
        this.message = p.length > 2 ? p[2].trim() : "";
    }

    @Override
    public String toString() {
        return "ADMIN_ADD_USER_RESULT:" +
                userId + "," +
                success + "," +
                (message == null ? "" : message);
    }

    public String getUserId() { return userId; }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}


//package dto.response.admin;
//
//import dto.response.DTO;
//import dto.type.DtoType;
//
//public class AdminAddUserResultResponse extends DTO {
//
//    private String userId;
//    private boolean success;
//    private String message;
//
//    public AdminAddUserResultResponse(String userId, boolean success, String message) {
//        super(DtoType.ADMIN_ADD_USER_RESULT);
//        this.userId = userId;
//        this.success = success;
//        this.message = message;
//    }
//
//    // 클라이언트 파싱 생성자
//    public AdminAddUserResultResponse(String payload) {
//        super(DtoType.ADMIN_ADD_USER_RESULT);
//        String[] p = payload.split("\\|", 3);
//        this.userId = p.length > 0 ? p[0] : "";
//        this.success = p.length > 1 && Boolean.parseBoolean(p[1]);
//        this.message = p.length > 2 ? p[2] : "";
//    }
//
//    @Override
//    public String toString() {
//        return super.toString()
//                + userId + "|"
//                + success + "|"
//                + (message == null ? "" : message);
//    }
//
//    public String getUserId() { return userId; }
//    public boolean isSuccess() { return success; }
//    public String getMessage() { return message; }
//}
