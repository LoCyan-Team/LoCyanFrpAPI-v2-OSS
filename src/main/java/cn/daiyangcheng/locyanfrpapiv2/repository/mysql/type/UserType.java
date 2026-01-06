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

package cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserType {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id", nullable = false, unique = true)
    private Long id;
    @Basic
    @Column(name = "username", nullable = false)
    private String username;
    @Basic
    @Column(name = "password", nullable = false)
    private String password;
    @Basic
    @Column(name = "email", nullable = false, unique = true)
    private String email;
    @Basic
    @Column(name = "traffic", nullable = false)
    private String traffic;
    @Basic
    @Column(name = "proxies", nullable = false)
    private int proxies;
    @Basic
    @Column(name = "`group`", nullable = false)
    private String group;
    @Basic
    @Column(name = "regtime", nullable = false)
    private String regtime;
    @Basic
    @Column(name = "status", nullable = false)
    private String status;
    @Basic
    @Column(name = "donate_amount")
    private Double donateAmount;
    @Basic
    @Column(name = "qq_social_uid")
    private String qqSocialUid;
    @Basic
    @Column(name = "real_person_count", nullable = false)
    private String realPersonCount;
}
