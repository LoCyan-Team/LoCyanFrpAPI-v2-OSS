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
import cn.daiyangcheng.locyanfrpapiv2.repository.redis.type.NodeStatsCacheType;
import cn.daiyangcheng.locyanfrpapiv2.service.NodeService;
import cn.daiyangcheng.locyanfrpapiv2.utils.response.JsonResponse;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@Slf4j
@RestController
public class NodeController {

    private final JsonResponse builder = new JsonResponse();

    @Resource
    private NodeService nodeService;

    @NeedAuthentication
    @GetMapping("/node/all")
    public ResponseEntity<Map<String, Object>> getNodeList() {
        Map<String, Object> rs = new HashMap<>();
        List<Map<String, Object>> list = new ArrayList<>();
        for (NodeType node : nodeService.getAvailableNodes("200")) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", node.getId());
            map.put("name", node.getName());
            map.put("hostname", node.getHostname());
            map.put("ip", node.getIp());
            map.put("server_port", node.getPort());
            map.put("description", node.getDescription());
            map.put("port_range", JSON.parseArray(node.getPortRange()));
            map.put("status", node.getStatus());
            Map<String, Object> attribute = new HashMap<>();
            attribute.put("china", node.isChina());
            attribute.put("allow_big_traffic", node.isAllowBigTraffic());
            attribute.put("allow_udp", node.isAllowUdp());
            attribute.put("allow_website", node.isAllowWebsite());
            map.put("attribute", attribute);
            list.add(map);
        }
        rs.put("list", list);
        return builder.success(rs);
    }

    @NeedAuthentication
    @GetMapping("/node/port/random")
    public ResponseEntity<Map<String, Object>> getNodeRandomPort(@RequestParam("node_id") long nodeId) {
        NodeType node = nodeService.findById(nodeId);
        if (node == null) return builder.notFound("Node not found.");

        JSONArray portRangeArray = JSON.parseArray(node.getPortRange());

        Integer port = getRandomPort(nodeId, portRangeArray);

        if (port != null) {
            Map<String, Object> rs = new HashMap<>();
            rs.put("port", port);
            return builder.success(rs);
        }

        return builder.exception("Get random port failed, perhaps this node available ports is full.");
    }

    private int stepLength = 0;
    private Integer getRandomPort(long nodeId, JSONArray range) {
        // 循环到达 65536 次，仍然没有找到可用端口，停止循环
        if (stepLength == 65536) return null;

        Random random = new Random();

        int index1 = random.nextInt(range.size());
        String randomPort = range.getString(index1);

        String[] splitPort = randomPort.split(":");

        int port;

        switch (splitPort.length) {
            case 1:
                port = Integer.parseInt(randomPort);
                break;
            case 2:
                int startPort = Integer.parseInt(splitPort[0]);
                int endPort = Integer.parseInt(splitPort[1]);
                port = random.nextInt(startPort, endPort);
                break;
            default:
                throw new IllegalStateException("Invalid port range format, please check the database's record.");
        }

        boolean used = nodeService.isNodePortUsed(nodeId, port);
        log.debug("port={}, used={}", port, used);
        if (!used) {
            // 不存在，输出可用端口
            stepLength = 0;
            return port;
        } else {
            // 存在，继续循环
            stepLength++;
            return getRandomPort(nodeId, range);
        }
    }

    @GetMapping("/node/stats")
    public ResponseEntity<Map<String, Object>> getNodeTraffic(
            @RequestParam(value = "node_id", required = false) Long nodeId
    ) {
        Map<String, Object> rs = new HashMap<>();

        if (nodeId != null) {
            if (nodeService.findById(nodeId) == null) return builder.notFound("Node not found.");
            NodeStatsCacheType stats = nodeService.getNodeStats(nodeId);
            if (stats != null) {
                rs.put("inbound", stats.getInbound());
                rs.put("outbound", stats.getOutbound());
                rs.put("client_count", stats.getOnlineCount());
                rs.put("update_time", stats.getUpdateTime());
            } else {
                rs.put("inbound", null);
                rs.put("outbound", null);
                rs.put("client_count", null);
                rs.put("update_time", 0);
            }
        } else {
            List<Map<String, Object>> list = new ArrayList<>();
            List<NodeType> nodes = nodeService.getAvailableNodes("200");
            for (NodeType node : nodes) {
                long id = Long.parseLong(node.getId().toString());
                NodeStatsCacheType stats = nodeService.getNodeStats(id);
                Map<String, Object> map = new HashMap<>();
                if (stats != null) {
                    map.put("node_id", id);
                    map.put("inbound", stats.getInbound());
                    map.put("outbound", stats.getOutbound());
                    map.put("client_count", stats.getOnlineCount());
                    map.put("update_time", stats.getUpdateTime());
                } else {
                    map.put("node_id", id);
                    map.put("inbound", null);
                    map.put("outbound", null);
                    map.put("client_count", null);
                    map.put("update_time", 0);
                }
                list.add(map);
            }
            rs.put("list", list);
        }
        return builder.success(rs);
    }
}
