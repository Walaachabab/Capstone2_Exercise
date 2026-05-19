package com.udemycourse.springboot.capstone22.Service;

import com.udemycourse.springboot.capstone22.Api.ApiException;
import com.udemycourse.springboot.capstone22.Model.PetOwner;
import com.udemycourse.springboot.capstone22.Repository.PetOwnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PetOwnerService {

    private final PetOwnerRepository petOwnerRepository;

    // GET
    public List<PetOwner> getAllOwners() {
        return petOwnerRepository.findAll();
    }


    // Add new owner
    public void addOwner(PetOwner petOwner) {
        // Check if email already exists
        if (petOwnerRepository.existsByEmail(petOwner.getEmail())) {
            throw new ApiException("Email already exists");
        }
        // Check if phone already exists
        if (petOwnerRepository.existsByPhone(petOwner.getPhone())) {
            throw new ApiException("Phone already exists");
        }
        petOwnerRepository.save(petOwner);
    }

    // UPDATE
    // Update owner
    public void updateOwner(Integer id, PetOwner petOwner) {
        // Check if owner exists
        PetOwner oldOwner = petOwnerRepository.findPetOwnerById(id);
        if (oldOwner == null) {
            throw new ApiException("Owner not found");
        }
        oldOwner.setName(petOwner.getName());
        oldOwner.setEmail(petOwner.getEmail());
        oldOwner.setPhone(petOwner.getPhone());
        petOwnerRepository.save(oldOwner);
    }

    // DELETE
    // Delete owner
    public void deleteOwner(Integer id) {
        // Check if owner exists
        PetOwner owner = petOwnerRepository.findPetOwnerById(id);
        if (owner == null) {
            throw new ApiException("Owner not found");
        }
        petOwnerRepository.delete(owner);
    }

    // Extra: 1
    // Deposit owner balance
    public void deposit(Integer id, Double amount) {
        // Check if owner exists
        PetOwner owner = petOwnerRepository.findPetOwnerById(id);
        if (owner == null) {
            throw new ApiException("Owner not found");
        }
        // Check if amount is greater than 0
        if (amount <= 0) {
            throw new ApiException("Amount must be greater than 0");
        }
        // Add amount to balance
        owner.setBalance(owner.getBalance() + amount);
        petOwnerRepository.save(owner);
    }


}
