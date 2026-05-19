package com.udemycourse.springboot.capstone22.Controller;


import com.udemycourse.springboot.capstone22.Api.ApiResponse;
import com.udemycourse.springboot.capstone22.Model.PetOwner;
import com.udemycourse.springboot.capstone22.Service.PetOwnerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/owner")
@RequiredArgsConstructor
public class PetOwnerController {

    private final PetOwnerService petOwnerService;

    // Get all owners
    @GetMapping("/get")
    public ResponseEntity<?> getAllOwners() {
        return ResponseEntity.status(200).body(petOwnerService.getAllOwners());
    }

    // Add new owner
    @PostMapping("/add")
    public ResponseEntity<?> addOwner(@RequestBody @Valid PetOwner petOwner) {
        petOwnerService.addOwner(petOwner);
        return ResponseEntity.status(200).body(new ApiResponse("Owner added successfully"));
    }

    // Update owner
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateOwner(@PathVariable Integer id, @RequestBody @Valid PetOwner petOwner) {

        petOwnerService.updateOwner(id, petOwner);
        return ResponseEntity.status(200).body(new ApiResponse("Owner updated successfully"));
    }

    // Delete owner
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteOwner(@PathVariable Integer id) {
        petOwnerService.deleteOwner(id);
        return ResponseEntity.status(200).body(new ApiResponse("Owner deleted successfully"));
    }

    // Deposit owner balance
    @PutMapping("/deposit/{id}/{amount}")
    public ResponseEntity<?> deposit(@PathVariable Integer id, @PathVariable Double amount) {
        petOwnerService.deposit(id, amount);
        return ResponseEntity.status(200).body(new ApiResponse("Balance deposited successfully"));
    }




}
