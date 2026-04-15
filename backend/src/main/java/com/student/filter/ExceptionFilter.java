package com.student.filter;

import com.google.gson.Gson;
import com.student.common.Result;
import com.student.exception.BusinessException;
import com.student.exception.ValidationException;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * 全局异常处理过滤器
 */
@WebFilter("/*")
public class ExceptionFilter implements Filter {
    private static final Logger logger = LoggerFactory.getLogger(ExceptionFilter.class);
    private static final Gson gson = new Gson();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        try {
            chain.doFilter(request, response);
        } catch (ValidationException e) {
            logger.warn("参数验证失败: {} - {}", req.getRequestURI(), e.getMessage());
            writeErrorResponse(resp, e.getCode(), e.getMessage());
        } catch (BusinessException e) {
            logger.warn("业务异常: {} - {}", req.getRequestURI(), e.getMessage());
            writeErrorResponse(resp, e.getCode(), e.getMessage());
        } catch (Exception e) {
            logger.error("系统异常: {} - {}", req.getRequestURI(), e.getMessage(), e);
            writeErrorResponse(resp, 500, "系统繁忙，请稍后重试");
        }
    }

    private void writeErrorResponse(HttpServletResponse response, int code, String message) throws IOException {
        if (!response.isCommitted()) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(code >= 400 && code < 600 ? code : 500);
            PrintWriter out = response.getWriter();
            out.print(gson.toJson(Result.error(code, message)));
            out.flush();
        }
    }
}
