/*
 * Copyright (c) 2023. 杭州樱芸网络科技有限公司
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package cn.daiyangcheng.locyanfrpapiv2.controller.middleware;

import cn.daiyangcheng.locyanfrpapiv2.utils.response.JsonResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;

/**
 * @author 夏沫花火zzz🌙 <ami@muska.zip>
 * 全局错误响应处理
 */
@Slf4j
@Order(2)
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final JsonResponse builder = new JsonResponse();

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> onHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException ex) {
        return builder.badRequest("Method \"" + ex.getMethod() + "\" is not supported on this endpoint.");
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<Map<String, Object>> onNoResourceOrHandlerFoundException() {
        return builder.notFound();
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> onMissingServletRequestParameterException(MissingServletRequestParameterException ex) {
        return builder.badRequest("Required parameter \"" + ex.getParameterName() + "\" is not provided!");
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<Map<String, Object>> onMissingRequestHeaderException(MissingRequestHeaderException ex) {
        return builder.badRequest("Required request header \"" + ex.getHeaderName() + "\" is not provided!");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> onMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        return builder.badRequest("Parameter \"" + ex.getParameter().getParameterName() + "\" type mismatch. Expected " + ex.getRequiredType() + ".");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> onIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("Illegal argument access happened: ", ex);
        return builder.imATeapot();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> onException(HttpServletRequest req, Exception ex) {
        // 输出到日志
        log.error("Got an exception while process request: {}", req.getRequestURI(), ex);

        return builder.exception();
    }
}
