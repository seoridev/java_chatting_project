package domain;

import java.net.Socket;
import java.sql.Date;

/**
 * USERS_JAVA_PROJECT 테이블 + 세션(Socket) 정보
 * DB에 저장되는 사용자 정보 + 서버 접속 정보 (소켓)
 */
public class User {

    // ===== DB 매핑 필드 =====
    private String userId;       // USER_ID (PK)
    private String name;         // NAME
    private String nickname;     // NICKNAME
    private String email;        // EMAIL
    private String gender;       // GENDER
    private Date birthday;       // BIRTHDAY
    private String phone;        // PHONE
    private String address;      // ADDRESS
    private String addressDetail;      // ADDRESS
    private String postNumber;		//POSTNUMBER
    private String statusMessage;//	STATUS_MESSAGE
    
    private String profilePhotoBase64;

    // ===== 런타임용 (DB에는 저장되지 않음) =====
    private transient Socket socket; // 현재 클라이언트 소켓 연결 정보

    // ===== 생성자 =====
    public User() {}

    // 최소 정보용 생성자
    public User(String userId, String name) {
        this.userId = userId;
        this.name = name;
    }

    // 전체 필드 생성자 (DB 조회 시 사용)
    public User(String userId, String name, String nickname, String email, Date birthday) {
        this.userId = userId;
        this.name = name;
        this.nickname = nickname;
        this.email = email;
        this.birthday = birthday;
    }

    // 로그인 시 소켓과 함께 생성
    public User(Socket socket, String userId, String name) {
        this.socket = socket;
        this.userId = userId;
        this.name = name;
    }

    // ===== Getter/Setter =====
    public String getUserId() {
        return userId;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }

    
    
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    
    
    public String getNickname() {
        return nickname;
    }
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    
    
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    
    
    public String getGender() {
        return gender;
    }
    public void setGender(String gender) {
        this.gender = gender;
    }

    
    
    public Date getBirthday() {
        return birthday;
    }
    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

    
    
    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }

    
    
    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address = address;
    }
    
    
    public String getAddressDetail() {
        return addressDetail;
    }
    public void setAddressDetail(String addressDetail) {
        this.addressDetail = addressDetail;
    }
    
    public String getPostNumber() {
        return postNumber;
    }
    public void setPostNumber(String postNumber) {
        this.postNumber = postNumber;
    }
    
    
    public Socket getSocket() {
        return socket;
    }
    public void setSocket(Socket socket) {
        this.socket = socket;
    }
    
    
    
    public String getProfilePhotoBase64() {
    	return profilePhotoBase64;
    }
    public void setProfilePhotoBase64(String profilePhotoBase64) {
        this.profilePhotoBase64 = profilePhotoBase64;
    }
    
    
    
    public String getStatusMessage() {
    	return statusMessage;
    }
    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }


    
    
    // ===== 편의 메서드 =====
    public String getEnterString() {
        return name + "님이 입장했습니다.";
    }

    public String getExitString() {
        return name + "님이 퇴장했습니다.";
    }
    
    
    
    
    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", name='" + name + '\'' +
                ", nickname='" + nickname + '\'' +
                ", email='" + email + '\'' +
                ", gender='" + gender + '\'' +
                ", birthday=" + birthday +
                '}';
    }
}
