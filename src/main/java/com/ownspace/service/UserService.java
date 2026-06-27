package com.ownspace.service;

import com.ownspace.exception.EmailAlreadyTakenException;
import com.ownspace.exception.EmailFailedToSendException;
import com.ownspace.exception.IncorrectVerificationCodeException;
import com.ownspace.exception.UserDoesNotExistException;
import com.ownspace.models.ApplicationUser;
import com.ownspace.models.RegistrationObject;
import com.ownspace.models.Role;
import com.ownspace.repositories.RoleRepository;
import com.ownspace.repositories.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final MailService mailService;
    private final PasswordEncoder passwordEncoder;



    public UserService(UserRepository userRepo, RoleRepository roleRepo, MailService mailService,PasswordEncoder passwordEncoder) {

        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.mailService = mailService;
        this.passwordEncoder = passwordEncoder;
    }

   public ApplicationUser registerUser(RegistrationObject ro){

        ApplicationUser user = new ApplicationUser();
        user.setFirstName(ro.getFirstName());
        user.setLastName(ro.getLastName());
        user.setEmail(ro.getEmail());
        user.setDobBirth(ro.getDobBirth());

       String name = user.getFirstName()+user.getLastName();

       boolean nameTaken = true;

       String tempName = "";

       while (nameTaken) {
           tempName = generateUsername(name);

           if (userRepo.findByUsername(tempName).isEmpty()) {
               nameTaken = false;
           }

       }

       user.setUsername(tempName);


        Set<Role> roles = user.getAuthorities();
        roles.add(roleRepo.findByAuthority("USER").get());
        user.setAuthorities(roles);
       try {
           return userRepo.save(user);
       } catch (Exception e) {
           throw new EmailAlreadyTakenException();
       }

   }

    private String generateUsername(String name) {
        long generatedNumber = (long) Math.floor(Math.random() * 1_000);
        return name + generatedNumber;
    }

    public ApplicationUser getUserByUsername(String username) {
        return userRepo.findByUsername(username).orElseThrow(UserDoesNotExistException::new);
    }

    public ApplicationUser updateUser(ApplicationUser user) {
        try {
            return userRepo.save(user);
        } catch (Exception e) {
            throw new EmailAlreadyTakenException();
        }
    }

    public ApplicationUser setPassword(String username, String password) {

        ApplicationUser user = userRepo.findByUsername(username).orElseThrow(UserDoesNotExistException::new);

        String encodedPassword = passwordEncoder.encode(password);

        user.setPassword(encodedPassword);

        return userRepo.save(user);
    }

    private Long generateVerificationNumber() {
        return (long)(Math.random() * 900000) + 100000;
    }

    public ApplicationUser verifyEmail(String username, Long code) {
        ApplicationUser user = userRepo.findByUsername(username).orElseThrow(UserDoesNotExistException::new);

        if (code.equals(user.getVerification())) {
            user.setEnabled(true);
            user.setVerification(null);
            return userRepo.save(user);
        } else {
            throw new IncorrectVerificationCodeException();
        }

    }

    public void generateEmailVerification(String username) {

        ApplicationUser user =
                userRepo.findByUsername(username)
                        .orElseThrow(UserDoesNotExistException::new);

        Long otp = generateVerificationNumber();

        user.setVerification(otp);

        userRepo.save(user);

        try {

            mailService.sendEmail(
                    user.getEmail(),
                    "OwnSpace Verification Code",
                    "Your OTP is: " + otp
            );

        } catch (Exception e) {

            throw new EmailFailedToSendException();
        }
    }




    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        ApplicationUser u = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Set<GrantedAuthority> authorities = u.getAuthorities()
                .stream()
                .map(role -> new SimpleGrantedAuthority(role.getAuthority()))
                .collect(Collectors.toSet());

        UserDetails ud = new User(u.getUsername(), u.getPassword(), authorities);

        return ud;
    }

    public ApplicationUser getUserById(Integer userId) {
        return userRepo.findById(userId).orElseThrow(UserDoesNotExistException::new);
    }

    public List<ApplicationUser> getAllUserById(List<Integer> userIds) {
        return userRepo.findAllById(userIds);
    }

}
