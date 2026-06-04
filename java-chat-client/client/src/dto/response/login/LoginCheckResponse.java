package dto.response.login;

import java.util.ArrayList;
import java.util.List;

import domain.ChatRoom;

public class LoginCheckResponse {

	  String loginCheck = "";

	   
	  
	    public LoginCheckResponse() {
		// TODO Auto-generated constructor stub
	}

		public void setLoginCheck(String message) {
	    	this.loginCheck = message;
	    }

		public String getLoginCheck() {
	        return loginCheck;
	    }
	}


