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

import cn.daiyangcheng.locyanfrpapiv2.repository.redis.LoginTokenRedisRepository;
import cn.daiyangcheng.locyanfrpapiv2.repository.redis.type.LoginTokenType;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class LoginTokenServiceImpl implements LoginTokenService {

    @Resource
    private LoginTokenRedisRepository loginTokenRedisRepository;

    @Override
    public void add(LoginTokenType loginTokenType) {
        loginTokenRedisRepository.save(loginTokenType);
    }

    @Override
    public void update(LoginTokenType loginTokenType) {
        loginTokenRedisRepository.save(loginTokenType);
    }

    @Override
    public List<LoginTokenType> findByUserId(long userId) {
        return loginTokenRedisRepository.findByUserId(userId);
    }

    @Override
    public void delete(LoginTokenType loginTokenType) {
        loginTokenRedisRepository.delete(loginTokenType);
    }

    @Override
    public LoginTokenType findByUserIdAndUserAgent(long userId, String userAgent) {
        for (LoginTokenType token : loginTokenRedisRepository.findByUserId(userId)) {
            if (Objects.equals(token.getUserAgent(), userAgent)) {
                return token;
            }
        }
        return null;
    }

    @Override
    public LoginTokenType findByToken(String token) {
        return loginTokenRedisRepository.findById(token).orElse(null);
    }
}
