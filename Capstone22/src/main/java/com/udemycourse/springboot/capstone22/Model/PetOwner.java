package com.udemycourse.springboot.capstone22.Model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class PetOwner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "Name cannot be empty")
    @Size(min = 3, message = "Name must be more than 2 letters")
    @Pattern(regexp = "^[a-zA-Z ]+$", message = "Name must contain letters only")
    @Column(columnDefinition = "varchar(50) not null")
    private String name;

    @NotEmpty(message = "Email cannot be empty")
    @Email(message = "Invalid email format")
    @Column(columnDefinition = "varchar(50) not null unique")
    private String email;

    @NotEmpty(message = "Password cannot be empty")
    @Size(min = 6, message = "Password must be at least 6 characters")
    @Column(columnDefinition = "varchar(100) not null")
    private String password;

    @NotEmpty(message = "Phone cannot be empty")
    @Pattern(regexp = "^05\\d{8}$", message = "Invalid Saudi phone number")
    @Column(columnDefinition = "varchar(10) not null unique")
    private String phone;

    @NotNull(message = "Balance cannot be empty")
    @PositiveOrZero(message = "Balance must be positive")
    @Column(columnDefinition = "double not null ")
    private Double balance;



}
