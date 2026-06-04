package dto.request.admin;

public class RefreshUserStatusRequest {

    public RefreshUserStatusRequest() {
        // 단순 요청이라 필드 없음
    }

    public RefreshUserStatusRequest(String message) {
        // 수신 시 별도 데이터 파싱 필요 없음
    }

    @Override
    public String toString() {
        // 서버에서 ':' 기준으로 split하므로 포맷 유지
        return "REFRESH_USER_STATUS:REFRESH";
    }
}
