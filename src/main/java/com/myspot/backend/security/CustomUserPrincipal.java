package com.myspot.backend.security;

import com.myspot.backend.entities.Customer;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Custom User Principal
 * 
 * Represents authenticated user in Spring Security context
 */
@Data
@AllArgsConstructor
public class CustomUserPrincipal implements UserDetails {
    
    private Long customerId;
    private String email;
    private String password;
    private boolean active;
    private boolean emailVerified;
    private Collection<? extends GrantedAuthority> authorities;
    
    public static CustomUserPrincipal create(Customer customer) {
        Collection<GrantedAuthority> authorities = Collections.singletonList(
            new SimpleGrantedAuthority("ROLE_CUSTOMER")
        );
        
        return new CustomUserPrincipal(
            customer.getCustomerId(),
            customer.getEmailAddress(),
            customer.getPasswordHash(),
            customer.getIsActive(),
            customer.getEmailVerified(),
            authorities
        );
    }
    
    @Override
    public String getUsername() {
        return email;
    }
    
    @Override
    public String getPassword() {
        return password;
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    @Override
    public boolean isEnabled() {
        return active;
    }
}