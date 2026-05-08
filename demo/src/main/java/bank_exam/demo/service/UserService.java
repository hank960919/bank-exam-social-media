package bank_exam.demo.service;

import bank_exam.demo.constants.ReplyMessage;
import bank_exam.demo.dao.UserDao;
import bank_exam.demo.entity.User;
import bank_exam.demo.req.LoginReq;
import bank_exam.demo.req.RegisterReq;
import bank_exam.demo.req.VerifyOtpReq;
import bank_exam.demo.res.BasicRes;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {

    private final UserDao      userDao;
    private final EmailService emailService;

    // 暫存 OTP：phone -> OtpEntry
    private final ConcurrentHashMap<String, OtpEntry> otpStore = new ConcurrentHashMap<>();

    public UserService(UserDao userDao, EmailService emailService) {
        this.userDao      = userDao;
        this.emailService = emailService;
    }

    public BasicRes<Void> register(RegisterReq req) {
        if (userDao.checkPhoneExists(req.getPhone())) {
            return new BasicRes<>(ReplyMessage.CONFLICT, ReplyMessage.PHONE_EXISTS);
        }
        String hashed = BCrypt.hashpw(req.getPassword(), BCrypt.gensalt());
        userDao.registerUser(req.getUserName(), req.getPhone(), req.getEmail(), hashed, req.getBiography());
        return new BasicRes<>(ReplyMessage.SUCCESS, ReplyMessage.REGISTER_SUCCESS);
    }

    // Step 1：驗證帳密，成功則發 OTP
    public BasicRes<Void> login(LoginReq req) {
        User user = userDao.findByPhone(req.getPhone());
        if (user == null || !BCrypt.checkpw(req.getPassword(), user.getPassword())) {
            return new BasicRes<>(ReplyMessage.BAD_REQUEST, ReplyMessage.LOGIN_FAILED);
        }
        String otp = String.format("%06d", new Random().nextInt(1_000_000));
        otpStore.put(req.getPhone(), new OtpEntry(otp, user.getUserId(), user.getUserName()));
        try {
            emailService.sendOtp(user.getEmail(), otp);
        } catch (MailException e) {
            otpStore.remove(req.getPhone());
            return new BasicRes<>(ReplyMessage.SERVER_ERROR, "Email 寄送失敗，請確認 SMTP 設定是否正確");
        }

        return new BasicRes<>(ReplyMessage.OTP_SENT, ReplyMessage.OTP_SENT_MSG);
    }

    // Step 2：驗證 OTP，成功則回傳使用者資訊
    public BasicRes<Map<String, Object>> verifyOtp(VerifyOtpReq req) {
        OtpEntry entry = otpStore.get(req.getPhone());
        if (entry == null || entry.isExpired() || !entry.otp.equals(req.getOtp())) {
            otpStore.remove(req.getPhone());
            return new BasicRes<>(ReplyMessage.BAD_REQUEST, ReplyMessage.OTP_INVALID);
        }

        otpStore.remove(req.getPhone());

        Map<String, Object> data = new HashMap<>();
        data.put("userId",   entry.userId);
        data.put("userName", entry.userName);
        return new BasicRes<>(ReplyMessage.SUCCESS, ReplyMessage.LOGIN_SUCCESS, data);
    }

    private static class OtpEntry {
        final String        otp;
        final Long          userId;
        final String        userName;
        final LocalDateTime expiryTime;

        OtpEntry(String otp, Long userId, String userName) {
            this.otp        = otp;
            this.userId     = userId;
            this.userName   = userName;
            this.expiryTime = LocalDateTime.now().plusMinutes(5);
        }

        boolean isExpired() {
            return LocalDateTime.now().isAfter(expiryTime);
        }
    }
}
