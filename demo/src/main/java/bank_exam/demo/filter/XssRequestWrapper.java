package bank_exam.demo.filter;

import bank_exam.demo.utils.XssUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

public class XssRequestWrapper extends HttpServletRequestWrapper {

    public XssRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    @Override
    public String getParameter(String name) {
        return XssUtils.sanitize(super.getParameter(name));
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (values == null) return null;
        for (int i = 0; i < values.length; i++) {
            values[i] = XssUtils.sanitize(values[i]);
        }
        return values;
    }

    private static final java.util.Set<String> SKIP_HEADERS = java.util.Set.of(
            "content-type", "accept", "authorization", "cookie", "host",
            "origin", "referer", "user-agent"
    );

    @Override
    public String getHeader(String name) {
        if (name != null && SKIP_HEADERS.contains(name.toLowerCase())) {
            return super.getHeader(name);
        }
        return XssUtils.sanitize(super.getHeader(name));
    }
}
