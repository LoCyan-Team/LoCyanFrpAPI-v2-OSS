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

package cn.daiyangcheng.locyanfrpapiv2.utils.response

import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity

class JsonResponse {
    /**
     * 成功
     */
    fun success(): ResponseEntity<Map<String, Any?>> {
        return build(Response.OK)
    }

    /**
     * 成功
     * @param data 返回数据
     */
    fun success(data: Map<String, Any?>): ResponseEntity<Map<String, Any?>> {
        return build(Response.OK, data = data)
    }

    /**
     * 成功
     * @param message 返回消息
     */
    fun success(message: String): ResponseEntity<Map<String, Any?>> {
        return build(Response.OK, message)
    }

    /**
     * 成功
     * @param data 返回数据
     * @param message 返回消息
     */
    fun success(data: Map<String, Any?>, message: String): ResponseEntity<Map<String, Any?>> {
        return build(Response.OK, message, data)
    }

    /**
     * 未找到
     */
    fun notFound(): ResponseEntity<Map<String, Any?>> {
        return build(Response.NOT_FOUND)
    }

    /**
     * 未找到
     * @param data 返回数据
     */
    fun notFound(data: Map<String, Any?>): ResponseEntity<Map<String, Any?>> {
        return build(Response.NOT_FOUND, data = data)
    }

    /**
     * 未找到
     * @param message 返回消息
     */
    fun notFound(message: String): ResponseEntity<Map<String, Any?>> {
        return build(Response.NOT_FOUND, message)
    }

    /**
     * 未找到
     * @param data 返回数据
     * @param message 返回消息
     */
    fun notFound(data: Map<String, Any?>, message: String): ResponseEntity<Map<String, Any?>> {
        return build(Response.NOT_FOUND, message, data)
    }

    /**
     * 无效请求
     */
    fun badRequest(): ResponseEntity<Map<String, Any?>> {
        return build(Response.BAD_REQUEST)
    }

    /**
     * 无效请求
     * @param data 返回数据
     */
    fun badRequest(data: Map<String, Any?>): ResponseEntity<Map<String, Any?>> {
        return build(Response.BAD_REQUEST, data = data)
    }

    /**
     * 无效请求
     * @param message 返回消息
     */
    fun badRequest(message: String): ResponseEntity<Map<String, Any?>> {
        return build(Response.BAD_REQUEST, message)
    }

    /**
     * 无效请求
     * @param data 返回数据
     * @param message 返回消息
     */
    fun badRequest(data: Map<String, Any?>, message: String): ResponseEntity<Map<String, Any?>> {
        return build(Response.TOO_MANY_REQUESTS, message, data)
    }

    /**
     *  请求过多
     * @param retry 多少秒后重试
     */
    fun tooManyRequests(retry: Long?): ResponseEntity<Map<String, Any?>> {
        val headers = HttpHeaders()
        if (retry != null) headers.add("Retry-After", retry.toString())
        return build(Response.TOO_MANY_REQUESTS, headers = headers)
    }

    /**
     * 请求过多
     * @param data 返回数据
     * @param retry 多少秒后重试
     */
    fun tooManyRequests(data: Map<String, Any?>, retry: Long?): ResponseEntity<Map<String, Any?>> {
        val headers = HttpHeaders()
        if (retry != null) headers.add("Retry-After", retry.toString())
        return build(Response.TOO_MANY_REQUESTS, data = data, headers = headers)
    }

    /**
     * 请求过多
     * @param message 返回消息
     * @param retry 多少秒后重试
     */
    fun tooManyRequests(message: String, retry: Long?): ResponseEntity<Map<String, Any?>> {
        val headers = HttpHeaders()
        if (retry != null) headers.add("Retry-After", retry.toString())
        return build(Response.TOO_MANY_REQUESTS, message, headers = headers)
    }

    /**
     * 请求过多
     * @param data 返回数据
     * @param message 返回消息
     * @param retry 多少秒后重试
     */
    fun tooManyRequests(data: Map<String, Any?>, message: String, retry: Long?): ResponseEntity<Map<String, Any?>> {
        val headers = HttpHeaders()
        if (retry != null) headers.add("Retry-After", retry.toString())
        return build(Response.TOO_MANY_REQUESTS, message, data, headers)
    }

    /**
     * 错误
     */
    fun exception(): ResponseEntity<Map<String, Any?>> {
        return build(Response.INTERNAL_SERVER_ERROR)
    }

    /**
     * 错误
     *
     * @param data 返回数据
     */
    fun exception(data: Map<String, Any?>): ResponseEntity<Map<String, Any?>> {
        return build(Response.INTERNAL_SERVER_ERROR, data = data)
    }

    /**
     * 错误
     *
     * @param message 返回消息
     */
    fun exception(message: String): ResponseEntity<Map<String, Any?>> {
        return build(Response.INTERNAL_SERVER_ERROR, message)
    }

    /**
     * 错误
     *
     * @param data 返回数据
     * @param message 返回消息
     */
    fun exception(data: Map<String, Any?>, message: String): ResponseEntity<Map<String, Any?>> {
        return build(Response.INTERNAL_SERVER_ERROR, message, data)
    }

    /**
     * 禁止访问
     */
    fun forbidden(): ResponseEntity<Map<String, Any?>> {
        return build(Response.FORBIDDEN)
    }

    /**
     * 禁止访问
     *
     * @param data 返回数据
     */
    fun forbidden(data: Map<String, Any?>): ResponseEntity<Map<String, Any?>> {
        return build(Response.FORBIDDEN, data = data)
    }

    /**
     * 禁止访问
     *
     * @param message 返回消息
     */
    fun forbidden(message: String): ResponseEntity<Map<String, Any?>> {
        return build(Response.FORBIDDEN, message)
    }

    /**
     * 禁止访问
     *
     * @param data 返回数据
     * @param message 返回消息
     */
    fun forbidden(data: Map<String, Any?>, message: String): ResponseEntity<Map<String, Any?>> {
        return build(Response.FORBIDDEN, message, data)
    }

    /**
     * 未授权
     */
    fun unauthorized(): ResponseEntity<Map<String, Any?>> {
        return build(Response.UNAUTHORIZED)
    }

    /**
     * 未授权
     *
     * @param data 返回数据
     */
    fun unauthorized(data: Map<String, Any?>): ResponseEntity<Map<String, Any?>> {
        return build(Response.UNAUTHORIZED, data = data)
    }

    /**
     * 未授权
     *
     * @param message 返回消息
     */
    fun unauthorized(message: String): ResponseEntity<Map<String, Any?>> {
        return build(Response.UNAUTHORIZED, message)
    }

    /**
     * 未授权
     *
     * @param data 返回数据
     * @param message 返回消息
     */
    fun unauthorized(data: Map<String, Any?>, message: String): ResponseEntity<Map<String, Any?>> {
        return build(Response.UNAUTHORIZED, message, data)
    }

    /**
     * 茶壶
     */
    fun imATeapot(): ResponseEntity<Map<String, Any?>> {
        return build(Response.IM_A_TEAPOT)
    }

    private fun build(
        type: Response,
        message: String? = null,
        data: Map<String, Any?>? = null,
        headers: HttpHeaders? = null
    ): ResponseEntity<Map<String, Any?>> {
        val dataMap = HashMap<String, Any?>()
        dataMap["status"] = type.code
        dataMap["message"] = message ?: type.message
        dataMap["data"] = data ?: HashMap<String, Any?>()
        return ResponseEntity.status(type.code).headers(headers).body(dataMap)
    }
}