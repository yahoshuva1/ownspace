package com.ownspace.controller;

import com.ownspace.models.ApplicationUser;
import com.ownspace.service.DiscoveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/discovery")
public class DiscoveryController {

    private final DiscoveryService discoveryService;

    @Autowired
    public DiscoveryController(DiscoveryService discoveryService){
        this.discoveryService = discoveryService;
    }

//    @GetMapping("/users")
//    public List<ApplicationUser> searchForUsers(@RequestParam String searchTerm){
//        return discoveryService.searchForUsers(searchTerm);
//    }

    @GetMapping("/users")
    public List<ApplicationUser> searchForUsers(
            @RequestParam String searchTerm){

        System.out.println("Controller received = [" + searchTerm + "]");

        return discoveryService.searchForUsers(searchTerm);
    }
}
