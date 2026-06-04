package dto.response.login;


import dto.response.DTO;
import dto.type.DtoType;

public class LoginResponse extends DTO {
    private boolean available; // true = 사용 가능
    private boolean isAdmin; 

    public LoginResponse() {
        super(DtoType.LOGINCHECK);
        
    }
    
  
	public void setloginCheck(boolean available) {
    	this.available = available;
    }
    

    public boolean isAvailable() {
    	System.out.println("로그인 가능 : " + available);
        return available;
    }
    
    
    public void setAdmin(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public String toString() {
    	System.out.println("로그인 toString : " + available);
    	 return getType() + ":" + (available ? "true" : "false") + "," + isAdmin;//true 사용 가능 , false 이미 존재
    }

}