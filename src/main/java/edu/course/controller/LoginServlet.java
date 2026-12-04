package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.model.Student;
import edu.course.service.CourseService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {
    private static final String FORM_TYPE = "application/x-www-form-urlencoded";
    private static final int SESSION_TIMEOUT_SECONDS = 1800;
    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            request.setCharacterEncoding(StandardCharsets.UTF_8.name());
            invalidateSession(request);

            if (request.getQueryString() != null || !isForm(request.getContentType())) {
                invalidParameters(response);
                return;
            }

            String studentId = singleValue(request, "studentId");
            String password = singleValue(request, "password");
            if (studentId == null || password == null) {
                invalidParameters(response);
                return;
            }

            Student student = service.login(studentId, password);
            if (student == null) {
                JsonResponse.error(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "INVALID_CREDENTIALS", "学号或密码错误");
                return;
            }

            String data = JsonResponse.student(student);
            HttpSession session = request.getSession(true);
            session.setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);
            session.setAttribute("studentId", student.studentId());
            JsonResponse.send(response, HttpServletResponse.SC_OK, "SUCCESS", "登录成功", data);
        } catch (RuntimeException failure) {
            invalidateSession(request);
            log("处理登录请求失败：" + failure.getClass().getSimpleName());
            JsonResponse.internalError(response);
        }
    }

    private static void invalidateSession(HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
        } catch (IllegalStateException ignored) {
            // 会话可能已因过期或另一条请求而失效。
        }
    }

    private static boolean isForm(String contentType) {
        return contentType != null
            && FORM_TYPE.equalsIgnoreCase(contentType.split(";", 2)[0].trim());
    }

    private static String singleValue(HttpServletRequest request, String name) {
        String[] values = request.getParameterValues(name);
        if (values == null || values.length != 1 || values[0].isBlank()) {
            return null;
        }
        return values[0];
    }

    private static void invalidParameters(HttpServletResponse response) throws IOException {
        JsonResponse.error(response, HttpServletResponse.SC_BAD_REQUEST,
            "INVALID_PARAMETER", "学号和密码参数无效");
    }
}
