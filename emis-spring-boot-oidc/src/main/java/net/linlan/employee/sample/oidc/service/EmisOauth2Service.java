package net.linlan.employee.sample.oidc.service;

import me.zhyd.oauth.model.AuthUser;

public interface EmisOauth2Service {

    /**
     * 换取系统用户ID
     *
     * @param authUser {@link AuthUser}
     * @return {@link Boolean}
     */
    String getSysUserCode(AuthUser authUser);
}
