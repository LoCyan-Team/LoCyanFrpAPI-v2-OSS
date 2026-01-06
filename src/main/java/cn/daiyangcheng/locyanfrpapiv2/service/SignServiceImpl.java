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

package cn.daiyangcheng.locyanfrpapiv2.service;

import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.SignJPARepository;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.SignType;
import cn.daiyangcheng.locyanfrpapiv2.repository.redis.SignTrafficCacheRedisRepository;
import cn.daiyangcheng.locyanfrpapiv2.repository.redis.type.SignTrafficCacheType;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class SignServiceImpl implements SignService {

    @Resource
    private SignJPARepository signJPARepository;
    @Resource
    private SignTrafficCacheRedisRepository signTrafficCacheRedisRepository;

    @Override
    public SignType save(SignType signType) {
        return signJPARepository.save(signType);
    }

    @Override
    public void saveCache(SignTrafficCacheType signTrafficCacheType) {
        signTrafficCacheRedisRepository.save(signTrafficCacheType);
    }

    @Override
    public void delete(SignType signType) {
        signJPARepository.delete(signType);
    }


    @Override
    public SignType findByUserId(long userId) {
        return signJPARepository.findByUserId(userId);
    }

    @Override
    public SignTrafficCacheType findCacheByUserId(long userId) {
        return signTrafficCacheRedisRepository.findById(userId).orElse(null);
    }
}
