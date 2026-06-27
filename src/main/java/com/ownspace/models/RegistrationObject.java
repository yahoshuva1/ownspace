package com.ownspace.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationObject {

    private String firstName;
    private String lastName;
    private String email;
    private Date dobBirth;


}
