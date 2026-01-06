/*
 * Copyright (c) 2024. 杭州樱芸网络科技有限公司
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

package cn.daiyangcheng.locyanfrpapiv2.utils;

import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.NodeType;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.ProxyType;
import cn.daiyangcheng.locyanfrpapiv2.service.NodeService;
import com.alibaba.fastjson2.JSON;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class ProxyUtils {

    @Resource
    private NodeService nodeService;

    public boolean isValidType(String type) {
        List<String> types = new ArrayList<>();
        types.add("tcp");
        types.add("udp");
        types.add("http");
        types.add("https");
        types.add("xtcp");
        types.add("stcp");
        return types.contains(type);
    }

    public boolean isValidPort(int port, NodeType nodeType) {
        ArrayList<String> portRangeArray = new ArrayList<>();
        // 先遍历读入
        for (Object single : JSON.parseArray(nodeType.getPortRange())) {
            portRangeArray.add(single.toString());
        }
        for (String range : portRangeArray) {
            String[] rangeArr = range.split(":");
            switch (rangeArr.length) {
                case 1:
                    // 单个端口允许
                    if (port == Integer.parseInt(rangeArr[0])) {
                        return true;
                    }
                    break;
                case 2:
                    // 范围允许
                    int startPort = Integer.parseInt(rangeArr[0]);
                    int endPort = Integer.parseInt(rangeArr[1]);
                    if (port >= startPort && port <= endPort) {
                        return true;
                    }
                    break;
                default:
                    // 谁让你瞎写格式了
                    throw new IllegalArgumentException("Invalid node port range: " + range);
            }
        }
        return false;
    }

    public Result isValid(ProxyType proxy) {
        String domain = proxy.getDomain().replace("[\"", "").replace("\"]", "");

        // 以下为隧道合法性判断
        NodeType node = nodeService.findById(proxy.getNode());

        List<String> allowEmptyRemotePort = new ArrayList<>();
        allowEmptyRemotePort.add("http");
        allowEmptyRemotePort.add("https");
        allowEmptyRemotePort.add("xtcp");
        allowEmptyRemotePort.add("stcp");
        if ((proxy.getRemotePort() == null || proxy.getRemotePort() == 0) && !allowEmptyRemotePort.contains(proxy.getProxyType())) {
            return Result.REMOTE_PORT_EMPTY;
//            return "Remote port must be set.";
        }

        if (proxy.getLocalPort() == 0) {
            return Result.LOCAL_PORT_EMPTY;
//            return "Local port must be set.";
        }

        if (proxy.getLocalIp().isEmpty()) {
            return Result.LOCAL_IP_EMPTY;
//            return "Local IP must be set.";
        }

        if (proxy.getProxyName().isEmpty()) {
            return Result.PROXY_NAME_EMPTY;
//            return "Proxy Name must be set.";
        }

        if (proxy.getRemotePort() != null && !isValidPort(proxy.getRemotePort(), node)) {
            return Result.REMOTE_PORT_RESERVED;
//            return "Remote port is system reserved port.";
        }

        if (proxy.getProxyType().equals("http") || proxy.getProxyType().equals("https")) {
            // 判断域名填了没填
            if (proxy.getDomain().isEmpty()) {
                return Result.CUSTOM_DOMAIN_EMPTY;
//                return "Custom domain must be set.";
            }
        }

        if (proxy.getProxyType().equals("xtcp") || proxy.getProxyType().equals("stcp")) {
            if (proxy.getSecretKey() == null || Objects.equals(proxy.getSecretKey(), "")) {
                return Result.SECRET_KEY_EMPTY;
//                return "You need to set a secret key to connect this proxy.";
            }
        }

        if (domain.contains(node.getHostname())) {
            return Result.CUSTOM_DOMAIN_NOT_ALLOWED;
        }

        // 没问题，返回 null
        return Result.SUCCESS;
    }

    public enum Result {
        SUCCESS,
        REMOTE_PORT_RESERVED,
        REMOTE_PORT_EMPTY,
        CUSTOM_DOMAIN_EMPTY,
        CUSTOM_DOMAIN_NOT_ALLOWED,
        LOCAL_PORT_EMPTY,
        LOCAL_IP_EMPTY,
        PROXY_NAME_EMPTY,
        SECRET_KEY_EMPTY,
    }
}
