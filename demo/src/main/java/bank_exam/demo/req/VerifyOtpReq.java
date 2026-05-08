package bank_exam.demo.req;

import jakarta.validation.constraints.NotBlank;

public class VerifyOtpReq {

    @NotBlank(message = "Phone number is required")
    private String phone;

    @NotBlank(message = "Verification code is required")
    private String otp;

    public String getPhone() { return phone; }
    public void   setPhone(String phone) { this.phone = phone; }
    public String getOtp()   { return otp; }
    public void   setOtp(String otp)     { this.otp = otp; }
}
