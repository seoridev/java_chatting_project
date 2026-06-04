package dto.request;

import dto.request.DTO;
import dto.type.DtoType;

public class RefreshRequest extends DTO{
	String id;

	public RefreshRequest(String id) {

		super(DtoType.REFRESH);
		// TODO Auto-generated constructor stub
		this.id = id;
	}
	@Override
	public String toString() {
	    return getType() + ":" + id; 
	}
}