package net.linlan.employee.sample.jwt.configuration;

import java.util.UUID;

import net.linlan.employee.sample.jwt.authentication.UnAuthenticationHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.web.ErrorProperties;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.ExceptionHandlingConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import net.linlan.employee.sample.jwt.authentication.JwtAuthenticationConfigurer;

import static org.springframework.http.HttpMethod.*;
import static org.springframework.security.config.Customizer.withDefaults;


@Configuration
public class JwtSampleSecurityConfiguration {

    private final ApplicationContext context;

    public Customizer<AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry> withHttpAuthorizeRequests() {
        return registry -> {
            registry.requestMatchers(new AntPathRequestMatcher(errorProperties.getPath()),
                            new AntPathRequestMatcher("/index", HttpMethod.GET.toString()),
                            new AntPathRequestMatcher("/sso/initiator", HttpMethod.POST.toString()),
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
    public SecurityFilterChain jwtSecurityFilterChain(HttpSecurity http) throws Exception {
        JwtAuthenticationConfigurer configurer = new JwtAuthenticationConfigurer(context);
        // 系统配置
        http
                //静态资源
                .authorizeHttpRequests(withHttpAuthorizeRequests())
                //CSRF
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
        ;
        http.apply(configurer);
        return http.build();
    }

    /**
     * 用户详情
     *
     * @return {@link UserDetailsService}
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> User.withUsername(username).password(UUID.randomUUID().toString())
                .roles("USER").build();
    }

    /**
     * 配置密码加密
     *
     * @return {@link PasswordEncoder}
     */
    @Bean
    @ConditionalOnMissingBean(value = PasswordEncoder.class)
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    private final ErrorProperties errorProperties;

    public JwtSampleSecurityConfiguration(ApplicationContext context,
                                          ServerProperties errorProperties) {
        this.context = context;
        this.errorProperties = errorProperties.getError();
    }
}
