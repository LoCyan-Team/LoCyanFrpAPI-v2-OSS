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

import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.*;
import cn.daiyangcheng.locyanfrpapiv2.service.*;
import cn.daiyangcheng.locyanfrpapiv2.utils.PermissionUtils;
import cn.daiyangcheng.locyanfrpapiv2.utils.response.JsonResponse;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class ServerController {

    private final JsonResponse builder = new JsonResponse();

    @Resource
    private ProxyService proxyService;
    @Resource
    private UserService userService;
    @Resource
    private TokenService tokenService;
    @Resource
    private NodeService nodeService;
    @Resource
    private LimitsService limitsService;

    @Value("${config.frp.api-token}")
    private String frpApiToken;

    /***
     * 提交 runId
     *
     * @param runId Run ID
     * @param proxyName 隧道名
     * @param apiToken API 令牌
     */
    @PostMapping("/frp/server/run-id")
    public ResponseEntity<Map<String, Object>> postRunId(
            @RequestParam("run_id") String runId,
            @RequestParam("proxy_name") String proxyName,
            @RequestParam("api_token") String apiToken
    ) {
        String[] apiTokenData = apiToken.split("\\|");
        long nodeId = Integer.parseInt(apiTokenData[1]);
        if (!apiTokenData[0].equals(frpApiToken)) return builder.forbidden("Invalid API token.");
        if (nodeService.findById(nodeId) == null) return builder.forbidden("Node not found.");

        ProxyType proxyType = proxyService.findByProxyNameAndNode(proxyName, nodeId);
        if (proxyType == null) return builder.notFound("Proxy not found.");

        proxyType.setRunId(runId);
        proxyService.save(proxyType);
        return builder.success();
    }

    /**
     * 检查 Frp Token 有效性
     *
     * @param frpToken Frp Token
     * @param apiToken API 令牌
     */
    @GetMapping("/frp/server/token")
    public ResponseEntity<Map<String, Object>> checkFrpToken(
            @RequestParam("frp_token") String frpToken,
            @RequestParam("api_token") String apiToken
    ) {
        String[] apiTokenData = apiToken.split("\\|");
        long nodeId = Integer.parseInt(apiTokenData[1]);
        if (!apiTokenData[0].equals(frpApiToken)) return builder.forbidden("Invalid API token.");
        NodeType nodeType = nodeService.findById(nodeId);
        if (nodeType == null) return builder.forbidden("Node not found.");

        TokenType tokenType = tokenService.findByToken(frpToken);
        if (tokenType == null) return builder.forbidden("Frp token not found.");

        UserType userType = userService.findById(tokenType.getUserId());

        // 处理权限
        Boolean banned = PermissionUtils.hasBanned(userType);
        if (banned == null)
            return builder.exception("Server Error: Invalid user status, please contact admin for help!");
        if (banned) return builder.forbidden("User banned.");

        if (!PermissionUtils.hasNodeGroupPermission(nodeType, userType))
            return builder.forbidden("You have no permission to connect this server.");

        return builder.success();
    }

    /**
     * 检查隧道权限状态
     *
     * @param proxyName 隧道名
     * @param apiToken  API 令牌
     */
    @GetMapping("/frp/server/proxy")
    public ResponseEntity<Map<String, Object>> checkProxy(
            @RequestParam("proxy_name") String proxyName,
            @RequestParam("proxy_type") String proxyType,
            @RequestParam("remote_port") int remotePort,
            @RequestParam(value = "secret_key", required = false) String secretKey,
            @RequestParam(value = "domain", required = false) String domain,
            @RequestParam("api_token") String apiToken
    ) {
        String[] apiTokenData = apiToken.split("\\|");
        long nodeId = Integer.parseInt(apiTokenData[1]);
        if (!apiTokenData[0].equals(frpApiToken)) return builder.forbidden("Invalid API token.");
        NodeType nodeType = nodeService.findById(nodeId);
        if (nodeType == null) return builder.forbidden("Node not found.");

        ProxyType proxy = proxyService.findByProxyNameAndNode(proxyName, nodeId);
        if (proxy == null) return builder.notFound("Proxy not found.");

        if (proxy.getStatus().equals("-1")) return builder.forbidden("Proxy disabled.");
        if (!proxy.getProxyType().equals(proxyType)) return builder.forbidden("Proxy type mismatch.");
        // 跳过 HTTP/HTTPS/XTCP/STCP 远程端口校验
        List<String> checkRemotePortTypes = new ArrayList<>();
        checkRemotePortTypes.add("http");
        checkRemotePortTypes.add("https");
        checkRemotePortTypes.add("xtcp");
        checkRemotePortTypes.add("stcp");
        if (!checkRemotePortTypes.contains(proxy.getProxyType())) {
            if (proxy.getRemotePort() != remotePort) return builder.forbidden("Remote port mismatch.");
        }
        switch (proxy.getProxyType()) {
            case "stcp":
            case "xtcp":
                if (secretKey == null || secretKey.isEmpty())
                    return builder.forbidden("Proxy secret key not provided.");
                if (!proxy.getSecretKey().equals(secretKey)) return builder.forbidden("Proxy secret key mismatch.");
                break;
            case "http":
            case "https":
                if (!nodeType.isAllowWebsite()) return builder.forbidden("This node is not allowed to use for website service.");
                if (domain == null || domain.isEmpty()) return builder.forbidden("Proxy domain not provided.");
                //.replace("[\"", "").replace("\"]", "")
                if (!proxy.getDomain().equals(domain)) return builder.forbidden("Proxy domain mismatch.");
                //if (nodeType.isChina()) return builder.forbidden("由于多次用户违规使用，暂时不再允许国内隧道穿透HTTP/HTTPS流量的隧道。");
                break;
        }

        return builder.success();
    }

    /**
     * 获取限速
     *
     * @param frpToken Frp Token
     * @param apiToken API 令牌
     */
    @GetMapping("/frp/server/limit")
    public ResponseEntity<Map<String, Object>> getLimit(
            @RequestParam("frp_token") String frpToken,
            @RequestParam("api_token") String apiToken
    ) {
        String[] apiTokenData = apiToken.split("\\|");
        long nodeId = Integer.parseInt(apiTokenData[1]);
        if (!apiTokenData[0].equals(frpApiToken)) return builder.forbidden("Invalid API token.");
        NodeType nodeType = nodeService.findById(nodeId);
        if (nodeType == null) return builder.forbidden("Node not found.");

        TokenType tokenType = tokenService.findByToken(frpToken);
        if (tokenType == null) return builder.forbidden("Frp token not found.");

        LimitType limit = limitsService.findByUserId(tokenType.getUserId());

        Map<String, Object> rs = new HashMap<>();
        rs.put("inbound", limit.getInbound());
        rs.put("outbound", limit.getOutbound());
        return builder.success(rs);
    }
}
