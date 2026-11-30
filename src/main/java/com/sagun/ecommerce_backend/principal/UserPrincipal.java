package com.sagun.ecommerce_backend.principal;

import com.sagun.ecommerce_backend.entity.User;
import lombok.Getter;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class UserPrincipal implements UserDetails {

    private final String username;
    private final String phoneNumber;
    private final List<SimpleGrantedAuthority> roles;


    private UserPrincipal (String username, String phoneNumber,List<SimpleGrantedAuthority> roles){
        this.phoneNumber = phoneNumber;
        this.username = username;
        this.roles = roles;
    }

    public static UserPrincipal from(User user){
        List<SimpleGrantedAuthority> authorities = user.getRoles().stream().map(role -> new SimpleGrantedAuthority("ROLE_" + role.name())).toList();
        return new UserPrincipal(user.getUsername(),user.getPhoneNumber(),authorities);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.roles;
    }

    @Override
    public @Nullable String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return this.username;
    }
}
