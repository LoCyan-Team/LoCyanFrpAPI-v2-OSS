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
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.*;
import cn.daiyangcheng.locyanfrpapiv2.repository.redis.type.EmailCodeType;
import cn.daiyangcheng.locyanfrpapiv2.repository.redis.type.LoginTokenType;
import cn.daiyangcheng.locyanfrpapiv2.service.*;
import cn.daiyangcheng.locyanfrpapiv2.utils.EmailCodeActions;
import cn.daiyangcheng.locyanfrpapiv2.utils.LoginTokenUtils;
import cn.daiyangcheng.locyanfrpapiv2.utils.RequestProcessUtils;
import cn.daiyangcheng.locyanfrpapiv2.utils.response.JsonResponse;
import jakarta.annotation.Resource;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@RestController
public class UserController {

    private final JsonResponse builder = new JsonResponse();

    @Resource
    private UserService userService;
    @Resource
    private LoginTokenUtils loginTokenUtils;
    @Resource
    private RequestProcessUtils requestProcessUtils;
    @Resource
    private PasswordEncoder passwordEncoder;
    @Resource
    private LoginTokenService loginTokenService;
    @Resource
    private LimitsService limitsService;
    @Resource
    private TokenService tokenService;
    @Resource
    private EmailCodeService emailCodeService;

    @NeedAuthentication
    @GetMapping("/user/info")
    public ResponseEntity<Map<String, Object>> info(@RequestParam("user_id") long userId) {
        Map<String, Object> data = new HashMap<>();
        UserType userInfo = userService.findById(userId);
        if (userInfo == null) return builder.notFound("User not found.");
        LimitType limitType = limitsService.findByUserId(userId);
        if (limitType == null)
            return builder.exception("Internal Server Error, should limits exists, but we can not find it, please contact admin for help!");
        long inbound;
        long outbound;
        inbound = limitType.getInbound();
        outbound = limitType.getOutbound();
        data.put("id", userInfo.getId());
        data.put("username", userInfo.getUsername());
        data.put("email", userInfo.getEmail());
        data.put("traffic", userInfo.getTraffic());
        data.put("qq_social_id", userInfo.getQqSocialUid());
        data.put("reg_time", userInfo.getRegtime());
        data.put("inbound", inbound);
        data.put("outbound", outbound);
        return builder.success(data);
    }

//    @GetMapping("/user/token")
//    public ResponseEntity<Map<String, Object>> checkToken(@RequestHeader("Authorization") String bearerToken) {
//        LoginTokenType loginToken = loginTokenService.findByToken(loginTokenUtils.fromBearerToken(bearerToken));
//        if (loginToken == null) return builder.unauthorized("Login token not found.");
//
//        long userId = loginToken.getUserId();
//        UserType user = userService.findById(userId);
//
//        Map<String, Object> rs = new HashMap<>();
//        rs.put("id", user.getId());
//        rs.put("username", user.getUsername());
//        rs.put("email", user.getEmail());
//        return builder.success(rs);
//    }

    @NeedAuthentication
    @GetMapping("/user/frp/token")
    public ResponseEntity<Map<String, Object>> frpToken(@RequestParam("user_id") long userId) {
        TokenType tokenType = tokenService.findByUserId(userId);
        if (tokenType == null) return builder.notFound("Token not found.");
        Map<String, Object> rs = new HashMap<>();
        rs.put("frp_token", tokenType.getToken());
        return builder.success(rs);
    }

    @NeedAuthentication
    @DeleteMapping("/user/token/all")
    public ResponseEntity<Map<String, Object>> resetAllToken(@RequestParam("user_id") long userId) {
        List<LoginTokenType> loginTokenTypeList = loginTokenService.findByUserId(userId);
        if (loginTokenTypeList == null) {
            // 无 Token, 已全部删除
            return builder.success();
        }
        for (LoginTokenType loginTokenType : loginTokenTypeList) {
            loginTokenService.delete(loginTokenType);
        }
        return builder.success();
    }

    @NeedAuthentication
    @DeleteMapping("/user/token")
    public ResponseEntity<Map<String, Object>> resetSingleToken(
            @RequestParam("user_id") long userId,
            @RequestHeader("Authorization") String bearerToken
    ) {
        String token = loginTokenUtils.fromBearerToken(bearerToken);
        // Token 是唯一的, 找到后删除
        LoginTokenType loginTokenType = loginTokenService.findByToken(token);
        if (loginTokenType == null) {
            return builder.notFound("无法找到对应的 Token 记录");
        }
        loginTokenService.delete(loginTokenType);
        return builder.success();
    }

    @PostMapping("/user/password")
    public ResponseEntity<Map<String, Object>> userResetPassword(
            @RequestParam(value = "user_id", required = false) Long userId,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam("new_password") String newPassword,
            @RequestParam(value = "old_password", required = false) String oldPassword,
            @RequestParam(value = "verify_code", required = false) String verifyCode,
            @RequestHeader(value = "Authorization", required = false) String bearerToken
    ) {
        UserType userType;
        if (userId != null) {
            userType = userService.findById(userId);
        } else if (email != null) {
            userType = userService.findByEmail(email);
        } else {
            return builder.badRequest("Please provide only \"user_id\" or \"email\" parameter.");
        }
        if (userType == null) return builder.notFound("User not found.");
        // 数据库中存储的原密码
        String databaseOldPassword = userType.getPassword();

        if (oldPassword != null) {
            if (bearerToken == null) return builder.forbidden("Please provide login token.");
            if (userId == null) return builder.unauthorized();
            if (!requestProcessUtils.auth(userId, bearerToken, null, null, null))
                return builder.unauthorized("Invalid token, or this token has no permission to do that.");
            if (!passwordEncoder.matches(oldPassword, databaseOldPassword)) {
                return builder.forbidden("Incorrect old password!");
            }
            // 对用户提供的新密码进行哈希加密
            String databaseNewPassword = passwordEncoder.encode(newPassword);
            userType.setPassword(databaseNewPassword);
            userService.save(userType);
            return builder.success();
        } else if (verifyCode != null) {
            List<EmailCodeType> emailCodes = emailCodeService.getEmailCodes(userType.getEmail(), EmailCodeActions.ResetPassword.getAction());
            if (emailCodes.isEmpty()) return builder.forbidden("Please get verify code first.");

            EmailCodeType codeInfo = emailCodes.getLast();
            // 校验过邮箱了这个不用再校验了
//            if (!codeInfo.getUsername().equals(username)) return builder.forbidden("You are not allowed to change other user's password.");
            if (!codeInfo.getCode().equals(verifyCode)) return builder.forbidden("Incorrect verify code.");

            // 对用户提供的新密码进行哈希加密
            String databaseNewPassword = passwordEncoder.encode(newPassword);
            userType.setPassword(databaseNewPassword);
            userService.save(userType);
            return builder.success();
        }
        return builder.badRequest();
    }

    @NeedAuthentication
    @PostMapping("/user/email")
    public ResponseEntity<Map<String, Object>> updateUserEmail(
            @RequestParam("user_id") long userId,
            @RequestParam("verify_code") String verifyCode
    ) {
        UserType userType = userService.findById(userId);
        EmailCodeType codeInfo = emailCodeService.getCodeInfo(verifyCode, EmailCodeActions.UpdateEmail.getAction());
        if (codeInfo == null) return builder.forbidden("Incorrect verify code.");

        // 校验过邮箱了这个不用再校验了
//        if (!codeInfo.getUsername().equals(username)) return builder.forbidden("You are not allowed to change other user's email.");
        if (!codeInfo.getCode().equals(verifyCode)) return builder.forbidden("Incorrect verify code.");

        userType.setEmail(codeInfo.getEmail());
        userService.save(userType);
        return builder.success();
    }

    @NeedAuthentication
    @PostMapping("/user/frp/token")
    public ResponseEntity<Map<String, Object>> resetFrpToken(
            @RequestParam("user_id") long userId
    ) {
        UserType userType = userService.findById(userId);
        TokenType tokenType = tokenService.findByUserId(userId);
        String frpToken = DigestUtils.sha1Hex(userType.getUsername() + userType.getEmail() + Instant.now().toString()).substring(0, 32);
        tokenType.setToken(frpToken);
        tokenService.save(tokenType);
        Map<String, Object> rs = new HashMap<>();
        rs.put("frp_token", frpToken);
        return builder.success(rs);
    }

    @NeedAuthentication
    @PostMapping("/user/traffic")
    public ResponseEntity<Map<String, Object>> resetTraffic(
            @RequestParam("user_id") long userId
    ) {
        UserType userType = userService.findById(userId);
        if (userType == null) {
            return builder.notFound("用户不存在");
        }

        // 使用 BigDecimal 防止溢出报错
        if (new BigDecimal(userType.getTraffic()).compareTo(BigDecimal.valueOf(10240)) < 0) {
            return builder.forbidden("流量小于 10G, 无法重置");
        }

        // 10G
        userType.setTraffic("10240");
        userService.save(userType);
        return builder.success();
    }

    @NeedAuthentication
    @GetMapping("/user/info/qq")
    public ResponseEntity<Map<String, Object>> qqInfo(@RequestParam("user_id") long userId) {
        UserType userInfo = userService.findById(userId);
        if (userInfo == null) return builder.notFound("User not found.");
        Map<String, Object> rs = new HashMap<>();
        if (userInfo.getQqSocialUid() == null || Objects.equals(userInfo.getQqSocialUid(), "")) {
            return builder.notFound("Account not found.");
        } else {
            return builder.success(rs);
        }
    }
}
