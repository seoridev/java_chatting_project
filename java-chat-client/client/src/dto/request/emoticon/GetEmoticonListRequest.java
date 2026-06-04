package dto.request.emoticon;

import dto.request.DTO;
import dto.type.DtoType;

public class GetEmoticonListRequest extends DTO {

    public GetEmoticonListRequest() {
        super(DtoType.EMOTICON_LIST_REQUEST);
    }

    @Override
    public String toString() {
        return super.toString();   // "EMOTICON_LIST_REQUEST:"
    }
}
