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

package cn.daiyangcheng.locyanfrpapiv2.service

import cn.daiyangcheng.locyanfrpapiv2.repository.redis.EmailCodeRedisRepository
import cn.daiyangcheng.locyanfrpapiv2.repository.redis.type.EmailCodeType
import cn.daiyangcheng.locyanfrpapiv2.type.MailRequest
import cn.daiyangcheng.locyanfrpapiv2.utils.EmailCodeActions
import cn.daiyangcheng.locyanfrpapiv2.utils.response.JsonResponse
import jakarta.annotation.Resource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.io.ResourceLoader
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.random.Random

@Service
class EmailCodeServiceImpl : EmailCodeService {

    private val builder = JsonResponse()

    @Resource
    private lateinit var sendMailService: SendMailService

    @Resource
    private lateinit var emailCodeRedisRepository: EmailCodeRedisRepository

    @Autowired
    private lateinit var resourceLoader: ResourceLoader

    private fun getEmailCodeTemplate(): String {
        val resource = resourceLoader.getResource("classpath:email/code.html")
        val reader = BufferedReader(InputStreamReader(resource.inputStream))
        val content = StringBuilder()
        reader.use {
            it.forEachLine { line ->
                content.append(line).append("\n")
            }
        }
        return content.toString()
    }

    override fun save(emailCodeType: EmailCodeType): EmailCodeType {
        return emailCodeRedisRepository.save(emailCodeType)
    }

    override fun delete(id: String) {
        emailCodeRedisRepository.deleteById(id)
    }

    override fun getEmailCodes(email: String, action: String): MutableList<EmailCodeType> {
        val list = mutableListOf<EmailCodeType>()
        for (item in emailCodeRedisRepository.findAll()) {
            if (item != null && item.email == email && item.action == action) list.add(item)
        }
        return list
    }

    override fun getCodeInfo(code: String, action: String): EmailCodeType? {
        val list = mutableListOf<EmailCodeType>()
        for (item in emailCodeRedisRepository.findAll()) {
            if (item != null && item.code == code && item.action == action) list.add(item)
        }
        if (list.isEmpty()) return null
        return list.last()
    }

    override fun send(email: String, action: EmailCodeActions): ResponseEntity<Map<String, Any?>> {
        val createTime = System.currentTimeMillis()

        // 进入正常发送流程
        // 生成随机数 6 位
        val code = Random.nextInt(100000, 1000000).toString()
        val emailCode = EmailCodeType(null, code, email, action.action, createTime)
        this.save(emailCode)

        val template: String = getEmailCodeTemplate()
        val mailContent = template.replace("{code}", code).replace("{action}", action.trans)

        val mailRequest = MailRequest(email, "LoCyanFrp - ${action.trans}", mailContent, "")
        sendMailService.sendHtmlMail(mailRequest)

        return builder.success()
    }
}