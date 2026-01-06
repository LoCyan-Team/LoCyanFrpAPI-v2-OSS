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

package cn.daiyangcheng.locyanfrpapiv2.controller;

import cn.daiyangcheng.locyanfrpapiv2.annotation.NeedAuthentication;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.SignType;
import cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type.UserType;
import cn.daiyangcheng.locyanfrpapiv2.repository.redis.type.SignTrafficCacheType;
import cn.daiyangcheng.locyanfrpapiv2.service.SignService;
import cn.daiyangcheng.locyanfrpapiv2.service.UserService;
import cn.daiyangcheng.locyanfrpapiv2.utils.RequestProcessUtils;
import cn.daiyangcheng.locyanfrpapiv2.utils.response.JsonResponse;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Calendar;
import java.util.concurrent.ThreadLocalRandom;

@RestController
public class SignController {

    private final JsonResponse builder = new JsonResponse();

    @Resource
    private SignService signService;

    @Resource
    private UserService userService;

    @Resource
    private RequestProcessUtils requestProcessUtils;

    @Value("${config.sign.max-value}")
    private int maxValue;

    @Value("${config.sign.min-value}")
    private int minValue;

    @NeedAuthentication
    @GetMapping("/sign")
    public ResponseEntity<Map<String, Object>> checkSign(
            @RequestParam("user_id") long userId
    ) {
        SignType sign = signService.findByUserId(userId);
        SignTrafficCacheType signCache = signService.findCacheByUserId(userId);
        // 若无记录则从未签到
        if (sign == null || signCache == null) {
            Map<String, Object> rs = new HashMap<>();
            rs.put("status", false);
            rs.put("sign_count", 0);
            rs.put("total_get_traffic", 0);
            return builder.success(rs);
        }

        Map<String, Object> rs = new HashMap<>();
        if (isAfterDay(signCache.getTime())) {
            rs.put("status", false);
        } else {
            rs.put("status", true);
        }
        rs.put("sign_count", sign.getTotalSign());
        rs.put("total_get_traffic", sign.getTotalTraffic());
        return builder.success(rs);
    }

    /**
     * 签到的时候数据单位是 GB, 但用户表中 traffic 的单位是 MB
     */
    @NeedAuthentication
    @PostMapping("/sign")
    public ResponseEntity<Map<String, Object>> sign(@RequestParam("user_id") long userId) {
        // 获取用户信息
        UserType user = userService.findById(userId);
        // 获取签到信息
        SignType sign = signService.findByUserId(userId);
        SignTrafficCacheType signCache = signService.findCacheByUserId(userId);

        long timestamp = System.currentTimeMillis();

        if (signCache == null) signService.saveCache(new SignTrafficCacheType(userId, 0, 0));
        signCache = signService.findCacheByUserId(userId);

        // 第一次签到
        if (sign == null) {
            // 生成从 minValue 到 maxValue 的随机数
            long signTraffic = ThreadLocalRandom.current().nextInt(minValue, maxValue + 1);
            // 更新签到表数据
            signService.save(new SignType(null, userId, 1, signTraffic));
            signService.saveCache(new SignTrafficCacheType(userId, signTraffic, timestamp));
            // 更新用户流量
            user.setTraffic(new BigDecimal(user.getTraffic()).add(BigDecimal.valueOf(signTraffic * 1024L)).toString());
            userService.save(user);
            Map<String, Object> rs = new HashMap<>();
            rs.put("get_traffic", signTraffic);
            rs.put("sign_count", 1);
            rs.put("total_get_traffic", signTraffic);
            rs.put("first_sign", true);
            return builder.success(rs);
        }

        if (isAfterDay(signCache.getTime())) {
            // 生成从 minValue 到 maxValue 的随机数
            int signTraffic = ThreadLocalRandom.current().nextInt(minValue, maxValue + 1);
            // 是第二天，执行预定流程
            // 更新签到数据
            sign.setTotalSign(sign.getTotalSign() + 1);
            sign.setTotalTraffic(sign.getTotalTraffic() + signTraffic);
            signService.save(sign);
            // 更新 Redis 数据
            signCache.setTime(timestamp);
            signCache.setTraffic(signTraffic);
            signService.saveCache(signCache);
            // 更新用户数据
            user.setTraffic(new BigDecimal(user.getTraffic()).add(BigDecimal.valueOf(signTraffic * 1024L)).toString());
            userService.save(user);
            Map<String, Object> rs = new HashMap<>();
            rs.put("get_traffic", signTraffic);
            rs.put("sign_count", sign.getTotalSign() + 1);
            rs.put("total_get_traffic", sign.getTotalTraffic() + signTraffic);
            rs.put("first_sign", false);
            return builder.success(rs);
        } else {
            return builder.forbidden("You're signed today.");
        }
    }

    /**
     * 判断是否为第二天
     * @param timestamp 上一次的时间
     */
    private boolean isAfterDay(long timestamp) {
        // 获取当前时间
        Calendar currentCalendar = Calendar.getInstance();

        // 获取目标时间
        Calendar targetCalendar = Calendar.getInstance();
        targetCalendar.setTimeInMillis(timestamp);

        boolean isAfter = currentCalendar.after(targetCalendar);
        
        // 判断目标日期是否为第二天
        return !isSameDay(currentCalendar, targetCalendar) && isAfter;
    }
    private boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
            && cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH)
            && cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH);
    }
}
