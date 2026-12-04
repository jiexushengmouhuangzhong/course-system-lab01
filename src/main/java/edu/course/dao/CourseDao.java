package edu.course.dao;

import edu.course.model.Course;
import edu.course.model.StudentAccount;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class CourseDao {
    private static final String FIND_STUDENT = """
        SELECT student_id, student_name, password
          FROM course_lab.student_account
         WHERE student_id COLLATE "C" = ?
        """;
    private static final String FIND_COURSES = """
        SELECT course_id, course_name, teacher_name, credits, capacity, remaining
          FROM course_lab.course
         ORDER BY course_id COLLATE "C"
        """;

    public CourseDao() {}

    public StudentAccount findStudentById(String studentId) {
        if (studentId == null || studentId.isEmpty()) {
            return null;
        }
        try (Connection connection = connect();
             PreparedStatement query = connection.prepareStatement(FIND_STUDENT)) {
            query.setString(1, studentId);
            try (ResultSet rows = query.executeQuery()) {
                if (!rows.next()) {
                    return null;
                }
                return new StudentAccount(
                    rows.getString("student_id"),
                    rows.getString("student_name"),
                    rows.getString("password")
                );
            }
        } catch (SQLException failure) {
            throw databaseFailure("查询学生账号", failure);
        }
    }

    public List<Course> findAllCourses() {
        List<Course> courses = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement query = connection.prepareStatement(FIND_COURSES);
             ResultSet rows = query.executeQuery()) {
            while (rows.next()) {
                courses.add(new Course(
                    rows.getString("course_id"),
                    rows.getString("course_name"),
                    rows.getString("teacher_name"),
                    rows.getInt("credits"),
                    rows.getInt("capacity"),
                    rows.getInt("remaining")
                ));
            }
        } catch (SQLException failure) {
            throw databaseFailure("查询全部课程", failure);
        }
        return List.copyOf(courses);
    }

    private static Connection connect() throws SQLException {
        String url = System.getenv("COURSE_DB_URL");
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("未设置 COURSE_DB_URL");
        }

        Properties settings = new Properties();
        String username = System.getenv("COURSE_DB_USER");
        String password = System.getenv("COURSE_DB_PASSWORD");
        if (username != null) {
            settings.setProperty("user", username);
        }
        if (password != null) {
            settings.setProperty("password", password);
        }
        try {
            // WAR 内的驱动由 Web 应用类加载器加载。
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException failure) {
            throw new IllegalStateException("缺少 PostgreSQL JDBC 驱动");
        }
        return DriverManager.getConnection(url, settings);
    }

    private static IllegalStateException databaseFailure(String operation, SQLException failure) {
        return new IllegalStateException(operation + "失败，SQLState=" + failure.getSQLState());
    }
}
