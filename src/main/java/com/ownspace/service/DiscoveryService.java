package com.ownspace.service;

import com.ownspace.models.ApplicationUser;
import com.ownspace.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DiscoveryService {

    private final UserRepository userRepository;
    //  private final DiscoveryUserComparator discoveryUserComparator;

    @Autowired
    public DiscoveryService(UserRepository userRepository) {
        this.userRepository = userRepository;
        //  this.discoveryUserComparator = new DiscoveryUserComparator();
    }

    public List<ApplicationUser> searchForUsers(String searchTerm) {
        List<ApplicationUser> usersByUsername = userRepository.findByUsernameLikeIgnoreCase("%" + searchTerm + "%");

        List<ApplicationUser> allUsers = new ArrayList<>();
        allUsers.addAll(usersByUsername);

        allUsers = allUsers.stream().distinct().collect(Collectors.toList());
       // Collections.sort(allUsers);

        return allUsers;
    }

//    public List<ApplicationUser> searchForUsers(String searchTerm) {
//
//        searchTerm = searchTerm.trim();
//
//        System.out.println("Search Term = [" + searchTerm + "]");
//
//        List<ApplicationUser> users =
//                userRepository
//                        .findByUsernameContainingIgnoreCase(searchTerm);
//
//        System.out.println("Users Found = " + users.size());
//
//        return users;
//    }


}

