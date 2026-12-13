package com.example.demo.config;

import com.appjars.dynamicmenu.utils.DynamicMenuAuthorityUtils;
import com.appjars.usermanager.model.AuthorityDto;
import com.appjars.usermanager.service.AuthorityService;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Tells Dynamic Menu which roles exist, so the menu item editor offers the real ones defined in
 * User Manager instead of its built-in placeholders. {@code @Primary} overrides the module default.
 */
@Primary
@Component
public class DynamicMenuAuthorities implements DynamicMenuAuthorityUtils {

    private final AuthorityService authorityService;

    public DynamicMenuAuthorities(AuthorityService authorityService) {
        this.authorityService = authorityService;
    }

    @Override
    public Set<String> getAvailableAuthorities() {
        return authorityService.findAll().stream().map(AuthorityDto::getName).collect(Collectors.toSet());
    }

    @Override
    public String getAnonymousAuthority() {
        return authorityService.findAnonymous().map(AuthorityDto::getName).orElse("ANONYMOUS");
    }
}
