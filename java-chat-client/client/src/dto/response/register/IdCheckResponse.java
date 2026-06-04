package dto.response.register;

import java.util.ArrayList;
import java.util.List;

import domain.ChatRoom;

public class IdCheckResponse {

	  String IdCheck = "";

	    /*public IdCheckResponse(String message) {
	        this.IdCheck = message;
	    }*/
	  
	    public IdCheckResponse() {
		// TODO Auto-generated constructor stub
	}

		public void setIdcheck(String message) {
	    	this.IdCheck = message;
	    }

		public String getIdCheck() {
	        return IdCheck;
	    }
	}


