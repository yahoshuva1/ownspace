package com.ownspace.repositories;

import com.ownspace.models.ApplicationUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<ApplicationUser, Integer> {

      Optional<ApplicationUser> findByUsername(String username);
      List<ApplicationUser> findByUsernameLikeIgnoreCase(String username);


//            Optional<ApplicationUser> findByUsername(String username);
//
//            List<ApplicationUser> findByUsernameContainingIgnoreCase(String username);

      }


