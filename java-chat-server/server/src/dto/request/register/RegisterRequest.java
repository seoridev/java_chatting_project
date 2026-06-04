package dto.request.register;

public class RegisterRequest {
	
	public String id;

	//비밀번호
	public String password;

	//닉네임
	public String nickname;

	//이메일
	public String email;

	//이름
	public String name;
	
	//성별
	public String gender;
	
	//생년월일
	public String birthday;

	//전화번호 (앞자리, 뒷자리)
	public String phone;

	
	//주소
	public String address;
	public String addressDetail;
	
	//우편번호
	public String postnumber;
	
	//사진
	public String profilePhotoPath;

	public RegisterRequest(String message) {
	    // 클라이언트와 동일한 구분자 사용
	    String[] value = message.split("<::>");
	    
	    this.id = value[0];
	    this.password = value[1];
	    this.nickname = value[2];
	    this.email = value[3];
	    this.name = value[4];
	    this.gender = value[5];
	    this.birthday = value[6];
	    this.phone = value[7];
	    this.address = value[8];
	    this.addressDetail = value[9];
	    this.postnumber = value[10];
	    this.profilePhotoPath = value[11];
	}
        /*System.out.println("아이디: " + id);
        System.out.println("비밀번호: " + password);
        System.out.println("닉네임: " + nickname);
        System.out.println("이메일: " + email);
        System.out.println("이름: " + name);
        System.out.println("성별: " + gender);
        System.out.println("생년월일: " + birthday);
        System.out.println("전화번호: " + phone);
        System.out.println("주소: " + address);
        System.out.println("상세주소: " + addressDetail);
        System.out.println("우편번호: " + postnumber);
        System.out.println("프로필 사진 경로: " + profilePhotoPath);*/
        
	}

