package net.linlan.employee.sample.oidc.controller;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.jackson2.OAuth2ClientJackson2Module;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;


@Controller
public class IndexController {

    public static final String            INDEX = "/index";

    private OAuth2AuthorizedClientService authorizedClientService;

    @Autowired
    public void setAuthorizedClientService(OAuth2AuthorizedClientService authorizedClientService) {
        this.authorizedClientService = authorizedClientService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/index";
    }

    @RequestMapping(INDEX)
    public String index(Model model) throws JsonProcessingException {
        OAuth2AuthenticationToken authentication = (OAuth2AuthenticationToken) SecurityContextHolder
            .getContext().getAuthentication();
        DefaultOidcUser principal = (DefaultOidcUser) authentication.getPrincipal();
        OAuth2AuthorizedClient authorizedClient = this.authorizedClientService.loadAuthorizedClient(
            authentication.getAuthorizedClientRegistrationId(), authentication.getName());
        if (authorizedClient != null) {
            OAuth2AccessToken accessToken = authorizedClient.getAccessToken();
            OAuth2RefreshToken refreshToken = authorizedClient.getRefreshToken();
            ClientRegistration clientRegistration = authorizedClient.getClientRegistration();
            OidcIdToken idToken = principal.getIdToken();
            OidcUser oidcUser = new OidcUserService()
                .loadUser(new OidcUserRequest(clientRegistration, accessToken, idToken));
            model.addAttribute("access_token", accessToken.getTokenValue());
            if (!Objects.isNull(refreshToken)) {
                model.addAttribute("refresh_token", refreshToken.getTokenValue());
            }
            model.addAttribute("id_token", idToken.getTokenValue());
            model.addAttribute("client_registration", OBJECT_MAPPER.writerWithDefaultPrettyPrinter()
                .writeValueAsString(clientRegistration));
            model.addAttribute("user_info", OBJECT_MAPPER.writerWithDefaultPrettyPrinter()
                .writeValueAsString(oidcUser.getUserInfo()));
        }
        Set<String> authorities = new LinkedHashSet<>();
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (authority instanceof OidcUserAuthority) {
                continue;
            }
            authorities.add(authority.getAuthority().replace("SCOPE_", ""));
        }
        model.addAttribute("authorities", authorities);

        return "index";
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    static {
        OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        OBJECT_MAPPER.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        OBJECT_MAPPER.registerModule(new JavaTimeModule());
        OBJECT_MAPPER.registerModule(new OAuth2ClientJackson2Module());
    }
}
