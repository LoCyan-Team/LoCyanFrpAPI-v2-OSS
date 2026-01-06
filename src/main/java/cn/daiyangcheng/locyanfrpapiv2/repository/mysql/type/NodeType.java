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

package cn.daiyangcheng.locyanfrpapiv2.repository.mysql.type;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "nodes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NodeType {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id", nullable = false)
    private Long id;
    @Basic
    @Column(name = "name", nullable = false)
    private String name;
    @Basic
    @Column(name = "description")
    private String description;
    @Basic
    @Column(name = "hostname")
    private String hostname;
    @Basic
    @Column(name = "ip")
    private String ip;
    @Basic
    @Column(name = "port", nullable = false)
    private int port;
    @Basic
    @Column(name = "admin_port", nullable = false)
    private Integer adminPort;
    @Basic
    @Column(name = "admin_pass", nullable = false)
    private String adminPass;
    @Basic
    @Column(name = "token", nullable = false)
    private String token;
    @Basic
    @Column(name = "group")
    private String group;
    @Basic
    @Column(name = "status")
    private String status;
    @Basic
    @Column(name = "china", nullable = false)
    private boolean china;
    @Getter
    @Basic
    @Column(name = "allow_big_traffic", nullable = false)
    private boolean allowBigTraffic;
    @Basic
    @Column(name = "allow_udp", nullable = false)
    private boolean allowUdp;
    @Basic
    @Column(name = "allow_website", nullable = false)
    private boolean allowWebsite;
    @Basic
    @Column(name = "port_range", nullable = false)
    private String portRange;
}
