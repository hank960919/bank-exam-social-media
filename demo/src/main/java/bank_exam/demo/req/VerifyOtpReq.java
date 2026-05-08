package bank_exam.demo.req;

import jakarta.validation.constraints.NotBlank;

public class VerifyOtpReq {

    @NotBlank(message = "請輸入手機號碼")
    private String phone;

    @NotBlank(message = "請輸入驗證碼")
    private String otp;

    public String getPhone() { return phone; }
    public void   setPhone(String phone) { this.phone = phone; }
    public String getOtp()   { return otp; }
    public void   setOtp(String otp)     { this.otp = otp; }
}
