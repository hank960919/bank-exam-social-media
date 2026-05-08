package bank_exam.demo.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private static final java.util.Set<String> PUBLIC_GET_PATHS = java.util.Set.of(
            "/api/posts"
    );

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        // Allow GET requests to public read endpoints without login
        String method = request.getMethod();
        String path   = request.getRequestURI();
        if ("GET".equalsIgnoreCase(method)
                && (PUBLIC_GET_PATHS.contains(path) || path.matches("/api/posts/\\d+/comments"))) {
            return true;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"code\":401,\"message\":\"Please login first\"}"
            );
            return false;
        }
        return true;
    }
}
