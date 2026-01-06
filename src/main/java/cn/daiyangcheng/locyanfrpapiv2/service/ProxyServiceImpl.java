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

import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.ProxyJPARepository;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.ProxyType;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProxyServiceImpl implements ProxyService {

    @Resource
    private ProxyJPARepository proxyJPARepository;

    @Override
    public void save(ProxyType proxyType) {
        proxyJPARepository.save(proxyType);
    }

    @Override
    public ProxyType findById(long id) {
        return proxyJPARepository.findById(id).orElse(null);
    }

    @Override
    public List<ProxyType> findByNode(long node) {
        return proxyJPARepository.findByNode(node);
    }

    @Override
    public List<ProxyType> findByUserId(long userId) {
        return proxyJPARepository.findByUserId(userId);
    }

    @Override
    public List<ProxyType> findByProxyName(String proxyName) {
        return proxyJPARepository.findByProxyName(proxyName);
    }

    @Override
    public ProxyType findByProxyNameAndNode(String proxyName, long node) {
        List<ProxyType> rs = proxyJPARepository.findByProxyNameAndNode(proxyName, node);
        if (rs.isEmpty()) {
            return null;
        } else {
            return rs.getFirst();
        }
    }

    @Override
    public ProxyType findByRemotePortAndNode(long remotePort, long node) {
        List<ProxyType> rs = proxyJPARepository.findByRemotePortAndNode(remotePort, node);
        if (rs.isEmpty()) {
            return null;
        } else {
            return rs.getFirst();
        }
    }

    @Override
    public void delete(ProxyType proxyType) {
        proxyJPARepository.delete(proxyType);
    }
}
