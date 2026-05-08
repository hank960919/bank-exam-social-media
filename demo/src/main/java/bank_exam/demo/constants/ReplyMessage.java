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

    public static final String SUCCESS_MSG       = "成功";
    public static final String REGISTER_SUCCESS  = "註冊成功";
    public static final String LOGIN_SUCCESS     = "登入成功";
    public static final String OTP_SENT_MSG     = "驗證碼已寄至你的 Email";
    public static final String OTP_INVALID      = "驗證碼無效或已過期";
    public static final String LOGOUT_SUCCESS    = "登出成功";
    public static final String PHONE_EXISTS      = "此手機號碼已被註冊";
    public static final String LOGIN_FAILED      = "手機號碼或密碼錯誤";
    public static final String NOT_LOGGED_IN     = "請先登入";
    public static final String NO_PERMISSION     = "你沒有權限執行此操作";
    public static final String POST_NOT_FOUND    = "找不到此貼文";
    public static final String POST_CREATED      = "貼文發布成功";
    public static final String POST_UPDATED      = "貼文更新成功";
    public static final String POST_DELETED      = "貼文刪除成功";
    public static final String COMMENT_CREATED   = "留言新增成功";
    public static final String SERVER_ERROR_MSG  = "伺服器發生錯誤，請稍後再試";
}
