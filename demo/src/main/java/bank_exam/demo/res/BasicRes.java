package bank_exam.demo.res;

public class BasicRes<T> {

    private int    code;
    private String message;
    private T      data;

    public BasicRes(int code, String message) {
        this.code    = code;
        this.message = message;
    }

    public BasicRes(int code, String message, T data) {
        this.code    = code;
        this.message = message;
        this.data    = data;
    }

    public int    getCode()    { return code; }
    public String getMessage() { return message; }
    public T      getData()    { return data; }
}
