package com.student.log;

import com.student.common.PageRequest;
import com.student.common.Result;
import com.student.servlet.BaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 操作日志Servlet
 */
public class LogServlet extends BaseServlet {
    private final OperationLogService operationLogService = new OperationLogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        if ("list".equals(action)) {
            doList(request, response);
        } else {
            writeError(response, "未知操作");
        }
    }

    private void doList(HttpServletRequest request, HttpServletResponse response) throws IOException {
        PageRequest pageRequest = getPageRequest(request);
        Result<?> result = operationLogService.list(pageRequest);
        writeJson(response, result);
    }
}
