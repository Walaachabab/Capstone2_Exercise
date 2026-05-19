package com.udemycourse.springboot.capstone22.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class PetServiceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    //(FK)
    @NotNull(message = "Pet cannot be empty")
    @Positive(message = "Pet id must be positive")
    @Column(columnDefinition = "int not null")
    private Integer petId;

    //A single service provider may have more than one pet to care for....(FK)
    @NotNull(message = "Provider cannot be empty")
    @Positive(message = "Provider id must be positive")
    @Column(columnDefinition = "int not null")
    private Integer providerId;


    @NotEmpty(message = "Service type cannot be empty")
    @Pattern(regexp = "(?i)^(GROOMING|WALKING|VET|BOARDING)$", message = "Service type must be GROOMING, WALKING, VET or BOARDING")
    @Column(columnDefinition = "varchar(15) not null")
    private String serviceType;


    @NotNull(message = "Price cannot be empty")
    @Positive(message = "Price must be positive")
    @Column(columnDefinition = "double not null ")
    private Double price;


//    @Column(columnDefinition = "varchar(10) not null default 'NORMAL' check(priority in ('URGENT','NORMAL'))")
//    private String priority = "NORMAL";


   // @Column(columnDefinition = "varchar(15)  default 'PENDING' ")
   @Column(columnDefinition = "varchar(15) not null default 'PENDING' ")
   private String status = "PENDING";

    @NotNull(message = "Date cannot be empty")
   // @Future(message = "Date must be in the future")
    @Column(columnDefinition = "date not null")
    private LocalDate requestDate;

    @Column(columnDefinition = "double default 0")
    private Double rating = 0.0;


//    @NotEmpty(message = "Priority cannot be empty")
//    @Pattern(regexp = "^(NORMAL|URGENT)$", message = "Priority must be NORMAL or URGENT")
//    @Column(columnDefinition = "varchar(15) not null")
//    private String priority;

}
