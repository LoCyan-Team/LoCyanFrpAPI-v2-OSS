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

package cn.daiyangcheng.locyanfrpapiv2.utils;

import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.Base64;

@Slf4j
public class Http {
    private final OkHttpClient client = new OkHttpClient();

    /**
     * GET 请求
     * @param url URL
     */
    public HTTPResponse getHttpRequest(String url) {
        Request.Builder builder = new Request.Builder();
        builder = builder.url(url);
        return send(builder);
    }

    /**
     * GET 请求
     * 附带 BasicAuth
     * @param url URL
     * @param username BasicAuth 用户名
     * @param password BasicAuth 密码
     */
    public HTTPResponse getHttpRequestWithBasicAuth(String url, String username, String password) {
        String encodedCredentials = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        Request.Builder builder = new Request.Builder();
        builder = builder.url(url)
                .header("Authorization", "Basic " + encodedCredentials);
        return send(builder);
    }

    /**
     * POST 请求
     * @param url URL
     * @param json JSON 数据
     */
    public HTTPResponse postHttpRequest(String url, String json) {
        Request.Builder builder = new Request.Builder();
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        builder = builder.url(url)
                .header("Content-Type", "application/json")
                .post(body);
        return send(builder);
    }

    /**
     * POST 请求
     * @param url URL
     * @param formData MultipartBody.Builder 对象构建表单请求
     * @param headers 请求头
     */
    public HTTPResponse postHttpRequest(String url, MultipartBody.Builder formData, Headers headers) {
        Request.Builder builder = new Request.Builder();
        builder = builder.url(url)
                .headers(headers)
                .post(formData.build());
        return send(builder);
    }

    /**
     * POST 请求
     * 附带请求头
     * @param url URL
     * @param json JSON 数据
     * @param headers 请求头
     */
    public HTTPResponse postHttpRequest(String url, String json, Headers headers) {
        Request.Builder builder = new Request.Builder();
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        builder = builder.url(url)
                .headers(headers)
                .post(body);
        return send(builder);
    }

    public record HTTPResponse(String body, Headers headers, Integer statusCode) {
    }

    @Nullable
    private HTTPResponse send(Request.Builder builder) {
        builder = builder.header("User-Agent", "LoCyanFrp/1.0 (API)");
        try (Response response = client.newCall(builder.build()).execute()) {
            assert response.body() != null;
            return new HTTPResponse(response.body().string(), response.headers(), response.code());
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            return null;
        }
    }

//    public Map<String, Object> getHttpRequestWithHeader(String url) {
//        Map<String, Object> rs = new HashMap<>();
//        OkHttpClient client = new OkHttpClient();
//        Request request = new Request.Builder().url(url).addHeader("Authorization", "c5dc2cb58fc007656aae89271fe0d76e").build();
//        try (Response response = client.newCall(request).execute()) {
//            assert response.body() != null;
//            rs.put("body", response.body().string());
//            rs.put("status", response.code());
//            return rs;
//        } catch (IOException e) {
//            logger.error(e.getMessage());
//            return rs;
//        }
//    }

}