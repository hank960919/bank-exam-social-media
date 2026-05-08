package bank_exam.demo.controller;

import bank_exam.demo.constants.ReplyMessage;
import bank_exam.demo.req.LoginReq;
import bank_exam.demo.req.RegisterReq;
import bank_exam.demo.res.BasicRes;
import bank_exam.demo.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<BasicRes<Void>> register(@Valid @RequestBody RegisterReq req) {
        BasicRes<Void> res = userService.register(req);
        return ResponseEntity.status(res.getCode()).body(res);
    }

    @PostMapping("/login")
    public ResponseEntity<BasicRes<Map<String, Object>>> login(
            @Valid @RequestBody LoginReq req,
            HttpSession session) {

        BasicRes<Map<String, Object>> res = userService.login(req);
        if (res.getCode() == ReplyMessage.SUCCESS) {
            session.setAttribute("userId",   res.getData().get("userId"));
            session.setAttribute("userName", res.getData().get("userName"));
        }
        return ResponseEntity.status(res.getCode()).body(res);
    }

    @PostMapping("/logout")
    public ResponseEntity<BasicRes<Void>> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(new BasicRes<>(ReplyMessage.SUCCESS, ReplyMessage.LOGOUT_SUCCESS));
    }
}
