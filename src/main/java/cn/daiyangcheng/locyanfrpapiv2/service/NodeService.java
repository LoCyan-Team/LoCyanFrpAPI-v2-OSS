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
import cn.daiyangcheng.locyanfrpapiv2.repository.redis.type.NodeStatsCacheType;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface NodeService {
    void add(NodeType nodeType);

    void delete(NodeType nodeType);

    void update(NodeType nodeType);

    NodeType findById(long id);

    List<NodeType> getAvailableNodes(String status);

    NodeStatsCacheType getNodeStats(long id);

    boolean isNodePortUsed(long nodeId, long port);
}
