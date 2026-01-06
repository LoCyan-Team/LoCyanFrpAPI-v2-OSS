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

import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.SettingJPARepository;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.SettingType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NoticeServiceImpl implements NoticeService {

    private final SettingJPARepository settingJPARepository;

    @Autowired
    public NoticeServiceImpl(SettingJPARepository settingJPARepository) {
        this.settingJPARepository = settingJPARepository;
    }

    @Override
    public String getBroadcast() {
        SettingType settings = settingJPARepository.findByKey("broadcast");
        return settings.getValue();
    }

    @Override
    public void setBroadcast(String broadcast) {
        SettingType settings = settingJPARepository.findByKey("broadcast");
        settings.setValue(broadcast);
        settingJPARepository.save(settings);
    }

    @Override
    public String getAnnouncement() {
        SettingType settings = settingJPARepository.findByKey("announcement");
        return settings.getValue();
    }

    @Override
    public void setAnnouncement(String announcement) {
        SettingType settings = settingJPARepository.findByKey("announcement");
        settings.setValue(announcement);
        settingJPARepository.save(settings);
    }

}
