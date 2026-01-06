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
@Table(name = "proxies")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProxyType {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id", nullable = false)
    private Long id;
    @Basic
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Basic
    @Column(name = "proxy_name", nullable = false)
    private String proxyName;
    @Basic
    @Column(name = "proxy_type")
    private String proxyType;
    @Basic
    @Column(name = "local_ip")
    private String localIp;
    @Basic
    @Column(name = "local_port")
    private int localPort;
    @Basic
    @Column(name = "remote_port")
    private Integer remotePort;
    @Basic
    @Column(name = "use_encryption", nullable = false)
    private Boolean useEncryption;
    @Basic
    @Column(name = "use_compression", nullable = false)
    private Boolean useCompression;
    @Basic
    @Column(name = "domain")
    private String domain;
    @Basic
    @Column(name = "locations")
    private String locations;
    @Basic
    @Column(name = "host_header_rewrite")
    private String hostHeaderRewrite;
    @Basic
    @Column(name = "sk")
    private String secretKey;
    @Basic
    @Column(name = "header_X-From-Where")
    private String headerXFromWhere;
    @Basic
    @Column(name = "status", nullable = false)
    private String status;
    @Basic
    @Column(name = "run_id", nullable = false)
    private String runId;
    @Basic
    @Column(name = "lastupdate")
    private String lastUpdate;
    @Basic
    @Column(name = "node", nullable = false)
    private Long node;
}
