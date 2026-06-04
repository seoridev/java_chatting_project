// dto.response.admin.AdminTrashUserListResponse (클라이언트용)
package dto.response.admin;

import java.util.ArrayList;
import java.util.List;

public class AdminTrashUserListResponse {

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

    public AdminTrashUserListResponse(String payload) {
        if (payload == null || payload.isBlank()) return;

        String[] rowArr = payload.split("\\|");

        for (String rowStr : rowArr) {
            if (rowStr.isBlank()) continue;

            String[] cols = rowStr.split("\\^", -1);
            if (cols.length < 12) {
                System.out.println("[WARN] AdminTrashUserListResponse: 잘못된 행 → " + rowStr);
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
