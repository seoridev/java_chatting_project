package util;

import java.util.Properties;
import jakarta.mail.*;
import jakarta.mail.internet.*;

public class EmailSenderUtil {

    // 인증번호 메일 보내기
    public static boolean sendVerificationCode(String toEmail, String code) {
        final String host = System.getenv().getOrDefault("CHAT_SMTP_HOST", "smtp.gmail.com");
        final String user = System.getenv("CHAT_SMTP_USER");
        final String password = System.getenv("CHAT_SMTP_PASSWORD");

        if (user == null || user.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException("CHAT_SMTP_USER and CHAT_SMTP_PASSWORD must be set");
        }

        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props,
                new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(user, password);
                    }
                });

        try {
            MimeMessage msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(user, "자바채팅 서비스 서비스"));
            msg.addRecipient(Message.RecipientType.TO, new InternetAddress(toEmail));

            msg.setSubject("[자바 채팅 프로그램] 이메일 인증번호 안내");
            msg.setText("인증 번호는 [" + code + "] 입니다.\n\n"
                    + "입력란에 해당 인증번호를 입력해주세요.");

            Transport.send(msg);
            System.out.println("메일 전송 성공 → " + toEmail);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
