package net.linlan.employee.sample.jwt.controller;

import java.io.IOException;

import net.linlan.employee.sample.jwt.configuration.JwtProperties;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletResponse;


@Controller
@RequestMapping
public class SsoInitiatorController {

    public SsoInitiatorController(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    @PostMapping(value = "/sso/initiator")
    public void sso(HttpServletResponse response) throws IOException {
        response.sendRedirect(jwtProperties.getUrl());
    }

    private final JwtProperties jwtProperties;
}
