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

import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.UserJPARepository;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.UserType;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserJPARepository userJPARepository;

    @Override
    public UserType save(UserType userType) {
        return userJPARepository.save(userType);
    }

    @Override
    public UserType findById(long id) {
        return userJPARepository.findById(id).orElse(null);
    }

    @Override
    public UserType findByUsername(String username) {
        List<UserType> rs = userJPARepository.findByUsername(username);
        if (rs.isEmpty()) {
            return null;
        }
        return rs.getFirst();
    }

    @Override
    public UserType findByEmail(String email) {
        return userJPARepository.findByEmail(email);
    }

    @Override
    public void delete(UserType userType) {
        userJPARepository.delete(userType);
    }

}
