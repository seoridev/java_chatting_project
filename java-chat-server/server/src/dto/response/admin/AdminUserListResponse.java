// dto.response.admin.AdminUserListResponse (서버측) – 통째로 교체해도 됨

package dto.response.admin;

import dto.response.DTO;
import dto.type.DtoType;

public class AdminUserListResponse extends DTO {

    public static class Row {
        public String id;
        public String name;
        public String nickname;
        public String email;
        public String gender;
        public String birthday;
        public String phone;
        public String address;
        public String addressDetail;
        public String postNumber;
        public String statusMessage;
        public String base64; // 프로필 사진 Base64 (UI에는 안 써도 됨)

        public Row(String id,
                   String name,
                   String nickname,
                   String email,
                   String gender,
                   String birthday,
                   String phone,
                   String address,
                   String addressDetail,
                   String postNumber,
                   String statusMessage,
                   String base64) {

            this.id = id;
            this.name = name;
            this.nickname = nickname;
            this.email = email;
            this.gender = gender;
            this.birthday = birthday;
            this.phone = phone;
            this.address = address;
            this.addressDetail = addressDetail;
            this.postNumber = postNumber;
            this.statusMessage = statusMessage;
            this.base64 = base64;
        }
    }

    private java.util.List<Row> rows = new java.util.ArrayList<>();

    public AdminUserListResponse() {
        super(DtoType.GET_ALL_USERS_RESULT);
    }

    public void addRow(Row row) {
        rows.add(row);
    }

    public java.util.List<Row> getRows() {
        return rows;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());

        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);

            // base64 안에는 콤마가 들어갈 수 있으니 ^ 로 필드 구분, | 로 행 구분
            sb.append(n(r.id)).append("^")
              .append(n(r.name)).append("^")
              .append(n(r.nickname)).append("^")
              .append(n(r.email)).append("^")
              .append(n(r.gender)).append("^")
              .append(n(r.birthday)).append("^")
              .append(n(r.phone)).append("^")
              .append(n(r.address)).append("^")
              .append(n(r.addressDetail)).append("^")
              .append(n(r.postNumber)).append("^")
              .append(n(r.statusMessage)).append("^")
              .append(r.base64 == null ? "" : r.base64);

            if (i != rows.size() - 1) sb.append("|");
        }
        return sb.toString();
    }

    // null 방지용 유틸
    private String n(String s) {
        return s == null ? "" : s;
    }
}


//package dto.response.admin;
//
//import dto.response.DTO;
//import dto.type.DtoType;
//
//public class AdminUserListResponse extends DTO {
//
//    public static class Row {
//        public String id;
//        public String nickname;
//        public String gender;
//        public String birthday;
//        public String phone;
//        public String address;
//        public String addressDetail;
//        public String postNumber;
//        public String statusMessage;
//        public String base64; // 프로필사진 (전송만, 화면에는 표시 안함)
//
//        public Row(String id, String nickname, String gender, String birthday, 
//                   String phone, String address, String addressDetail, 
//                   String postNumber, String statusMessage, String base64) {
//
//            this.id = id;
//            this.nickname = nickname;
//            this.gender = gender;
//            this.birthday = birthday;
//            this.phone = phone;
//            this.address = address;
//            this.addressDetail = addressDetail;
//            this.postNumber = postNumber;
//            this.statusMessage = statusMessage;
//            this.base64 = base64;
//        }
//    }
//
//    private java.util.List<Row> rows = new java.util.ArrayList<>();
//
//    public AdminUserListResponse() {
//        super(DtoType.GET_ALL_USERS_RESULT);
//    }
//
//    public void addRow(Row row) {
//        rows.add(row);
//    }
//
//    public java.util.List<Row> getRows() {
//        return rows;
//    }
//
//    @Override
//    public String toString() {
//        StringBuilder sb = new StringBuilder(super.toString());
//
//        for (int i = 0; i < rows.size(); i++) {
//            Row r = rows.get(i);
//
//            // base64에는 ","가 있을 수 있으므로 ^ 로 구분
//            sb.append(r.id).append("^")
//              .append(r.nickname).append("^")
//              .append(r.gender).append("^")
//              .append(r.birthday).append("^")
//              .append(r.phone).append("^")
//              .append(r.address).append("^")
//              .append(r.addressDetail).append("^")
//              .append(r.postNumber).append("^")
//              .append(r.statusMessage).append("^")
//              .append(r.base64 == null ? "" : r.base64);
//
//            if (i != rows.size() - 1) sb.append("|");
//        }
//        return sb.toString();
//    }
//}
//
//
////package dto.response.admin;
////
////import dto.response.DTO;
////import dto.type.DtoType;
////
////import java.util.List;
////
////public class GetAllUsersResponse extends DTO {
////
////    private final List<String> rows;
////
////    public GetAllUsersResponse(List<String> rows) {
////        super(DtoType.GET_ALL_USERS_RESULT);
////        this.rows = rows;
////    }
////
////    @Override
////    public String toString() {
////        StringBuilder sb = new StringBuilder(super.toString());
////
////        for (int i = 0; i < rows.size(); i++) {
////            sb.append(rows.get(i));
////            if (i < rows.size() - 1) sb.append("|");
////        }
////        return sb.toString();
////    }
////}
