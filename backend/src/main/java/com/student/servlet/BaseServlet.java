package com.student.servlet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.student.common.PageRequest;
import com.student.common.Result;
import com.student.user.User;
import com.student.log.OperationLogService;
import com.student.util.StringUtil;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Servlet基类
 */
public abstract class BaseServlet extends HttpServlet {
    protected static final Gson gson = new GsonBuilder()
        .registerTypeAdapter(LocalDateTime.class, (com.google.gson.JsonSerializer<LocalDateTime>) 
            (src, typeOfSrc, context) -> new com.google.gson.JsonPrimitive(
                src.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))))
        .create();
    
    protected final OperationLogService logService = new OperationLogService();

    protected void writeJson(HttpServletResponse response, Object obj) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(obj));
        out.flush();
    }

    protected void writeSuccess(HttpServletResponse response) throws IOException {
        writeJson(response, Result.success());
    }

    protected void writeSuccess(HttpServletResponse response, Object data) throws IOException {
        writeJson(response, Result.success(data));
    }

    protected void writeError(HttpServletResponse response, String message) throws IOException {
        writeJson(response, Result.error(message));
    }

    protected User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null ? (User) session.getAttribute("user") : null;
    }

    protected String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    protected PageRequest getPageRequest(HttpServletRequest request) {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPage(StringUtil.parseInt(request.getParameter("page"), 1));
        pageRequest.setSize(StringUtil.parseInt(request.getParameter("size"), 10));
        pageRequest.setKeyword(request.getParameter("keyword"));
        return pageRequest;
    }

    protected Long getLongParam(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return StringUtil.isEmpty(value) ? null : StringUtil.parseLong(value, 0L);
    }

    protected Integer getIntParam(HttpServletRequest request, String name, Integer defaultValue) {
        String value = request.getParameter(name);
        return StringUtil.isEmpty(value) ? defaultValue : StringUtil.parseInt(value, defaultValue);
    }

    protected void log(HttpServletRequest request, String operation, String module, String detail) {
        User user = getCurrentUser(request);
        String ip = getClientIp(request);
        logService.log(user, operation, module, detail, ip);
    }
}
