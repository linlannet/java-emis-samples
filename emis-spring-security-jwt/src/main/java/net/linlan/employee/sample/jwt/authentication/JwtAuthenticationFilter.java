package net.linlan.employee.sample.jwt.authentication;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.util.ObjectUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


public class JwtAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

    /**
     *
     */
    public JwtAuthenticationFilter() {
        super("/jwt/sso");
    }

    /**
     * Performs actual authentication.
     * <p>
     * The implementation should do one of the following:
     * <ol>
     * <li>Return a populated authentication token for the authenticated user, indicating
     * successful authentication</li>
     * <li>Return null, indicating that the authentication process is still in progress.
     * Before returning, the implementation should perform any additional work required to
     * complete the process.</li>
     * <li>Throw an <tt>AuthenticationException</tt> if the authentication process
     * fails</li>
     * </ol>
     *
     * @param request  from which to extract parameters and perform the authentication
     * @param response the response, which may be needed if the implementation has to do a
     *                 redirect as part of a multi-stage authentication process (such as OIDC).
     * @return the authenticated user token, or null if authentication is incomplete.
     * @throws AuthenticationException if authentication fails.
     */
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request,
                                                HttpServletResponse response) throws AuthenticationException {
        // 请求头中获取token信息
        String token = request.getParameter("id_token");
        String targetUrl = request.getParameter("target_url");
        if (ObjectUtils.isEmpty(token)) {
            throw new JwtAuthenticationException("id_token 参数不存在");
        }
        // 自定义数据源获取用户信息
        JwtAuthenticationToken authenticationToken = new JwtAuthenticationToken(token);
        authenticationToken.setTargetUrl(targetUrl);
        authenticationToken.setDetails(this.authenticationDetailsSource.buildDetails(request));
        return getAuthenticationManager().authenticate(authenticationToken);
    }
}
