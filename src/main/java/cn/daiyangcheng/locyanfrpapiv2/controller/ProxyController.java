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
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.NodeType;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.ProxyType;
import cn.daiyangcheng.locyanfrpapiv2.service.*;
import cn.daiyangcheng.locyanfrpapiv2.utils.Http;
import cn.daiyangcheng.locyanfrpapiv2.utils.ProxyUtils;
import cn.daiyangcheng.locyanfrpapiv2.utils.StringUtils;
import cn.daiyangcheng.locyanfrpapiv2.utils.response.JsonResponse;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class ProxyController {

    private final JsonResponse builder = new JsonResponse();

    @Resource
    private ProxyService proxyService;
    @Resource
    private ConfigService configService;
    @Resource
    private TokenService tokenService;
    @Resource
    private NodeService nodeService;
    @Resource
    private ProxyUtils proxyUtils;

    @Value("${config.regex.proxy-name}")
    private String regexProxyName;
    @Value("${config.regex.ip}")
    private String regexIp;
    @Value("${config.regex.domain}")
    private String regexDomain;

    /**
     * 添加代理
     *
     * @return 返回值，也就是添加成功
     */
    @NeedAuthentication
    @PostMapping("/proxy")
    public ResponseEntity<Map<String, Object>> create(
            @RequestParam("user_id") long userId,
            @RequestParam("name") String name,
            @RequestParam("local_ip") String localIp,
            @RequestParam("type") String type,
            @RequestParam("local_port") Integer localPort,
            @RequestParam(value = "remote_port", required = false) Integer remotePort,
            @RequestParam("use_encryption") boolean useEncryption,
            @RequestParam("use_compression") boolean useCompression,
            @RequestParam("node_id") Long nodeId,
            @RequestParam(value = "domain", required = false) String domain,
            @RequestParam(value = "secret_key", required = false) String secretKey
    ) {
        // 格式检查
        if (!StringUtils.matchRegex(regexProxyName, name)) return builder.badRequest("Invalid proxy name format.");
        if (!StringUtils.matchRegex(regexIp, localIp)) return builder.badRequest("Invalid IP format.");
        if (type.equals("http") || type.equals("https")) {
            if (!StringUtils.matchRegex(regexDomain, domain)) return builder.badRequest("Invalid proxy domain.");
        }

        if (!proxyUtils.isValidType(type)) return builder.badRequest("Invalid proxy type.");

        if (nodeService.findById(nodeId) == null) return builder.notFound("Node not found.");
        if (!nodeService.findById(nodeId).getStatus().equals("200")) return builder.forbidden("Node does not usable.");

        String timestamp = String.valueOf(System.currentTimeMillis());
        timestamp = timestamp.substring(0, timestamp.length() - 3);

        ProxyType proxy = new ProxyType(
                null,
                userId,
                name,
                type,
                localIp,
                localPort,
                remotePort,
                useEncryption,
                useCompression,
                "[\"" + domain + "\"]",
                "",
                "",
                secretKey,
                "",
                "0",
                "",
                timestamp,
                nodeId
        );

        if (proxyService.findByProxyNameAndNode(proxy.getProxyName(), proxy.getNode()) != null) {
            return builder.forbidden("Proxy name already exists.");
//            return "This proxy name is already exists.";
        }

        ProxyType databaseProxyData = null;
        if (proxy.getRemotePort() != null)
            databaseProxyData = proxyService.findByRemotePortAndNode(proxy.getRemotePort(), proxy.getNode());
        if (
                databaseProxyData != null
                        && databaseProxyData.getRemotePort() != null
                        && proxy.getProxyType().equals(databaseProxyData.getProxyType())
        ) {
            return builder.forbidden("Remote port already exists.");
//            return "This remote port is already used.";
        }

        switch (proxyUtils.isValid(proxy)) {
            case ProxyUtils.Result.SUCCESS:
                proxyService.save(proxy);
                Map<String, Object> rs = new HashMap<>();
                rs.put("proxy_name", name);
                rs.put("proxy_id", proxyService.findByProxyNameAndNode(name, nodeId).getId());
                return builder.success(rs);
            case ProxyUtils.Result.REMOTE_PORT_RESERVED:
                return builder.forbidden("Remote port is in reserved port range.");
            case ProxyUtils.Result.CUSTOM_DOMAIN_EMPTY:
                return builder.badRequest("Custom domain is empty.");
            case ProxyUtils.Result.CUSTOM_DOMAIN_NOT_ALLOWED:
                return builder.badRequest("Custom domain is not allowed.");
            case ProxyUtils.Result.LOCAL_IP_EMPTY:
                return builder.badRequest("Local IP is empty.");
            case ProxyUtils.Result.LOCAL_PORT_EMPTY:
                return builder.badRequest("Local port is empty.");
            case ProxyUtils.Result.REMOTE_PORT_EMPTY:
                return builder.badRequest("Remote port is empty.");
            case ProxyUtils.Result.PROXY_NAME_EMPTY:
                return builder.badRequest("Proxy name is empty.");
            case ProxyUtils.Result.SECRET_KEY_EMPTY:
                return builder.badRequest("Secret key is empty.");
            default:
                return builder.exception("Check proxy result not defined, please contact admin for help!");
        }
    }

    /**
     * 删除隧道
     *
     * @param proxyId 隧道 ID
     * @param userId  用户名
     */
    @NeedAuthentication
    @DeleteMapping("/proxy")
    public ResponseEntity<Map<String, Object>> delete(
            @RequestParam("proxy_id") long proxyId,
            @RequestParam("user_id") long userId
    ) {
        ProxyType proxy = proxyService.findById(proxyId);
        if (proxy.getUserId() != userId) return builder.unauthorized("You have no permission to delete this proxy.");
        if (!proxy.getStatus().equals("0")) return builder.forbidden("You have no permission to delete this proxy.");
        proxyService.delete(proxy);
        return builder.success();
    }

    /**
     * 更新代理信息
     */
    @NeedAuthentication
    @PostMapping("/proxy/update")
    public ResponseEntity<Map<String, Object>> update(
            @RequestParam("user_id") long userId,
            @RequestParam("proxy_id") long proxyId,
            @RequestParam("proxy_name") String proxyName,
            @RequestParam(value = "proxy_type", required = false) String proxyType,
            @RequestParam(value = "local_ip", required = false) String localIp,
            @RequestParam(value = "local_port", required = false) Integer localPort,
            @RequestParam(value = "remote_port", required = false) Integer remotePort,
            @RequestParam(value = "use_encryption", required = false) Boolean useEncryption,
            @RequestParam(value = "use_compression", required = false) Boolean useCompression,
            @RequestParam(value = "node_id", required = false) Long nodeId,
            @RequestParam(value = "domain", required = false) String domain,
            @RequestParam(value = "secret_key", required = false) String secretKey
    ) {
        // 格式检查
        if (!StringUtils.matchRegex(regexProxyName, proxyType)) return builder.badRequest("Invalid proxy name format.");
        if (!StringUtils.matchRegex(regexIp, localIp)) return builder.badRequest("Invalid IP format.");
        if (proxyType.equals("http") || proxyType.equals("https")) {
            if (!StringUtils.matchRegex(regexDomain, domain)) return builder.badRequest("Invalid proxy domain.");
        }

        if (!proxyUtils.isValidType(proxyType)) return builder.badRequest("Invalid proxy type.");

        if (nodeService.findById(nodeId) == null) return builder.notFound("Node not found.");
        if (!nodeService.findById(nodeId).getStatus().equals("200")) return builder.forbidden("Node does not usable.");

        String timestamp = String.valueOf(System.currentTimeMillis());
        timestamp = timestamp.substring(0, timestamp.length() - 3);

        // 根据id查找代理对象
        ProxyType proxy = proxyService.findById(proxyId);

        if (!proxy.getStatus().equals("0")) return builder.forbidden("You have no permission to delete this proxy.");

        ProxyType newProxy = new ProxyType(
                proxyId,
                userId,
                proxyName,
                proxyType,
                localIp,
                localPort,
                remotePort,
                useEncryption,
                useCompression,
                domain,
                proxy.getLocations(),
                proxy.getHostHeaderRewrite(),
                secretKey,
                proxy.getHeaderXFromWhere(),
                proxy.getStatus(),
                proxy.getRunId(),
                proxy.getLastUpdate(),
                nodeId
        );

        ProxyType proxyTemp;
        proxyTemp = proxyService.findByProxyNameAndNode(newProxy.getProxyName(), newProxy.getNode());
        if (proxyTemp != null && proxyTemp.getId() != proxyId) {
            return builder.forbidden("Proxy name already exists.");
//            return "This proxy name is already exists.";
        }

        switch (proxyType) {
            case "tcp":
            case "udp":
                proxyTemp = proxyService.findByRemotePortAndNode(newProxy.getRemotePort(), newProxy.getNode());
                if (
                        proxyTemp != null && proxyTemp.getRemotePort() != null
                                && proxyTemp.getProxyType().equals(newProxy.getProxyType())
                                && proxyTemp.getId() != proxyId
                ) {
                    return builder.forbidden("Remote port already exists.");
                    //            return "This remote port is already used.";
                }
                break;
        }

        switch (proxyUtils.isValid(newProxy)) {
            case ProxyUtils.Result.SUCCESS:
                // 更新代理对象的域名和最后更新时间，并保存更改
                newProxy.setDomain("[\"" + newProxy.getDomain() + "\"]");
                newProxy.setLastUpdate(timestamp);
                proxyService.save(newProxy);
                return builder.success();
            case ProxyUtils.Result.REMOTE_PORT_RESERVED:
                return builder.forbidden("Remote port is in reserved port range.");
            case ProxyUtils.Result.CUSTOM_DOMAIN_EMPTY:
                return builder.badRequest("Custom domain is empty.");
            case ProxyUtils.Result.CUSTOM_DOMAIN_NOT_ALLOWED:
                return builder.badRequest("Custom domain is not allowed.");
            case ProxyUtils.Result.LOCAL_IP_EMPTY:
                return builder.badRequest("Local IP is empty.");
            case ProxyUtils.Result.LOCAL_PORT_EMPTY:
                return builder.badRequest("Local port is empty.");
            case ProxyUtils.Result.REMOTE_PORT_EMPTY:
                return builder.badRequest("Remote port is empty.");
            case ProxyUtils.Result.PROXY_NAME_EMPTY:
                return builder.badRequest("Proxy name is empty.");
            case SECRET_KEY_EMPTY:
                return builder.badRequest("Secret key is empty.");
            default:
                return builder.exception("Check proxy result not defined, please contact admin for help!");
        }
    }

    /**
     * 获取用户隧道列表
     *
     * @param userId 用户名
     */
    @NeedAuthentication
    @GetMapping("/proxy/all")
    public ResponseEntity<Map<String, Object>> getList(@RequestParam("user_id") long userId) {
        Map<String, Object> rs = new HashMap<>();
        List<Map<String, Object>> listRs = new ArrayList<>();

        // 查询用户拥有的隧道代理列表
        List<ProxyType> proxyList = proxyService.findByUserId(userId);
        if (proxyList.isEmpty()) {
            return builder.notFound("You have no proxy yet");
        }
        // 遍历代理列表，组装每个代理的详细信息
        for (ProxyType pt : proxyList) {
            Map<String, Object> tmp = new HashMap<>();
            String domain = null;
            // 对http或https类型的代理提取域名信息
            if (Objects.equals(pt.getProxyType(), "http") || Objects.equals(pt.getProxyType(), "https")) {
                domain = StringUtils.subString(pt.getDomain(), "[\"", "\"]");
            }
            // 组装代理信息
            tmp.put("id", pt.getId());
            tmp.put("proxy_name", pt.getProxyName());
            tmp.put("proxy_type", pt.getProxyType());
            tmp.put("local_ip", pt.getLocalIp());
            tmp.put("local_port", pt.getLocalPort());
            tmp.put("remote_port", pt.getRemotePort());
            tmp.put("use_compression", pt.getUseCompression());
            tmp.put("use_encryption", pt.getUseEncryption());
            tmp.put("domain", domain);
            tmp.put("node_id", pt.getNode());
            tmp.put("secret_key", pt.getSecretKey());
            tmp.put("status", pt.getStatus());
            // 将代理信息添加到结果列表
            listRs.add(tmp);
        }
        // 将代理列表添加到最终响应中
        rs.put("list", listRs);
        return builder.success(rs);
    }

    /**
     * 获取单个隧道状态
     */
    @NeedAuthentication
    @GetMapping("/proxy/status")
    public ResponseEntity<Map<String, Object>> getStatus(
            @RequestParam("user_id") long userId,
            @RequestParam("proxy_id") long proxyId,
            @RequestParam("node_id") long nodeId
    ) {
        Http http = new Http();

        NodeType nodeType = nodeService.findById(nodeId);
        if (nodeType == null) return builder.notFound("Node " + nodeId + " not found.");

        ProxyType proxyType = proxyService.findById(proxyId);
        if (proxyType == null) return builder.notFound("Proxy " + proxyId + " not found.");

        String nodePass = nodeType.getAdminPass();
        String adminPort = String.valueOf(nodeType.getAdminPort());
        Http.HTTPResponse rs2 = http.getHttpRequestWithBasicAuth(
                "http://"
                        + nodeType.getHostname()
                        + ":"
                        + adminPort
                        + "/api/proxy/"
                        + proxyType.getProxyType()
                        + "/"
                        + tokenService.findByUserId(userId).getToken()
                        + "."
                        + proxyType.getProxyName(),
                "admin",
                nodePass
        );

        if (rs2 == null) return builder.exception("Send command to node error, please retry.");

        String body = rs2.body();
//        System.out.println(body);
        Map<String, Object> rs = new HashMap<>();
        if (Objects.equals(body, "no proxy info found")) {
            rs.put("online", false);
            return builder.success(rs);
        }
        JSONObject jsonObject = JSON.parseObject(body);
        String status = jsonObject.get("status").toString();
        Boolean result = switch (status) {
            case "online" -> true;
            case "offline" -> false;
            default -> null;
        };
        rs.put("online", result);
        return builder.success(rs);
    }

    @NeedAuthentication
    @PostMapping("/proxy/down")
    public ResponseEntity<Map<String, Object>> downProxy(
            @RequestParam("proxy_id") long proxyId
    ) {
        Http http = new Http();
        ProxyType proxyType = proxyService.findById(proxyId);
        if (proxyType == null) {
            return builder.notFound("Proxy not found.");
        }
        long node = proxyType.getNode();
        NodeType nodeType = nodeService.findById(node);
        if (nodeType == null) {
            return builder.notFound("Node " + node + " not found.");
        }
        String nodePass = nodeType.getAdminPass();
        String adminPort = String.valueOf(nodeType.getAdminPort());
        String runId = proxyType.getRunId();
        Http.HTTPResponse rs2 = http.getHttpRequestWithBasicAuth(
                "http://"
                        + nodeType.getHostname()
                        + ":"
                        + adminPort
                        + "/api/close/client/"
                        + runId
                ,
                "admin",
                nodePass
        );
        if (rs2.body().contains("not login")) {
            return builder.notFound("该隧道未启动");
        }
        return builder.success();
    }

    @NeedAuthentication
    @GetMapping("/proxy/config")
    public ResponseEntity<Map<String, Object>> getConfig(
            @RequestParam("user_id") long userId,
            @RequestParam(value = "proxy_id", required = false) Long proxyId,
            @RequestParam(value = "node_id", required = false) Long nodeId
    ) {
        String frpToken = tokenService.findByUserId(userId).getToken();
        // Frp Token 不可用
        if (frpToken == null) return builder.forbidden("Frp token not available.");

        if (proxyId == null && nodeId == null)
            return builder.badRequest("Nether \"proxy_id\" nor \"node_id\" provided.");
        if (proxyId != null && nodeId != null) return builder.badRequest("Ether \"proxy_id\" or \"node_id\" provided.");

        String cfg = null;
        if (proxyId != null) {
            ProxyType proxyType = proxyService.findById(proxyId);
            if (proxyType == null) return builder.notFound("Proxy not found!");

            // 判断是否有权限
            if (!Objects.equals(userId, proxyType.getUserId()))
                return builder.forbidden("You are not the owner of this proxy!");

            NodeType nodeType = nodeService.findById(proxyType.getNode());
            if (nodeType == null) return builder.notFound("Node not found!");

            cfg = configService.getProxyConfig(proxyType, nodeType, frpToken);
        }
        if (nodeId != null) {
            NodeType nodeType = nodeService.findById(nodeId);
            if (nodeType == null) return builder.notFound("Node not found!");

            cfg = configService.getNodeProxyConfig(nodeType, frpToken);
        }

        if (cfg == null) return builder.exception();

        Map<String, Object> rs = new HashMap<>();
        rs.put("config", cfg);
        return builder.success(rs);
    }

}
