package com.habulus.realestate.config;


import com.habulus.realestate.entity.Role;
import com.habulus.realestate.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;


@Configuration
@Profile("demo")
public class DemoAccountConfig {

    @Bean
    public ApplicationRunner initializeDemoAccounts(
            UserRepository repository,
            PasswordEncoder encoder,
            @Value("${DEMO_AGENT_PASSWORD}") String agentPassword,
            @Value("${DEMO_BUYER_PASSWORD}") String buyerPassword) {

        return args -> {

            if (agentPassword.length() < 12
                    || buyerPassword.length() < 12) {
                throw new IllegalArgumentException(
                        "Demo passwords must be at least 12 characters");
            }

            repository.findAll().forEach(user -> {

                if ("DISABLED".equals(user.getPassword())) {

                    String password =
                            user.getRole() == Role.AGENT
                                    ? agentPassword
                                    : buyerPassword;

                    user.setPassword(
                            encoder.encode(password));

                    repository.save(user);
                }
            });
        };
    }

}
