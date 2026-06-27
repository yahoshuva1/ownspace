//package com.ownspace;
//
//import com.ownspace.models.ApplicationUser;
//import com.ownspace.models.Role;
//import com.ownspace.repositories.RoleRepository;
//import com.ownspace.repositories.UserRepository;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.context.annotation.Bean;
//
//import java.util.HashSet;
//
//@SpringBootApplication
//public class OwnspaceApplication {
//
//    public static void main(String[] args) {
//        SpringApplication.run(OwnspaceApplication.class, args);
//    }
//
//    @Bean
//    CommandLineRunner runner(RoleRepository roleRepository, UserRepository userRepository){
//        return args->{
//
//            roleRepository.save(new Role(1, "USER"));
//                ApplicationUser u = new ApplicationUser();
//                     u.setFirstName("yaho");
//                     u.setLastName("p");
//        HashSet<Role> roles = new HashSet<>();
//        roles.add(roleRepository.findByAuthority("USER").get());
//        u.setAuthorities(roles);
//        userRepository.save(u);
//        };
//    }
//}
package com.ownspace;

import com.ownspace.config.RSAKeyProperties;
import com.ownspace.models.ApplicationUser;
import com.ownspace.models.Role;
import com.ownspace.repositories.RoleRepository;
import com.ownspace.repositories.UserRepository;
import com.ownspace.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.HashSet;
import java.util.Set;


@EnableConfigurationProperties(RSAKeyProperties.class)
@SpringBootApplication(scanBasePackages = "com.ownspace")
@EnableAsync
public class OwnspaceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OwnspaceApplication.class, args);
    }

    @Bean
    public CommandLineRunner runner(
            RoleRepository roleRepository,
            UserService userService) {

        return args -> {

            // Create USER role if it doesn't exist
            Role userRole = roleRepository
                    .findByAuthority("USER")
                    .orElseGet(() -> {
                        Role role = new Role();
                        role.setAuthority("USER");
                        return roleRepository.save(role);
                    });

            //By service
//            ApplicationUser u = new ApplicationUser();
//            u.setFirstName("Yaho");
//            u.setLastName("Koder");
//
//            userService.registerUser(u);



            // Create sample user
//            ApplicationUser user = new ApplicationUser();
//            user.setFirstName("yaho");
//            user.setLastName("p");
//
//            Set<Role> roles = new HashSet<>();
//            roles.add(userRole);
//
//            user.setAuthorities(roles);
//
//            userRepository.save(user);

        };
    }
}