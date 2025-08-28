package com.myspot.backend.services;

import com.myspot.backend.entities.Customer;
import com.myspot.backend.repositories.CustomerRepository;
import com.myspot.backend.security.CustomUserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Custom User Details Service - FIXED VERSION
 */
@Service("customUserDetailsService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {
    
    private final CustomerRepository customerRepository;
    
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByEmailAddress(email)
                .orElseThrow(() -> 
                    new UsernameNotFoundException("User not found with email: " + email));
        
        return CustomUserPrincipal.create(customer);
    }
    
    public UserDetails loadUserById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> 
                    new UsernameNotFoundException("User not found with id: " + id));
        
        return CustomUserPrincipal.create(customer);
    }
}