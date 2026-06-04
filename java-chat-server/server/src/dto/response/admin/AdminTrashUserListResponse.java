// dto.response.admin.AdminTrashUserListResponse (서버측)
package dto.response.admin;

import dto.response.DTO;
import dto.type.DtoType;

public class AdminTrashUserListResponse extends DTO {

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

    private java.util.List<Row> rows = new java.util.ArrayList<>();

    public AdminTrashUserListResponse() {
        super(DtoType.GET_TRASH_USERS_RESULT);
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

    private String n(String s) {
        return s == null ? "" : s;
    }
}
