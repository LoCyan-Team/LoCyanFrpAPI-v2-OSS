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

package cn.daiyangcheng.locyanfrpapiv2.controller.frp;

import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.NodeType;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.ProxyType;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.TokenType;
import cn.daiyangcheng.locyanfrpapiv2.service.ConfigService;
import cn.daiyangcheng.locyanfrpapiv2.service.NodeService;
import cn.daiyangcheng.locyanfrpapiv2.service.ProxyService;
import cn.daiyangcheng.locyanfrpapiv2.service.TokenService;
import cn.daiyangcheng.locyanfrpapiv2.utils.response.JsonResponse;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@RestController
public class ClientController {

    private final JsonResponse builder = new JsonResponse();

    @Resource
    private ProxyService proxyService;
    @Resource
    private TokenService tokenService;
    @Resource
    private NodeService nodeService;
    @Resource
    private ConfigService configService;

    /**
     * 获取 Frp Client 配置文件
     *
     * @param frpToken Frp Token
     * @param proxyId  隧道 ID
     */
    @GetMapping("/frp/client/config")
    public ResponseEntity<Map<String, Object>> getConfig(
            @RequestParam(value = "frp_token") String frpToken,
            @RequestParam(value = "proxy_id") Long proxyId
    ) {
        // 读取数据
        TokenType tokenType = tokenService.findByToken(frpToken);
        ProxyType proxyType = proxyService.findById(proxyId);
        if (tokenType == null) return builder.forbidden("Invalid frp token!");
        if (proxyType == null) return builder.notFound("Proxy not found!");

        NodeType nodeType = nodeService.findById(proxyType.getNode());
        if (nodeType == null) return builder.notFound("Node not found!");

        // 判断是否有权限
        if (!Objects.equals(tokenType.getUserId(), proxyType.getUserId()))
            return builder.forbidden("You are not the owner of this proxy!");

        String config = configService.getProxyConfig(proxyType, nodeType, frpToken);

        Map<String, Object> result = new HashMap<>();
        result.put("config", config);
        return builder.success(result);
    }

}
