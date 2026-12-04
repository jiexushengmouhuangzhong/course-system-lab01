package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.service.CourseService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/api/courses")
public class CourseServlet extends HttpServlet {
    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if (!hasStudentSession(request)) {
                JsonResponse.error(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "UNAUTHORIZED", "请先登录");
                return;
            }
            String data = JsonResponse.courses(service.getAvailableCourses());
            JsonResponse.send(response, HttpServletResponse.SC_OK, "SUCCESS", "查询成功", data);
        } catch (RuntimeException failure) {
            log("处理课程查询失败：" + failure.getClass().getSimpleName());
            JsonResponse.internalError(response);
        }
    }

    private static boolean hasStudentSession(HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            return session != null
                && session.getAttribute("studentId") instanceof String studentId
                && !studentId.isEmpty();
        } catch (IllegalStateException ignored) {
            return false;
        }
    }
}
