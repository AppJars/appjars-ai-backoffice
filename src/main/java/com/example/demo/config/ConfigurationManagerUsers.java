package com.example.demo.config;

import com.appjars.configurationmanager.service.UserProvider;
import com.appjars.usermanager.model.UserDto;
import com.appjars.usermanager.service.UserService;
import com.vaadin.flow.spring.security.AuthenticationContext;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Configuration Manager needs to know who the current user is and which users exist, to store and
 * administer per-user configurations. Both answers come from User Manager.
 */
@Component
public class ConfigurationManagerUsers implements UserProvider {

    private final AuthenticationContext authenticationContext;
    private final UserService userService;

    public ConfigurationManagerUsers(AuthenticationContext authenticationContext, UserService userService) {
        this.authenticationContext = authenticationContext;
        this.userService = userService;
    }

    @Override
    public String getPrincipalUsername() {
        return authenticationContext.getPrincipalName().orElse("");
    }

    @Override
    public List<String> getAllUsernames() {
        return userService.findAll().stream().map(UserDto::getUsername).toList();
    }
}
