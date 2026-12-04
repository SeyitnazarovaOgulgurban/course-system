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
    private static final long serialVersionUID = 1L;
    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if (!isLoggedIn(request)) {
                JsonResponse.error(response, 401, "UNAUTHORIZED", "请先登录");
                return;
            }
            JsonResponse.courses(response, service.getAvailableCourses());
        } catch (RuntimeException ex) {
            getServletContext().log("Course query failed internally (" + ex.getClass().getSimpleName() + ")");
            if (!response.isCommitted()) {
                JsonResponse.error(response, 500, "INTERNAL_ERROR", "服务器内部错误");
            }
        }
    }

    private static boolean isLoggedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || request.isRequestedSessionIdFromURL()) {
            return false;
        }
        try {
            Object studentId = session.getAttribute("studentId");
            return studentId instanceof String id && !id.isBlank();
        } catch (IllegalStateException ignored) {
            return false;
        }
    }
}
