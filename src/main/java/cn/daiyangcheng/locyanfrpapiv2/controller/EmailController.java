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

package cn.daiyangcheng.locyanfrpapiv2.controller;

import cn.daiyangcheng.locyanfrpapiv2.annotation.NeedAuthentication;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.UserType;
import cn.daiyangcheng.locyanfrpapiv2.service.EmailCodeService;
import cn.daiyangcheng.locyanfrpapiv2.service.UserService;
import cn.daiyangcheng.locyanfrpapiv2.utils.EmailCodeActions;
import cn.daiyangcheng.locyanfrpapiv2.utils.response.JsonResponse;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class EmailController {

    private final JsonResponse builder = new JsonResponse();

    @Resource
    private UserService userService;
    @Resource
    private EmailCodeService emailCodeService;

    @GetMapping("/email/register")
    public ResponseEntity<Map<String, Object>> registerCode(@RequestParam("email") String email) {
        return emailCodeService.send(email, EmailCodeActions.Register);
    }

    @NeedAuthentication
    @GetMapping("/email/email")
    public ResponseEntity<Map<String, Object>> resetEmailCode(
            @RequestParam("user_id") long userId,
            @RequestParam("email") String email
    ) {
        UserType user = userService.findById(userId);
        if (user == null) return builder.notFound("User not found.");

        if (user.getEmail().equals(email)) return builder.forbidden("The new email is the same as the old email.");

        return emailCodeService.send(email, EmailCodeActions.UpdateEmail);
    }

    @GetMapping("/email/password")
    public ResponseEntity<Map<String, Object>> resetPasswordCode(
            @RequestParam(value = "user") String userVal
    ) {
        UserType user = userService.findByUsername(userVal);
        if (user == null) user = userService.findByEmail(userVal);
        if (user == null) return builder.notFound("User not found.");
        return emailCodeService.send(user.getEmail(), EmailCodeActions.ResetPassword);
    }

}