package com.student.log;

import com.student.common.PageRequest;
import com.student.common.Result;
import com.student.user.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 操作日志服务层
 */
public class OperationLogService {
    private static final Logger logger = LoggerFactory.getLogger(OperationLogService.class);
    private final OperationLogDao logDao = new OperationLogDao();

    public Result<List<OperationLog>> list(PageRequest pageRequest) {
        List<OperationLog> list = logDao.findAll(pageRequest.getOffset(), pageRequest.getSize(), pageRequest.getKeyword());
        long total = logDao.count(pageRequest.getKeyword());
        return Result.<List<OperationLog>>success(list).total(total);
    }

    public void log(User user, String operation, String module, String detail, String ip) {
        try {
            OperationLog log = new OperationLog();
            if (user != null) {
                log.setUserId(user.getId());
                log.setUsername(user.getUsername());
            }
            log.setOperation(operation);
            log.setModule(module);
            log.setDetail(detail);
            log.setIp(ip);
            logDao.insert(log);
        } catch (Exception e) {
            logger.error("记录操作日志失败", e);
        }
    }
}
