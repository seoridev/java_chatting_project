package dto.request.register;

import dto.request.DTO;
import dto.type.DtoType;

public class IdCheckRequest extends DTO{
	String id;

	public IdCheckRequest(String id) {

		super(DtoType.IDCHECK);
		// TODO Auto-generated constructor stub
		this.id = id;
	}
	@Override
	public String toString() {
	    return getType() + ":" + id; 
	}

}
