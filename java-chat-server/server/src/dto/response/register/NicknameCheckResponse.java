package dto.response.register;


import dto.response.DTO;
import dto.type.DtoType;

public class NicknameCheckResponse extends DTO {
    private boolean available; // true = 사용 가능, false = 중복됨

    public NicknameCheckResponse() {
        super(DtoType.NICKNAMECHECK);
        
    }
    
  
	public void setNicknameCheck(boolean available) {
    	this.available = available;
    }
    

    public boolean isAvailable() {
    	System.out.println("참 거짓 : " + available);
        return available;
    }

    public String toString() {
    	System.out.println("toString : " + available);
        return getType() + ":" + (available ? "true" : "false");//true 사용 가능 , false 이미 존재
    }

}