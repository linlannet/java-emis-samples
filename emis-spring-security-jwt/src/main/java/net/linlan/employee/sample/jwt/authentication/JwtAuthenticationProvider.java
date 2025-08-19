package net.linlan.employee.sample.jwt.authentication;

import java.security.interfaces.RSAPublicKey;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsChecker;
import org.springframework.security.core.userdetails.UserDetailsService;

import net.linlan.employee.sample.jwt.configuration.JwtProperties;


public final class JwtAuthenticationProvider implements AuthenticationProvider {

    /**
     * Performs authentication with the same contract as
     * {@link AuthenticationManager#authenticate(Authentication)}
     * .
     *
     * @param authentication the authentication request object.
     * @return a fully authenticated object including credentials. May return
     * <code>null</code> if the <code>AuthenticationProvider</code> is unable to support
     * authentication of the passed <code>Authentication</code> object. In such a case,
     * the next <code>AuthenticationProvider</code> that supports the presented
     * <code>Authentication</code> class will be tried.
     * @throws AuthenticationException if authentication fails.
     */
    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        JwtAuthenticationToken authenticationToken = (JwtAuthenticationToken) authentication;
        // 公钥
        RSAPublicKey publicKey = jwtProperties.getRsaPublicKey();
        String username = JwtUtils.getUserNameFromToken((String) authenticationToken.getPrincipal(),
            publicKey);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        userDetailsChecker.check(userDetails);
        return new UsernamePasswordAuthenticationToken(userDetails.getUsername(),
            userDetails.getPassword(), userDetails.getAuthorities());
    }

    /**
     * Returns <code>true</code> if this <Code>AuthenticationProvider</code> supports the
     * indicated <Code>Authentication</code> object.
     * <p>
     * Returning <code>true</code> does not guarantee an
     * <code>AuthenticationProvider</code> will be able to authenticate the presented
     * instance of the <code>Authentication</code> class. It simply indicates it can
     * support closer evaluation of it. An <code>AuthenticationProvider</code> can still
     * return <code>null</code> from the {@link #authenticate(Authentication)} method to
     * indicate another <code>AuthenticationProvider</code> should be tried.
     * </p>
     * <p>
     * Selection of an <code>AuthenticationProvider</code> capable of performing
     * authentication is conducted at runtime the <code>ProviderManager</code>.
     * </p>
     *
     * @param authentication
     * @return <code>true</code> if the implementation can more closely evaluate the
     * <code>Authentication</code> class presented
     */
    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.isAssignableFrom(JwtAuthenticationToken.class);
    }

    private final UserDetailsService userDetailsService;

    private final UserDetailsChecker userDetailsChecker;

    private final JwtProperties      jwtProperties;

    public JwtAuthenticationProvider(UserDetailsService userDetailsService,
                                     UserDetailsChecker userDetailsChecker,
                                     JwtProperties jwtProperties) {
        this.userDetailsService = userDetailsService;
        this.userDetailsChecker = userDetailsChecker;
        this.jwtProperties = jwtProperties;
    }
}
