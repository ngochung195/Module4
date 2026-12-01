package com.codegym.configuration;

import com.codegym.model.Role;
import com.codegym.model.User;
import com.codegym.repository.RoleRepository;
import com.codegym.repository.UserRepository;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataSeedingListener implements ApplicationListener<ContextRefreshedEvent> {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    private boolean alreadySetup = false;

    public DataSeedingListener(UserRepository userRepository,
                               RoleRepository roleRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void onApplicationEvent(ContextRefreshedEvent event) {
        if (alreadySetup) {
            return;
        }

        Role roleAdmin = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));
        Role roleMember = roleRepository.findByName("ROLE_MEMBER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_MEMBER")));

        // Admin account: has both ROLE_ADMIN and ROLE_MEMBER
        if (userRepository.findByEmail("admin@gmail.com").isEmpty()) {
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(roleAdmin);
            adminRoles.add(roleMember);
            User admin = new User("admin@gmail.com", passwordEncoder.encode("123456"), adminRoles);
            userRepository.save(admin);
        }

        // Member account: has ROLE_MEMBER
        if (userRepository.findByEmail("member@gmail.com").isEmpty()) {
            Set<Role> memberRoles = new HashSet<>();
            memberRoles.add(roleMember);
            User member = new User("member@gmail.com", passwordEncoder.encode("123456"), memberRoles);
            userRepository.save(member);
        }

        alreadySetup = true;
    }
}
