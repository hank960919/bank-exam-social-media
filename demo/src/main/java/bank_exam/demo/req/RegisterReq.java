package bank_exam.demo.req;

import jakarta.validation.constraints.*;

public class RegisterReq {

    @NotBlank(message = "請輸入使用者名稱")
    @Size(max = 50, message = "使用者名稱不可超過 50 個字元")
    private String userName;

    @NotBlank(message = "請輸入手機號碼")
    @Pattern(regexp = "^09\\d{8}$", message = "手機號碼格式不正確（需為 09xxxxxxxx）")
    private String phone;

    @NotBlank(message = "請輸入 Email")
    @Email(message = "Email 格式不正確")
    private String email;

    @NotBlank(message = "請輸入密碼")
    @Size(min = 8, message = "密碼至少需要 8 個字元")
    private String password;

    private String biography;

    public String getUserName()  { return userName; }
    public void   setUserName(String userName)  { this.userName = userName; }
    public String getPhone()     { return phone; }
    public void   setPhone(String phone)        { this.phone = phone; }
    public String getEmail()     { return email; }
    public void   setEmail(String email)        { this.email = email; }
    public String getPassword()  { return password; }
    public void   setPassword(String password)  { this.password = password; }
    public String getBiography() { return biography; }
    public void   setBiography(String biography){ this.biography = biography; }
}
