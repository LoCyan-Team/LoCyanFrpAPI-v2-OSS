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

package cn.daiyangcheng.locyanfrpapiv2.aspect;

import cn.daiyangcheng.locyanfrpapiv2.exception.UnauthorizedException;
import cn.daiyangcheng.locyanfrpapiv2.utils.RequestProcessUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 身份验证切面处理
 */
@Slf4j
@Aspect
@Component
public class AuthAspect {

    @Resource
    private RequestProcessUtils requestProcessUtils;

    @Pointcut("@annotation(cn.daiyangcheng.locyanfrpapiv2.annotation.NeedAuthentication)")
    public void needAuthenticationMethods() {}

    @Around("needAuthenticationMethods()")
    public Object doAuth(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();

        // 获取请求
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        assert attributes != null;
        HttpServletRequest request = attributes.getRequest();

        // 请求参数
        String requestUserId = request.getParameter("user_id");
        String bearerToken = request.getHeader("Authorization");

        log.debug("user_id = {}, token = {}", requestUserId, bearerToken);

        if (requestUserId == null) throw new UnauthorizedException(null);
        if (bearerToken == null) throw new UnauthorizedException(null);
        long userId;
        try {
            userId = Long.parseLong(requestUserId);
        } catch (NumberFormatException e) {
            throw new UnauthorizedException("Authentication data type mismatch.");
        }
        if (!requestProcessUtils.auth(
                userId, bearerToken,
                null,
                signature.getDeclaringType(),
                signature.getMethod()
        )) throw new UnauthorizedException(null);
        return joinPoint.proceed();
    }
}
