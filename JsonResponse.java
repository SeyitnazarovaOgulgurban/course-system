package edu.course.controller;

import edu.course.model.Course;
import edu.course.model.Student;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.StringJoiner;

final class JsonResponse {
    private JsonResponse() {}

    static void login(HttpServletResponse response, Student student) throws IOException {
        String data = "{\"studentId\":" + quote(student.studentId()) +
                ",\"studentName\":" + quote(student.studentName()) + "}";
        send(response, 200, "SUCCESS", "登录成功", data);
    }

    static void courses(HttpServletResponse response, List<Course> courses) throws IOException {
        StringJoiner array = new StringJoiner(",", "[", "]");
        for (Course course : courses) {
            array.add("{\"courseId\":" + quote(course.courseId()) +
                    ",\"courseName\":" + quote(course.courseName()) +
                    ",\"teacherName\":" + quote(course.teacherName()) +
                    ",\"credits\":" + course.credits() +
                    ",\"capacity\":" + course.capacity() +
                    ",\"remaining\":" + course.remaining() + "}");
        }
        send(response, 200, "SUCCESS", "查询成功", array.toString());
    }

    static void error(HttpServletResponse response, int status, String code, String message)
            throws IOException {
        send(response, status, code, message, "null");
    }

    private static void send(HttpServletResponse response, int status, String code,
                             String message, String data) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write("{\"code\":" + quote(code) + ",\"message\":" +
                quote(message) + ",\"data\":" + data + "}");
    }

    private static String quote(String value) {
        StringBuilder out = new StringBuilder(value.length() + 2).append('"');
        for (int index = 0; index < value.length(); index++) {
            char ch = value.charAt(index);
            switch (ch) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                default -> {
                    if (ch < 0x20 || Character.isSurrogate(ch)) {
                        out.append("\\u");
                        for (int shift = 12; shift >= 0; shift -= 4) {
                            out.append(Character.forDigit((ch >> shift) & 15, 16));
                        }
                    } else {
                        out.append(ch);
                    }
                }
            }
        }
        return out.append('"').toString();
    }
}
