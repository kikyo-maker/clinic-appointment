package com.grad.clinic.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e, HttpServletResponse response) {
        int code = e.getCode() == null ? 500 : e.getCode();
        int httpStatus = (code == 401 || code == 403) ? code : 500;
        response.setStatus(httpStatus);
        return Result.error(code, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e, HttpServletResponse response) {
        e.printStackTrace();
        response.setStatus(500);
        return Result.error("系统异常：" + e.getMessage());
    }
}
