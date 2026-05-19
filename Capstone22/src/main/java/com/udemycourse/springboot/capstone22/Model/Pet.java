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
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Because the owner may have more than one pet (FK)
    @NotNull(message = "Owner cannot be empty")
    @Positive(message = "Owner id must be positive")
    @Column(columnDefinition = "int not null")
    private Integer ownerId;


    @NotEmpty(message = "Name cannot be empty")
    @Size(min = 3, message = "Name must be more than 3 letters")
    @Pattern(regexp = "^[a-zA-Z ]+$", message = "Name must contain letters only")
    @Column(columnDefinition = "varchar(30) not null")
    private String name;

    @NotEmpty(message = "Type cannot be empty")
    @Pattern(regexp = "(?i)^(CAT|DOG|BIRD|OTHER)$", message = "Type must be CAT, DOG or BIRD")
    @Column(columnDefinition = "varchar(10) not null ")
    //    @Column(columnDefinition = "varchar(10) not null")
    private String type;

    @NotNull(message = "Age cannot be empty")
    @Positive(message = "Age must be positive")
    @Column(columnDefinition = "int not null")
    private Integer age;



    @Column(columnDefinition = "boolean  default false")
    private Boolean isAvailableForAdoption = false;



    @NotEmpty(message = "Health status cannot be empty")
  //  @Pattern(regexp = "^(NEEDS_CARE|CARED)$", message = "Status must be NEEDS_CARE or DONE")
    @Column(columnDefinition = "varchar(100) not null")
    private String healthStatus;

}
