// dto.response.admin.AdminUserListResponse (클라이언트측) – 통째로 교체해도 됨

package dto.response.admin;

import java.util.ArrayList;
import java.util.List;

public class AdminUserListResponse {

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
        public String base64;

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

    private List<Row> rows = new ArrayList<>();

    public AdminUserListResponse(String payload) {

        if (payload == null || payload.isBlank()) return;

        // 여러 사용자 정보는 '|' 로 구분
        String[] rowArr = payload.split("\\|");

        for (String rowStr : rowArr) {
            if (rowStr.isBlank()) continue;

            // 각 필드는 '^' 로 구분
            String[] cols = rowStr.split("\\^", -1);

            if (cols.length < 12) { // id~status까지 11개 + base64 1개 = 12
                System.out.println("[WARN] AdminUserListResponse: 잘못된 행 → " + rowStr);
                continue;
            }

            rows.add(new Row(
                    cols[0], // id
                    cols[1], // name
                    cols[2], // nickname
                    cols[3], // email
                    cols[4], // gender
                    cols[5], // birthday
                    cols[6], // phone
                    cols[7], // address
                    cols[8], // addressDetail
                    cols[9], // postNumber
                    cols[10], // statusMessage
                    cols[11]  // base64
            ));
        }
    }

    public List<Row> getRows() {
        return rows;
    }
}


//package dto.response.admin;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class AdminUserListResponse {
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
//        public String base64;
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
//    private List<Row> rows = new ArrayList<>();
//
//    public AdminUserListResponse(String payload) {
//
//        if (payload == null || payload.isBlank()) return;
//
//        // 여러 사용자 정보는 '|' 로 구분
//        String[] rowArr = payload.split("\\|");
//
//        for (String rowStr : rowArr) {
//            if (rowStr.isBlank()) continue;
//
//            // 각 필드는 '^' 로 구분
//            String[] cols = rowStr.split("\\^", -1);
//
//            if (cols.length < 10) {
//                System.out.println("[WARN] AdminUserListResponse: 잘못된 행 → " + rowStr);
//                continue;
//            }
//
//            rows.add(new Row(
//                    cols[0], // id
//                    cols[1], // nickname
//                    cols[2], // gender
//                    cols[3], // birthday
//                    cols[4], // phone
//                    cols[5], // address
//                    cols[6], // addressDetail
//                    cols[7], // postNumber
//                    cols[8], // statusMessage
//                    cols[9]  // base64
//            ));
//        }
//    }
//
//    public List<Row> getRows() {
//        return rows;
//    }
//}
