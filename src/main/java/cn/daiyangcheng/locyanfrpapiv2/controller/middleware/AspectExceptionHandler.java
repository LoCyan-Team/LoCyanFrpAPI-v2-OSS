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

import cn.daiyangcheng.locyanfrpapiv2.exception.UnauthorizedException;
import cn.daiyangcheng.locyanfrpapiv2.utils.response.JsonResponse;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@Order(1)
@RestControllerAdvice
public class AspectExceptionHandler {

    private final JsonResponse builder = new JsonResponse();

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Map<String, Object>> onUnauthorizedException(UnauthorizedException ex) {
        if (ex.getMessage() == null) return builder.unauthorized();
        else return builder.unauthorized(ex.getMessage());
    }

}
