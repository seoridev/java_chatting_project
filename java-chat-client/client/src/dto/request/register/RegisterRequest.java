package dto.request.register;

import dto.request.DTO;
import dto.type.DtoType;

public class RegisterRequest extends DTO {
	
	String id;

	//비밀번호
	String password;

	//닉네임
	String nickname;

	//이메일
	String email;

	//이름
	String name;
	
	//성별
	String gender;
	
	//생년월일
	String birthday;

	//전화번호 (앞자리, 뒷자리)
	String phone;

	
	//주소
	String address;
	String addressDetail;
	
	//우편번호
	String postnumber;
	
	//사진
	String profilePhoto;

	
	public RegisterRequest(
			String id,
            String password,
            String nickname,
            String email,
            String name,
            String gender,
            String birthday,
            String phone,
            String address,
            String addressDetail,
            String postnumber,
            String profilePhoto) {
		
        super(DtoType.REGISTER); //부모 생성자 호출 (타입 지정)

        this.id = id;
        this.password = password;
        this.nickname = nickname;
        this.email = email;
        this.name = name;
        this.gender = gender;
        this.birthday = birthday;
        this.phone = phone;
        this.address = address;
        this.addressDetail = addressDetail;
        this.postnumber = postnumber;
        this.profilePhoto = profilePhoto;
    }
	@Override
	public String toString() {
	    String delimiter = "<::>";
	    return getType() + ":" +
	            id + delimiter +
	            password + delimiter +
	            nickname + delimiter +
	            email + delimiter +
	            name + delimiter +
	            gender + delimiter +
	            birthday + delimiter +
	            phone + delimiter +
	            address + delimiter +
	            addressDetail + delimiter +
	            postnumber + delimiter +
	            profilePhoto;


	}
}