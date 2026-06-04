package util;

import util.EmailSenderUtil;

public class TestMail {
    public static void main(String[] args) {
        String to = "yoz8514@naver.com"; // 테스트 받을 메일 주소
        String code = "123456";

        boolean ok = EmailSenderUtil.sendVerificationCode(to, code);

        System.out.println("전송 결과: " + ok);
    }
}