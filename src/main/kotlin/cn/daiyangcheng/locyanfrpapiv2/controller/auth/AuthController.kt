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

package cn.daiyangcheng.locyanfrpapiv2.controller.auth

import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.LimitType
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.TokenType
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.UserType
import cn.daiyangcheng.locyanfrpapiv2.repository.redis.type.EmailCodeType
import cn.daiyangcheng.locyanfrpapiv2.repository.redis.type.LoginTokenType
import cn.daiyangcheng.locyanfrpapiv2.service.*
import cn.daiyangcheng.locyanfrpapiv2.utils.EmailCodeActions
import cn.daiyangcheng.locyanfrpapiv2.utils.PermissionUtils.Companion.hasBanned
import cn.daiyangcheng.locyanfrpapiv2.utils.StringUtils
import cn.daiyangcheng.locyanfrpapiv2.utils.response.JsonResponse
import jakarta.annotation.Resource
import org.apache.commons.codec.digest.DigestUtils
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.Instant
import java.util.*

@RestController
class AuthController {

    private val builder = JsonResponse()

    @Resource
    private lateinit var userService: UserService
    @Resource
    private lateinit var loginTokenService: LoginTokenService
    @Resource
    private lateinit var emailCodeService: EmailCodeService
    @Resource
    private lateinit var tokenService: TokenService
    @Resource
    private lateinit var limitsService: LimitsService

    @Autowired
    private lateinit var passwordEncoder: PasswordEncoder

    @Value("\${config.regex.username}")
    private lateinit var regexUsername: String

    @Value("\${config.regex.email}")
    private lateinit var regexEmail: String

    /**
     * 登录
     * @param username 用户名
     * @param password 密码
     */
    @PostMapping("/auth/login")
    fun login(
        @RequestParam("username") username: String,
        @RequestParam("password") password: String,
        @RequestHeader("User-Agent") ua: String,
    ): ResponseEntity<Map<String, Any?>> {
        // 根据用户名查询
        var userInfo: UserType? = userService.findByUsername(username)
        if (userInfo == null) userInfo = userService.findByEmail(username)
        if (userInfo == null) return builder.forbidden("This user is unregistered")

        val hasBanned = hasBanned(userInfo)
            ?: return builder.exception("Server Error: Invalid user status, please contact admin for help!")
        if (hasBanned) return builder.forbidden("This user is banned")

        val token: String
        if (passwordEncoder.matches(password, userInfo.password)) {
            // 通过就生成Token
            token = "WE_" + UUID.randomUUID()
            var limits: LimitType? = limitsService.findByUserId(userInfo.id)

            // 傻逼了，忘记加 Limits 表了
            if (limits == null) {
                val limitType = LimitType(null, userInfo.id, 1280, 1280)
                limits = limitType
                limitsService.add(limitType)
            }

            val frpToken: TokenType = tokenService.findByUserId(userInfo.id)
            var loginTokenType: LoginTokenType? = loginTokenService.findByUserIdAndUserAgent(userInfo.id, ua)
            if (loginTokenType == null) {
                // 为空就新建一个
                loginTokenType = LoginTokenType(token, userInfo.id, ua)
                loginTokenService.add(loginTokenType)
            } else {
                // 不为空就改掉 token
                loginTokenType.id = token
                loginTokenService.update(loginTokenType)
            }
            val rs: MutableMap<String, Any?> = HashMap()
            rs["username"] = userInfo.username
            rs["id"] = userInfo.id
            rs["email"] = userInfo.email
            rs["token"] = token
            rs["inbound"] = limits.inbound
            rs["outbound"] = limits.outbound
            rs["frp_token"] = frpToken.token
            rs["avatar"] = "https://cravatar.com/avatar/" + StringUtils.md5Hex(userInfo.email)
            rs["traffic"] = userInfo.traffic
            rs["reg_time"] = userInfo.regtime
            rs["group"] = userInfo.group
            return builder.success(rs)
        } else {
            return builder.forbidden("The password is incurred")
        }
    }

    @PostMapping("/auth/register")
    fun register(
        @RequestParam("username") username: String,
        @RequestParam("password") password: String,
        @RequestParam("email") email: String,
        @RequestParam("verify_code") verifyCode: String,
    ): ResponseEntity<Map<String, Any?>>? {
        if (!StringUtils.matchRegex(regexUsername, username)) return builder.badRequest("Invalid username format.")
        if (!StringUtils.matchRegex(regexEmail, email)) return builder.badRequest("Invalid email format.")

        var userInfo: UserType? = userService.findByUsername(username)

        if (userInfo != null) {
            return builder.forbidden("This username is already exists.")
        }

        userInfo = userService.findByEmail(email)

        if (userInfo != null) {
            return builder.forbidden("This email is already exists.")
        }

        val emailCodeInfo: List<EmailCodeType> = emailCodeService.getEmailCodes(email, EmailCodeActions.Register.action)

        if (emailCodeInfo.isEmpty()) {
            return builder.forbidden("Please get verify code first.")
        }

        val emailCode: EmailCodeType = emailCodeInfo.last()


        //        System.out.println(verifyInfo.getCode());
//        System.out.println(verify);
        if (emailCode.code != verifyCode) {
            return builder.forbidden("Incurred verify code.")
        }

        // 创建用户, Token 的实例化类
        var userType = UserType(
            null,
            username,
            passwordEncoder.encode(password),
            email,
            "4096",
            -1,
            "default",
            Instant.now().toString(),
            "0",
            0.0,
            "",
            "0"
        )

        // 保存用户
        userType = userService.save(userType)

        val tokenType = TokenType(
            null,
            userType.id,
            DigestUtils.sha1Hex(username + email + Instant.now().toString()).substring(0, 32),
            "0"
        )
        val limitType = LimitType(null, userType.id, 1280, 1280)

        // 加入 Token
        tokenService.save(tokenType)

        // 删除留存的验证码
        emailCodeService.delete(emailCode.id)
        limitsService.add(limitType)
        val rs: HashMap<String, Any> = HashMap()
        return builder.success(rs)
    }

}
