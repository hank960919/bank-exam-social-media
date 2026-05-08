package bank_exam.demo.constants;

public class ReplyMessage {

    public static final int SUCCESS     = 200;
    public static final int OTP_SENT   = 202;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN  = 403;
    public static final int NOT_FOUND  = 404;
    public static final int CONFLICT   = 409;
    public static final int SERVER_ERROR = 500;

    public static final String SUCCESS_MSG       = "Success";
    public static final String REGISTER_SUCCESS  = "Registration successful";
    public static final String LOGIN_SUCCESS     = "Login successful";
    public static final String OTP_SENT_MSG     = "Verification code sent to your email";
    public static final String OTP_INVALID      = "Invalid or expired verification code";
    public static final String LOGOUT_SUCCESS    = "Logout successful";
    public static final String PHONE_EXISTS      = "Phone number already registered";
    public static final String LOGIN_FAILED      = "Invalid phone number or password";
    public static final String NOT_LOGGED_IN     = "Please login first";
    public static final String NO_PERMISSION     = "You don't have permission to perform this action";
    public static final String POST_NOT_FOUND    = "Post not found";
    public static final String POST_CREATED      = "Post created successfully";
    public static final String POST_UPDATED      = "Post updated successfully";
    public static final String POST_DELETED      = "Post deleted successfully";
    public static final String COMMENT_CREATED   = "Comment added successfully";
    public static final String SERVER_ERROR_MSG  = "Internal server error";
}
