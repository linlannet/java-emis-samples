package net.linlan.employee.sample.oidc.config;

import net.linlan.employee.sample.oidc.service.MockEmisOauth2ServiceImpl;
import net.linlan.employee.sample.oidc.service.EmisOauth2Service;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 配置
 *
 */
@Configuration
@EnableConfigurationProperties(EmisOidcProperties.class)
public class EmisConfiguration {

    /**
	* EmisOauth2Service
	*
	* @return {@link EmisOauth2Service}
	*/
   @Bean
   public EmisOauth2Service emisOauth2Service() {
	  return new MockEmisOauth2ServiceImpl();
   }

}