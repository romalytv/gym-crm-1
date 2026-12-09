package com.gym.crm.service;

public interface CredentialsGenerator {

    String generateUsername(String firstName, String lastName);

    String generatePassword();
}
