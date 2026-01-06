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

package cn.daiyangcheng.locyanfrpapiv2.service;

import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.NodeType;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.ProxyType;
import cn.daiyangcheng.locyanfrpapiv2.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ConfigServiceImpl implements ConfigService {

    private final String LN = "\n";

    @Resource
    private NodeService nodeService;
    @Resource
    private ProxyService proxyService;
    @Resource
    private TokenService tokenService;

    @Override
    public String getNodeProxyConfig(NodeType nodeType, String token) {
        List<ProxyType> nodeProxies = proxyService.findByNode(nodeType.getId());
        List<ProxyType> proxies = new ArrayList<>();

        long userId = tokenService.findByToken(token).getUserId();

        // 筛选当前用户隧道
        for (ProxyType proxy : nodeProxies) {
            if (proxy.getUserId().equals(userId)) proxies.add(proxy);
        }

        StringBuilder config = new StringBuilder();

        config.append(buildNodeConfig(nodeType, token));

        for (ProxyType proxy : proxies) {
            config.append(LN).append(LN).append(buildProxyConfig(proxy));
        }
        return config.toString();
    }

    @Override
    public String getProxyConfig(ProxyType proxyType, NodeType nodeType, String token) {
        return buildNodeConfig(nodeType, token) + LN + LN + buildProxyConfig(proxyType);
    }

    private StringBuilder buildNodeConfig(NodeType nodeType, String frpToken) {
        StringBuilder config = new StringBuilder();
        config.append("[common]")
                .append(LN)
                .append("server_addr = ").append(nodeType.getHostname())
                .append(LN)
                .append("server_port = ").append(nodeType.getPort())
                .append(LN)
                .append("tcp_mux = true")
                .append(LN)
                .append("protocol = tcp")
                .append(LN)
                .append("user = ").append(frpToken)
                .append(LN).append(LN)
                .append("token = LoCyanToken")
                .append(LN)
                .append("dns_server = 223.6.6.6")
                .append(LN)
                .append("tls_enable = false");
        return config;
    }

    private StringBuilder buildProxyConfig(ProxyType proxyType) {
        StringBuilder config = new StringBuilder();
        config.append("[").append(proxyType.getProxyName()).append("]")
                .append(LN)
                .append("privilege_mode = true")
                .append(LN)
                .append("type = ").append(proxyType.getProxyType())
                .append(LN)
                .append("local_ip = ").append(proxyType.getLocalIp())
                .append(LN)
                .append("local_port = ").append(proxyType.getLocalPort());
        // 跳过 HTTP/HTTPS/XTCP/STCP 远程端口校验
        List<String> checkRemotePortTypes = new ArrayList<>();
        checkRemotePortTypes.add("http");
        checkRemotePortTypes.add("https");
        checkRemotePortTypes.add("xtcp");
        checkRemotePortTypes.add("stcp");
        if (!checkRemotePortTypes.contains(proxyType.getProxyType())) {
            config.append(LN).append("remote_port = ").append(proxyType.getRemotePort());
        }
        switch (proxyType.getProxyType()) {
            case "xtcp":
            case "stcp":
                config.append(LN).append("secret_key = ").append(proxyType.getSecretKey());
                break;
            case "http":
            case "https":
                config.append(LN).append("custom_domains = ").append(StringUtils.subString(proxyType.getDomain(), "[\"", "\"]"));
                break;
        }
        return config;
    }
}
