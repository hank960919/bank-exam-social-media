package bank_exam.demo.req;

import jakarta.validation.constraints.NotBlank;

public class LoginReq {

    @NotBlank(message = "請輸入手機號碼")
    private String phone;

    @NotBlank(message = "請輸入密碼")
    private String password;

    public String getPhone()    { return phone; }
    public void   setPhone(String phone)       { this.phone = phone; }
    public String getPassword() { return password; }
    public void   setPassword(String password) { this.password = password; }
}
