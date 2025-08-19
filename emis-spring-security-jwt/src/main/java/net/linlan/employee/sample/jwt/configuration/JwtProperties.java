package net.linlan.employee.sample.jwt.configuration;

import java.security.cert.CertificateException;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

import net.linlan.employee.sample.jwt.authentication.JwtUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

@Data
@ConfigurationProperties(prefix = "linlan.emis.jwt")
public class JwtProperties {

    /**
     * url
     */
    private String url;

    /**
     * 公钥
     */
    private String publicKey;

    /**
     * 获取解码后的证书内容
     */
    public RSAPublicKey getRsaPublicKey() {
        try {
            return (RSAPublicKey) JwtUtils
                .readPublicKey(new String(Base64.getDecoder().decode(this.getPublicKey())));
        } catch (CertificateException e) {
            throw new RuntimeException(e);
        }
    }
}
