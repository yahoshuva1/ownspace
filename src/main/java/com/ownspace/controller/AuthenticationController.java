package com.ownspace.controller;


import com.ownspace.exception.EmailAlreadyTakenException;
import com.ownspace.exception.IncorrectVerificationCodeException;
import com.ownspace.exception.InvalidCredentialsException;
import com.ownspace.exception.UserDoesNotExistException;
import com.ownspace.models.ApplicationUser;
import com.ownspace.models.LoginResponse;
import com.ownspace.models.RegistrationObject;
import com.ownspace.service.TokenService;
import com.ownspace.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {


    @Autowired
    private final UserService userService;
    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;


    public AuthenticationController(UserService userService, TokenService tokenService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.tokenService= tokenService;
        this.authenticationManager=authenticationManager;
    }

    // go to http://localhost:8000/auth/register
    @PostMapping("/register")
    public ApplicationUser registerUser(@RequestBody RegistrationObject ro) {

        return userService.registerUser(ro);
    }

    @ExceptionHandler({EmailAlreadyTakenException.class})
    public ResponseEntity<String> handleEmailTaken(){
        return new ResponseEntity<String>("The email you provided is already in use", HttpStatus.CONFLICT);
    }

    @PutMapping("/update/phone")
    public ApplicationUser updatePhoneNumber(@RequestBody LinkedHashMap<String, String> body) {

        String username = body.get("username");
        String phone = body.get("phone");

        ApplicationUser user = userService.getUserByUsername(username);

        user.setPhoneNumber(phone);

        return userService.updateUser(user);

    }

    @ExceptionHandler({UserDoesNotExistException.class})
    public ResponseEntity<String> handleUserDoesntExist(){
        return new ResponseEntity<String>("The user you are looking for doesn't exist", HttpStatus.NOT_FOUND);
    }

    @PostMapping("/email/code")
    public ResponseEntity<String> createEmailVerification(@RequestBody LinkedHashMap<String, String> body){

        userService.generateEmailVerification(body.get("username"));

        return new ResponseEntity<String>("Verification code generated, email sent", HttpStatus.OK);
    }

    @ExceptionHandler({IncorrectVerificationCodeException.class})
    public ResponseEntity<String> incorrectCodeHandler(){
        return new ResponseEntity<String>("The code provided does not match the users code", HttpStatus.CONFLICT);
    }

    @PostMapping("/email/verify")
    public ApplicationUser verifyEmail(@RequestBody LinkedHashMap<String, String> body) {

        Long code = Long.parseLong(body.get("code"));

        String username = body.get("username");

        return userService.verifyEmail(username, code);

    }

    @PutMapping("/update/password")
    public ApplicationUser updatePassword(@RequestBody LinkedHashMap<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        return userService.setPassword(username, password);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LinkedHashMap<String, String> body) throws InvalidCredentialsException {

        String username = body.get("username");
        String password = body.get("password");

        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));

            String token = tokenService.generateToken(auth);
            return new LoginResponse(userService.getUserByUsername(username), token);

        } catch(AuthenticationException e) {
            throw new InvalidCredentialsException();
        }
    }

    @ExceptionHandler({InvalidCredentialsException.class})
    public ResponseEntity<String> handleInvalidCredentials(){
        return new ResponseEntity<String>("Invalide credentials", HttpStatus.FORBIDDEN);
    }

    @GetMapping("/users/{username}")
    public ResponseEntity<ApplicationUser> getUserByUsername(@PathVariable String username) {
        ApplicationUser user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }

}
