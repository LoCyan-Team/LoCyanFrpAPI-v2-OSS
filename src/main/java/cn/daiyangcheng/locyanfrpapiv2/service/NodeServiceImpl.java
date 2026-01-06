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

import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.NodeJPARepository;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.ProxyJPARepository;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.NodeType;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.ProxyType;
import cn.daiyangcheng.locyanfrpapiv2.repository.redis.NodeStatsRedisRepository;
import cn.daiyangcheng.locyanfrpapiv2.repository.redis.type.NodeStatsCacheType;
import cn.daiyangcheng.locyanfrpapiv2.utils.Http;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class NodeServiceImpl implements NodeService {

    @Resource
    private NodeJPARepository nodeJPARepository;
    @Resource
    private NodeStatsRedisRepository nodeStatsRedisRepository;
    @Resource
    private ProxyJPARepository proxyJPARepository;

    @Override
    public void add(NodeType nodeType) {
        nodeJPARepository.save(nodeType);
    }

    @Override
    public void delete(NodeType nodeType) {
        nodeJPARepository.delete(nodeType);
    }

    @Override
    public void update(NodeType nodeType) {
        nodeJPARepository.save(nodeType);
    }

    @Override
    public NodeType findById(long id) {
        Optional<NodeType> rs = nodeJPARepository.findById(id);
        return rs.orElse(null);
    }

    @Override
    public List<NodeType> getAvailableNodes(String status) {
        return nodeJPARepository.findByStatus(status);
    }

    @Override
    public NodeStatsCacheType getNodeStats(long id) {
        return nodeStatsRedisRepository.findById(id).orElse(null);
    }

    @Override
    public boolean isNodePortUsed(long nodeId, long port) {
        List<ProxyType> proxy = proxyJPARepository.findByRemotePortAndNode(port, nodeId);
        return proxy == null;
    }

//    @Scheduled(fixedRate = 3600000)
//    public void pullNodeStatsData() {
//        Http http = new Http();
//        List<NodeType> nodes = this.getAvailableNodes("200");
//        for (NodeType node : nodes) {
//            String nodePass = node.getAdminPass();
//            String adminPort = String.valueOf(node.getAdminPort());
//            Http.HTTPResponse rs = http.getHttpRequestWithBasicAuth(
//                    "http://"
//                            + node.getHostname()
//                            + ":"
//                            + adminPort
//                            + "/api/serverinfo"
//                    ,
//                    "admin",
//                    nodePass
//            );
//
//            if (rs == null) {
//                log.warn("Request node stats failed, node={}", node.getId());
//                continue;
//            }
//
//            NodeStatsCacheType trafficData;
//            NodeStatsCacheType oldData = nodeStatsRedisRepository.findById(node.getId()).orElse(null);
//
//            Integer statusCode = rs.statusCode();
//            if (statusCode == null || statusCode != 200) {
//                log.warn("Update node stats failed, node={} status={}", node.getId(), rs.statusCode());
//                BigDecimal lastInbound = null;
//                BigDecimal lastOutbound = null;
//                Integer lastOnlineCount = null;
//                long lastUpdate = 0;
//                if (oldData != null) {
//                    lastUpdate = oldData.getUpdateTime();
//                    lastInbound = oldData.getInbound();
//                    lastOutbound = oldData.getOutbound();
//                    lastOnlineCount = oldData.getOnlineCount();
//                }
//                trafficData = new NodeStatsCacheType(
//                        node.getId(),
//                        lastInbound,
//                        lastOutbound,
//                        lastOnlineCount,
//                        lastUpdate
//                );
//            } else {
//                JSONObject json = JSON.parseObject(rs.body());
//                BigDecimal inbound = new BigDecimal(json.get("total_traffic_in").toString());
//                BigDecimal outbound = new BigDecimal(json.get("total_traffic_out").toString());
//                Integer onlineCount = json.getInteger("client_counts");
//                trafficData = new NodeStatsCacheType(
//                        node.getId(),
//                        inbound,
//                        outbound,
//                        onlineCount,
//                        System.currentTimeMillis()
//                );
//            }
//            if (oldData != null) nodeStatsRedisRepository.deleteById(node.getId());
//            nodeStatsRedisRepository.save(trafficData);
//        }
//    }
}
