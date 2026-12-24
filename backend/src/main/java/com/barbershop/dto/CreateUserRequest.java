
package com.barbershop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreateUserRequest {

    @NotBlank(message = "Full name is required")
    @Size(
        min = 2,
        max = 100,
        message = "Full name must be between 2 and 100 characters"
    )
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(
        min = 8,
        message = "Password must contain at least 8 characters"
    )
    private String password;

    @NotBlank(message = "Phone number is required")
    @Pattern(
        regexp = "^(09|07)[0-9]{8}$",
        message = "Enter a valid Ethiopian mobile number starting with 09 (Ethio telecom) or 07 (Safaricom)"
    )
    private String phoneNumber;

    public CreateUserRequest() {
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {

        if (phoneNumber == null) {
            this.phoneNumber = null;
            return;
        }

        // Remove spaces, hyphens, and parentheses.
        String cleaned = phoneNumber.replaceAll("[\\s()-]", "");

        // Convert international format to local format.
        if (cleaned.startsWith("+251")) {
            cleaned = "0" + cleaned.substring(4);
        }

        this.phoneNumber = cleaned;
    }
}
