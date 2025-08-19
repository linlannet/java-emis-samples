package net.linlan.employee.sample.oidc.web;


import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import net.linlan.employee.sample.oidc.config.EmisOidcProperties;
import net.linlan.employee.sample.oidc.oauth.AuthEmisRequest;
import net.linlan.employee.sample.oidc.service.EmisOauth2Service;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import me.zhyd.oauth.model.AuthCallback;
import me.zhyd.oauth.model.AuthResponse;
import me.zhyd.oauth.model.AuthUser;
import me.zhyd.oauth.utils.AuthStateUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;


@Slf4j
@Controller
@RequestMapping({"/oauth2"})
public class Oauth2Controller {

    /**
     * emis login
     *
     * @param request {@link HttpServletRequest}
     * @return {@link String}
     */
    @RequestMapping({"/login/emis"})
    public String login(HttpServletRequest request) {
        log.debug("Redirect emis authentication");
        return "redirect:" + authEmisRequest.authorize((request.getParameter("state") == null ? AuthStateUtils.createState() : request.getParameter("state")));
    }

    /**
     * EMIS callback
     *
     * @param callback {@link AuthCallback}
     */
    @RequestMapping({"/callback/emis"})
    public void callback(AuthCallback callback) {
        log.debug("Reception emis callback");
        AuthResponse<?> rauthResponse = authEmisRequest.login(callback);
        AuthUser authUser = (AuthUser) rauthResponse.getData();
        log.debug("Get emis result: {}", JSON.toJSON(authUser));
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        HttpServletResponse response = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getResponse();
        try {

        } catch (Exception e) {

        }
    }


    private final EmisOauth2Service emisOauth2Service;

    private final AuthEmisRequest authEmisRequest;

    public Oauth2Controller(EmisOauth2Service emisOauth2Service, EmisOidcProperties oidcProperties) {
        this.emisOauth2Service = emisOauth2Service;
        this.authEmisRequest =  new AuthEmisRequest(oidcProperties);
    }
}
