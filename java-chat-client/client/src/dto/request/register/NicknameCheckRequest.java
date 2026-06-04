package dto.request.register;

import dto.request.DTO;
import dto.type.DtoType;

public class NicknameCheckRequest extends DTO{
	String nickname;

	public NicknameCheckRequest(String nickname) {

		super(DtoType.NICKNAMECHECK);
		// TODO Auto-generated constructor stub
		this.nickname = nickname;
	}
	@Override
	public String toString() {
	    return getType() + ":" + nickname; 
	}

}
