package bank_exam.demo.req;

import jakarta.validation.constraints.*;

public class RegisterReq {

    @NotBlank(message = "User name is required")
    @Size(max = 50, message = "User name must not exceed 50 characters")
    private String userName;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^09\\d{8}$", message = "Phone must be a valid Taiwan mobile number (09xxxxxxxx)")
    private String phone;

    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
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
