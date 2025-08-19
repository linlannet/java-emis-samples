package net.linlan.employee.sample.oidc.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 配置信息封装类
 */
@Data
@ConfigurationProperties(prefix = "oauth2.emis")
public class EmisOidcProperties {

    /**
     * client id
     */
    private String clientId;

    /**
     * client secret
     */
    private String clientSecret;

    /**
     * 授权端点
     */
    private String authorizeEndpoint;

    /**
     * token 端点
     */
    private String tokenEndpoint;

    /**
     * 用户信息断点
     */
    private String userinfoEndpoint;

    /**
     * client redirect uri
     */
    private String clientRedirectUri;
}
