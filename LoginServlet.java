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
import java.util.Map;

@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            invalidateExisting(request);
            request.setCharacterEncoding(StandardCharsets.UTF_8.name());
            if (request.getQueryString() != null || !isForm(request.getContentType())) {
                invalidParameters(response);
                return;
            }
            Map<String, String[]> form = request.getParameterMap();
            String studentId = request.getParameter("studentId");
            String password = request.getParameter("password");
            if (studentId == null || studentId.isBlank() || password == null || password.isBlank()
                    || form.values().stream().anyMatch(values -> values.length != 1)) {
                invalidParameters(response);
                return;
            }
            Student student = service.login(studentId, password);
            if (student == null) {
                JsonResponse.error(response, 401, "INVALID_CREDENTIALS", "学号或密码错误");
                return;
            }
            HttpSession session = request.getSession(true);
            session.setMaxInactiveInterval(1800);
            session.setAttribute("studentId", student.studentId());
            JsonResponse.login(response, student);
        } catch (RuntimeException ex) {
            invalidateExisting(request);
            getServletContext().log("Student login failed internally (" + ex.getClass().getSimpleName() + ")");
            if (!response.isCommitted()) {
                JsonResponse.error(response, 500, "INTERNAL_ERROR", "服务器内部错误");
            }
        }
    }

    private static boolean isForm(String contentType) {
        return contentType != null && contentType.split(";", 2)[0].trim()
                .equalsIgnoreCase("application/x-www-form-urlencoded");
    }

    private static void invalidParameters(HttpServletResponse response) throws IOException {
        JsonResponse.error(response, 400, "INVALID_PARAMETER", "学号和密码参数无效");
    }

    private static void invalidateExisting(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            try {
                session.invalidate();
            } catch (IllegalStateException ignored) {
                // An overlapping request may already have invalidated this session.
            }
        }
    }
}
