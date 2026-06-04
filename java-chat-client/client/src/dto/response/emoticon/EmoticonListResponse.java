// client: dto.response.emoticon.EmoticonListResponse
package dto.response.emoticon;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class EmoticonListResponse {

    public static class Row {
        public int emoId;
        public String name;
        public String base64;
    }

    private final List<Row> list = new ArrayList<>();

    // raw = "id|name|base64;id|name|base64;..."
    public EmoticonListResponse(String raw) {
        if (raw == null || raw.isEmpty()) return;

        String[] items = raw.split(";");
        for (String item : items) {
            String[] arr = item.split("\\|", 3);
            if (arr.length < 2) continue;

            Row r = new Row();
            r.emoId = Integer.parseInt(arr[0]);
            r.name  = arr[1];
            r.base64 = arr.length > 2 ? arr[2] : "";
            list.add(r);
        }
    }

    public List<Row> getList() {
        return list;
    }
}
