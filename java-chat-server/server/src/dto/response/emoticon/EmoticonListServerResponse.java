// server: dto.response.emoticon.EmoticonListServerResponse
package dto.response.emoticon;

import dto.response.DTO;
import dto.type.DtoType;

import java.util.List;
import java.util.Map;

public class EmoticonListServerResponse extends DTO {

    private final List<Map<String, Object>> list;

    public EmoticonListServerResponse(List<Map<String, Object>> list) {
        super(DtoType.EMOTICON_LIST_RESULT);
        this.list = list;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(super.toString()); // "EMOTICON_LIST_RESULT:"

        if (list.isEmpty()) return sb.toString();

        for (int i = 0; i < list.size(); i++) {
            Map<String,Object> r = list.get(i);

            int emoId     = ((Number) r.get("EMO_ID")).intValue();
            String name   = (String) r.get("NAME");
            String base64 = (String) r.get("IMAGE_BASE64"); // 아래에서 만들어줄 예정

            if (base64 == null) base64 = "";
            base64 = base64.replace("\n", "").replace("\r", "");

            sb.append(emoId).append("|")
              .append(name).append("|")
              .append(base64);

            if (i < list.size() - 1) sb.append(";");
        }

        return sb.toString();
    }
}
