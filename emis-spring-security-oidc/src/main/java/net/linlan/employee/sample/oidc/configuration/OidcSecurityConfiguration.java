package net.linlan.employee.sample.oidc.configuration;

import org.springframework.boot.actuate.autoconfigure.endpoint.web.WebEndpointProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import static org.springframework.security.config.Customizer.withDefaults;


@Configuration
public class OidcSecurityConfiguration {

    public Customizer<AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry> withHttpAuthorizeRequests() {
        return registry -> {
            registry.requestMatchers(new OrRequestMatcher(
                                    new AntPathRequestMatcher("/index", HttpMethod.GET.toString()),
                                    new AntPathRequestMatcher("/login", HttpMethod.GET.toString())),
                            new AntPathRequestMatcher("/css/**", HttpMethod.GET.toString()),
                            new AntPathRequestMatcher("/js/**", HttpMethod.GET.toString()),
                            new AntPathRequestMatcher("/images/**", HttpMethod.GET.toString()),
                            new AntPathRequestMatcher("/webjars/**", HttpMethod.GET.toString()),
                            new AntPathRequestMatcher("/favicon.ico", HttpMethod.GET.toString()),
                            new AntPathRequestMatcher("/actuator/health", HttpMethod.GET.toString()))
                    .permitAll();
            registry.anyRequest().authenticated();
        };
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   ClientRegistrationRepository clientRegistrationRepository) throws Exception {
        // @formatter:off
        //静态资源
        http.authorizeHttpRequests(withHttpAuthorizeRequests());
        http.logout(logoutConfigurer -> {
                    logoutConfigurer.logoutUrl("/logout");
                    logoutConfigurer.invalidateHttpSession(true);
                    logoutConfigurer.clearAuthentication(true);
                    OidcClientInitiatedLogoutSuccessHandler oidcClientInitiatedLogoutSuccessHandler = new OidcClientInitiatedLogoutSuccessHandler(clientRegistrationRepository);
                    oidcClientInitiatedLogoutSuccessHandler.setPostLogoutRedirectUri("http://127.0.0.1:8080/login?logout");
                    logoutConfigurer.logoutSuccessHandler(oidcClientInitiatedLogoutSuccessHandler);
                })
                .oauth2Login(config -> {
                    config.loginPage("/login");
                    config.defaultSuccessUrl("/index",true);
                })
                .oauth2Client(withDefaults())
                //csrf
                .csrf(AbstractHttpConfigurer::disable);
        return http.build();
        // @formatter:on
    }

    private final WebEndpointProperties webEndpointProperties;

    public OidcSecurityConfiguration(WebEndpointProperties webEndpointProperties) {
        this.webEndpointProperties = webEndpointProperties;
    }
}
