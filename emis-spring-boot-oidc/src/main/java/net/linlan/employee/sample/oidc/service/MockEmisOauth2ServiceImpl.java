package net.linlan.employee.sample.oidc.service;

import me.zhyd.oauth.model.AuthUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 默认实现
 *
 */
public class MockEmisOauth2ServiceImpl implements EmisOauth2Service {

    private final Logger logger = LoggerFactory.getLogger(MockEmisOauth2ServiceImpl.class);

    /**
     * 换取系统用户ID
     *
     * @param authUser {@link AuthUser}
     * @return {@link Boolean}
     */
    @Override
    public String getSysUserCode(AuthUser authUser) {
        return DEFAULT_USER_CODE;
    }


    private static final String DEFAULT_USER_CODE = "system";
}
