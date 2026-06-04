package dto.request.admin;

import dto.request.DTO;
import dto.type.DtoType;

/**
 * 관리자: 사용자 수정 요청
 * 포맷:
 * ADMIN_UPDATE_USER:
 *   USER_ID|NAME|NICKNAME|EMAIL|GENDER|BIRTHDAY|PHONE|ADDRESS|ADDRESS_DETAIL|POSTNUMBER|STATUS_MESSAGE
 */
public class AdminUpdateUserRequest extends DTO {

    private String userId;
    private String name;
    private String nickname;
    private String email;
    private String gender;
    private String birthday;
    private String phone;
    private String address;
    private String addressDetail;
    private String postNumber;
    private String statusMessage;

    // 🔹 클라이언트에서 사용하는 생성자
    public AdminUpdateUserRequest(String userId,
                                  String name,
                                  String nickname,
                                  String email,
                                  String gender,
                                  String birthday,
                                  String phone,
                                  String address,
                                  String addressDetail,
                                  String postNumber,
                                  String statusMessage) {
        super(DtoType.ADMIN_UPDATE_USER);
        this.userId = userId;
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
    }

    // 🔹 서버 파싱용 생성자
    public AdminUpdateUserRequest(String message) {
        super(DtoType.ADMIN_UPDATE_USER);
        // USER_ID|NAME|NICKNAME|EMAIL|GENDER|BIRTHDAY|PHONE|ADDRESS|ADDRESS_DETAIL|POSTNUMBER|STATUS_MESSAGE
        String[] parts = message.split("\\|", -1);

        this.userId        = parts.length > 0 ? parts[0] : "";
        this.name          = parts.length > 1 ? parts[1] : "";
        this.nickname      = parts.length > 2 ? parts[2] : "";
        this.email         = parts.length > 3 ? parts[3] : "";
        this.gender        = parts.length > 4 ? parts[4] : "";
        this.birthday      = parts.length > 5 ? parts[5] : "";
        this.phone         = parts.length > 6 ? parts[6] : "";
        this.address       = parts.length > 7 ? parts[7] : "";
        this.addressDetail = parts.length > 8 ? parts[8] : "";
        this.postNumber    = parts.length > 9 ? parts[9] : "";
        this.statusMessage = parts.length > 10 ? parts[10] : "";
    }

    @Override
    public String toString() {
        return super.toString()
                + n(userId)        + "|"
                + n(name)          + "|"
                + n(nickname)      + "|"
                + n(email)         + "|"
                + n(gender)        + "|"
                + n(birthday)      + "|"
                + n(phone)         + "|"
                + n(address)       + "|"
                + n(addressDetail) + "|"
                + n(postNumber)    + "|"
                + n(statusMessage);
    }

    private String n(String s) { return s == null ? "" : s; }

    // 🔹 getter
    public String getUserId()        { return userId; }
    public String getName()          { return name; }
    public String getNickname()      { return nickname; }
    public String getEmail()         { return email; }
    public String getGender()        { return gender; }
    public String getBirthday()      { return birthday; }
    public String getPhone()         { return phone; }
    public String getAddress()       { return address; }
    public String getAddressDetail() { return addressDetail; }
    public String getPostNumber()    { return postNumber; }
    public String getStatusMessage() { return statusMessage; }
}
