package bank_exam.demo.utils;

public class XssUtils {

    public static String sanitize(String input) {
        if (input == null) return null;
        return input
                .replace("&",  "&amp;")
                .replace("<",  "&lt;")
                .replace(">",  "&gt;")
                .replace("\"", "&quot;")
                .replace("'",  "&#x27;");
        // '/' 不替換 — 不是 XSS 危險字元，且替換會破壞 Content-Type 等 HTTP header
    }
}
