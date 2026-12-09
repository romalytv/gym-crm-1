package com.gym.crm.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Getter
@Setter
@ToString
public class Trainee extends User {

    private Long userId;
    private LocalDate dateOfBirth;
    private String address;
}
