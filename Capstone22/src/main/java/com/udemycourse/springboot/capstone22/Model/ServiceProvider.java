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
public class ServiceProvider {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "Name cannot be empty")
    @Size(min = 2, message = "Name must be more than 3 letters")
    @Pattern(regexp = "^[a-zA-Z ]+$", message = "Name must contain letters only")
    @Column(columnDefinition = "varchar(50) not null")
    private String name;

    @NotEmpty(message = "Service type cannot be empty")
    @Pattern(regexp = "(?i)^(GROOMING|WALKING|VET|BOARDING)$", message = "Service type must be GROOMING, WALKING, VET or BOARDING")
    @Column(columnDefinition = "varchar(15) not null ")
    private String serviceType;

    @NotNull(message = "Available cannot be empty")
    @Column(columnDefinition = "boolean not null ")
    private Boolean available = true;

    @NotNull(message = "Rating cannot be empty")
    @Min(value = 0, message = "Rating must be at least 0")
    @Max(value = 5, message = "Rating must be at most 5")
    @Column(columnDefinition = "double not null ")
    private Double rating ;

    @Column(columnDefinition = "int not null")
    private Integer totalRatings ;

    @NotNull(message = "Balance cannot be empty")
    @PositiveOrZero(message = "Balance must be positive")
    @Column(columnDefinition = "double not null")
    private Double balance ;

    @NotEmpty(message = "Phone cannot be empty")
    @Pattern(regexp = "^(\\+966|0)5\\d{8}$", message = "Invalid phone number")
    @Column(columnDefinition = "varchar(15) not null")
    private String phone;


    @NotEmpty(message = "Email cannot be empty")
    @Email(message = "Invalid email format")
    @Column(columnDefinition = "varchar(50) not null unique")
    private String email;
}
