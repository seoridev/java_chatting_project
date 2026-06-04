package domain;

import java.sql.Timestamp;

/**
 * 채팅 로그 도메인
 * - roomName: 방 이름
 * - userId, nickname: 발신자
 * - message: 텍스트/대체 메시지("[사진을 전송했습니다.]" 등)
 * - ts: 전송 시각
 * - type: 0=텍스트, 1=이모티콘, 2=사진, 3=파일
 * - attachName: 파일명/이모티콘 이름
 * - attachMime: MIME 타입 (image/png, image/jpeg, application/octet-stream 등)
 * - attachData: BLOB (이모티콘/이미지/파일 raw 데이터)
 */
public class ChatLog {

    private String roomName;
    private String userId;
    private String nickname;
    private String message;
    private Timestamp ts;

    private int type;              // 0=text, 1=emoticon, 2=image, 3=file
    private String attachName;
    private String attachMime;
    private byte[] attachData;

    // ====== 기본 필드 ======
    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Timestamp getTs() {
        return ts;
    }

    public void setTs(Timestamp ts) {
        this.ts = ts;
    }

    // ====== 첨부 관련 필드 ======
    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getAttachName() {
        return attachName;
    }

    public void setAttachName(String attachName) {
        this.attachName = attachName;
    }

    public String getAttachMime() {
        return attachMime;
    }

    public void setAttachMime(String attachMime) {
        this.attachMime = attachMime;
    }

    public byte[] getAttachData() {
        return attachData;
    }

    public void setAttachData(byte[] attachData) {
        this.attachData = attachData;
    }
}
