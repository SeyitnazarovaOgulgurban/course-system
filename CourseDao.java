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
    private static final String STUDENT_QUERY =
            "SELECT student_id, student_name, password FROM lab_student_accounts WHERE student_id = ?";
    private static final String COURSE_QUERY =
            "SELECT course_id, course_name, teacher_name, credits, capacity, remaining " +
            "FROM lab_courses ORDER BY course_id ASC";

    public CourseDao() {
        // The database is initialized separately from the application.
    }

    public StudentAccount findStudentById(String studentId) {
        if (studentId == null || studentId.isEmpty()) {
            return null;
        }
        try (Connection connection = connect();
             PreparedStatement query = connection.prepareStatement(STUDENT_QUERY)) {
            query.setString(1, studentId);
            try (ResultSet result = query.executeQuery()) {
                if (!result.next() || !studentId.equals(result.getString("student_id"))) {
                    return null;
                }
                return new StudentAccount(result.getString("student_id"),
                        result.getString("student_name"), result.getString("password"));
            }
        } catch (SQLException ex) {
            throw databaseFailure("Student lookup", ex);
        }
    }

    public List<Course> findAllCourses() {
        try (Connection connection = connect();
             PreparedStatement query = connection.prepareStatement(COURSE_QUERY);
             ResultSet result = query.executeQuery()) {
            List<Course> courses = new ArrayList<>();
            while (result.next()) {
                courses.add(new Course(result.getString("course_id"), result.getString("course_name"),
                        result.getString("teacher_name"), result.getInt("credits"),
                        result.getInt("capacity"), result.getInt("remaining")));
            }
            return List.copyOf(courses);
        } catch (SQLException ex) {
            throw databaseFailure("Course lookup", ex);
        }
    }

    private Connection connect() throws SQLException {
        String url = System.getenv("COURSE_DB_URL");
        String user = System.getenv("COURSE_DB_USER");
        String password = System.getenv("COURSE_DB_PASSWORD");
        if (url == null || url.isBlank() || user == null || user.isBlank() || password == null) {
            throw new IllegalStateException("Missing course database connection settings");
        }
        // The driver lives in WEB-INF/lib and must be loaded by this web application.
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("Course database driver is unavailable");
        }
        Properties properties = new Properties();
        properties.setProperty("user", user);
        properties.setProperty("password", password);
        return DriverManager.getConnection(url, properties);
    }

    private IllegalStateException databaseFailure(String operation, SQLException ex) {
        // Driver exception messages can contain the connection address or user name.
        return new IllegalStateException(operation + " failed (SQLState " + ex.getSQLState() + ")");
    }
}
