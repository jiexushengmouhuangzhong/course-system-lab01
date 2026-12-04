package edu.course.controller;

import edu.course.model.Course;
import edu.course.model.Student;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.StringJoiner;

final class JsonResponse {
    private JsonResponse() {}

    static void send(HttpServletResponse response, int status, String code, String message, String data)
            throws IOException {
        String body = "{\"code\":" + quote(code)
            + ",\"message\":" + quote(message)
            + ",\"data\":" + data + "}";
        response.setStatus(status);
        response.setContentType("application/json; charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write(body);
    }

    static void error(HttpServletResponse response, int status, String code, String message)
            throws IOException {
        send(response, status, code, message, "null");
    }

    static void internalError(HttpServletResponse response) throws IOException {
        if (!response.isCommitted()) {
            response.resetBuffer();
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR", "服务器内部错误");
        }
    }

    static String student(Student student) {
        return "{\"studentId\":" + quote(student.studentId())
            + ",\"studentName\":" + quote(student.studentName()) + "}";
    }

    static String courses(List<Course> courses) {
        StringJoiner json = new StringJoiner(",", "[", "]");
        for (Course course : courses) {
            json.add("{\"courseId\":" + quote(course.courseId())
                + ",\"courseName\":" + quote(course.courseName())
                + ",\"teacherName\":" + quote(course.teacherName())
                + ",\"credits\":" + course.credits()
                + ",\"capacity\":" + course.capacity()
                + ",\"remaining\":" + course.remaining() + "}");
        }
        return json.toString();
    }

    private static String quote(String value) {
        StringBuilder json = new StringBuilder("\"");
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (character == '"' || character == '\\') {
                json.append('\\').append(character);
            } else if (character < 0x20) {
                json.append(String.format("\\u%04x", (int) character));
            } else {
                json.append(character);
            }
        }
        return json.append('"').toString();
    }
}
