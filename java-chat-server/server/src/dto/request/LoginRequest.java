package dto.request;

public class LoginRequest {

    String id;

    String password;

    public LoginRequest(String message) {
    	System.out.println(message);//테스트용
        String[] value = message.split(",");
        id = value[0];
        password = value[1];
    }

    public String getId() {
        return id;
    }

    public String getPassword() {
        return password;
    }
}
