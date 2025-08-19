package net.linlan.employee.sample.form.configuration;

import java.util.Arrays;

import net.linlan.employee.sample.form.authentication.FormAuthenticationFailureHandler;
import net.linlan.employee.sample.form.authentication.FormAuthenticationSuccessHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;


@Configuration
public class FormSampleSecurityConfiguration {

    @Bean
    public SecurityFilterChain formSecurityFilterChain(HttpSecurity http) throws Exception {
        //静态资源
        http.authorizeHttpRequests(registry -> {
            registry
                .requestMatchers(new AntPathRequestMatcher("/css/**", HttpMethod.GET.toString()),
                    new AntPathRequestMatcher("/js/**", HttpMethod.GET.toString()),
                    new AntPathRequestMatcher("/images/**", HttpMethod.GET.toString()),
                    new AntPathRequestMatcher("/webjars/**", HttpMethod.GET.toString()),
                    new AntPathRequestMatcher("/favicon.ico", HttpMethod.GET.toString()),
                    new AntPathRequestMatcher("/actuator/health", HttpMethod.GET.toString()))
                .permitAll();
            registry.anyRequest().authenticated();
        });
        http.formLogin(configurer -> {
            configurer.successHandler(new FormAuthenticationSuccessHandler());
            configurer.failureHandler(new FormAuthenticationFailureHandler());
        });
        http.csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails user = new User("emis", passwordEncoder.encode("linlan.net"), Arrays.asList());
        InMemoryUserDetailsManager inMemoryUserDetailsManager = new InMemoryUserDetailsManager();
        inMemoryUserDetailsManager.createUser(user);
        return inMemoryUserDetailsManager;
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
}
