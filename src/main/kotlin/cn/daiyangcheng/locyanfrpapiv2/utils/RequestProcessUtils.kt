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

package cn.daiyangcheng.locyanfrpapiv2.utils

import cn.daiyangcheng.locyanfrpapiv2.repository.redis.type.LoginTokenType
import cn.daiyangcheng.locyanfrpapiv2.service.LoginTokenService
import jakarta.annotation.Resource
import org.springframework.stereotype.Component
import java.lang.reflect.Method

@Component
class RequestProcessUtils {

    @Resource
    private lateinit var loginTokenService: LoginTokenService
    @Resource
    private lateinit var loginTokenUtils: LoginTokenUtils

    /**
     * 检查用户名是否通过对应 Token 授权
     * 请注意，只能填入一个 Token
     *
     * @param userId  用户 ID
     * @param bearToken Bearer Token
     * @param token     Token
     */
    fun auth(
        userId: Long,
        bearToken: String? = null,
        token: String? = null,
        clazzX: Class<*>? = null,
        methodX: Method? = null,
    ): Boolean {
        val stackTrace = Thread.currentThread().stackTrace
        val caller: StackTraceElement? = stackTrace[2]

        val clazz: Class<*> = clazzX ?: Class.forName(caller?.className)

        var method: Method? = null
        if (methodX != null) method = methodX
        else for (declaredMethod in clazz.declaredMethods) {
            if (declaredMethod.name.equals(caller?.methodName)) {
                method = declaredMethod
                break
            }
        }

        if (method == null) throw NoSuchElementException("Method \"${caller?.methodName}\" not found.")

        if (bearToken != null && token != null) throw UnsupportedOperationException("Please provide one token value only!")

        val tokenVal: String? = if (bearToken != null) loginTokenUtils.fromBearerToken(bearToken)
        else token ?: throw IllegalArgumentException("Please provide a token!")

        if (tokenVal != null) {
            if (tokenVal.startsWith("WE_")) {
                val loginTokenType: LoginTokenType = loginTokenService.findByToken(tokenVal) ?: return false
                // 存在则判断用户名是否一致
                 return loginTokenType.userId == userId
            } else return false
        }
        return false
    }

}