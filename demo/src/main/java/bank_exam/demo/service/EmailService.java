package bank_exam.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtp(String to, String otp) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(to);
        msg.setSubject("【社群媒體平台】登入驗證碼");
        msg.setText(
            "您好，\n\n" +
            "您的登入驗證碼為：\n\n" +
            "  " + otp + "\n\n" +
            "驗證碼有效期限為 5 分鐘，請勿將驗證碼告知他人。\n\n" +
            "若非本人操作，請忽略此信件。"
        );
        mailSender.send(msg);
    }
}
