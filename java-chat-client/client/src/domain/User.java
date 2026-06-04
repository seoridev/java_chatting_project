package domain;

import java.sql.Date;

public class User {
    private String id;
    private String name;
    private String nickname;
    private String email;
    private String gender;
    private Date birthday;
    private String statusMessage;
    
    private String profilePhotoBase64;

    public User() {}

    public User(String id, String name, String nickname, String email, String gender, Date birthday) {
        this.id = id;
        this.name = name;
        this.nickname = nickname;
        this.email = email;
        this.gender = gender;
        this.birthday = birthday;
    }
    
    public User(String id, String nickname) {
        this.id = id;
        this.nickname = nickname;

    }

    // Getter / Setter
    public String getId() { return id; }
    public String getName() { return name; }
    public String getNickname() { return nickname; }
    public String getEmail() { return email; }
    public String getGender() { return gender; }
    public Date getBirthday() { return birthday; }
    public String getStatusMessage() { return statusMessage; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public void setEmail(String email) { this.email = email; }
    public void setGender(String gender) { this.gender = gender; }
    public void setBirthday(Date birthday) { this.birthday = birthday; }
    public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }
    
    public String getProfilePhotoBase64() {
    	return profilePhotoBase64;
    }
    
    public void setProfilePhotoBase64(String profilePhotoBase64) {
        this.profilePhotoBase64 = profilePhotoBase64;
    }

    @Override
    public String toString() {
        return nickname + " (" + id + ")";
    }
}
