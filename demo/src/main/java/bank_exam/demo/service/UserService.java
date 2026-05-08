package bank_exam.demo.service;

import bank_exam.demo.constants.ReplyMessage;
import bank_exam.demo.dao.UserDao;
import bank_exam.demo.entity.User;
import bank_exam.demo.req.LoginReq;
import bank_exam.demo.req.RegisterReq;
import bank_exam.demo.res.BasicRes;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public BasicRes<Void> register(RegisterReq req) {
        if (userDao.checkPhoneExists(req.getPhone())) {
            return new BasicRes<>(ReplyMessage.CONFLICT, ReplyMessage.PHONE_EXISTS);
        }
        String hashed = BCrypt.hashpw(req.getPassword(), BCrypt.gensalt());
        userDao.registerUser(req.getUserName(), req.getPhone(), req.getEmail(), hashed, req.getBiography());
        return new BasicRes<>(ReplyMessage.SUCCESS, ReplyMessage.REGISTER_SUCCESS);
    }

    public BasicRes<Map<String, Object>> login(LoginReq req) {
        User user = userDao.findByPhone(req.getPhone());
        if (user == null || !BCrypt.checkpw(req.getPassword(), user.getPassword())) {
            return new BasicRes<>(ReplyMessage.BAD_REQUEST, ReplyMessage.LOGIN_FAILED);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("userId",   user.getUserId());
        data.put("userName", user.getUserName());
        return new BasicRes<>(ReplyMessage.SUCCESS, ReplyMessage.LOGIN_SUCCESS, data);
    }
}
