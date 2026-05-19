package com.udemycourse.springboot.capstone22.Controller;


import com.udemycourse.springboot.capstone22.Api.ApiResponse;
import com.udemycourse.springboot.capstone22.Model.Pet;
import com.udemycourse.springboot.capstone22.Service.PetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pet")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;

    // Get all pets
    @GetMapping("/get")
    public ResponseEntity<?> getAllPets() {
        return ResponseEntity.status(200).body(petService.getAllPets());
    }

    // Add new pet
    @PostMapping("/add")
    public ResponseEntity<?> addPet(@RequestBody @Valid Pet pet) {
        petService.addPet(pet);
        return ResponseEntity.status(200).body(new ApiResponse("Pet added successfully"));
    }

    // UPDATE -
    // Update pet
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updatePet(@PathVariable Integer id, @RequestBody @Valid Pet pet) {
        petService.updatePet(id, pet);
        return ResponseEntity.status(200).body(new ApiResponse("Pet updated successfully"));
    }

    // DELETE -
    // Delete pet
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deletePet(@PathVariable Integer id) {
        petService.deletePet(id);
        return ResponseEntity.status(200).body(new ApiResponse("Pet deleted successfully"));
    }

    // Extra:
    // Get all pets by owner
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<?> getPetsByOwnerId(@PathVariable Integer ownerId) {
        return ResponseEntity.status(200).body(petService.getPetsByOwnerId(ownerId));
    }

    // Extra: عرض الحيوان للتبني
    // Make pet available for adoption
    @PutMapping("/adoption/{petId}/{ownerId}")
    public ResponseEntity<?> makeAvailableForAdoption(@PathVariable Integer petId, @PathVariable Integer ownerId) {
        petService.makeAvailableForAdoption(petId, ownerId);
        return ResponseEntity.status(200).body(new ApiResponse("Pet is now available for adoption"));
    }

    // Extra: تبني حيوان
    // Adopt a pet
    @PutMapping("/adopt/{petId}/{newOwnerId}")
    public ResponseEntity<?> adoptPet(@PathVariable Integer petId, @PathVariable Integer newOwnerId) {
        petService.adoptPet(petId, newOwnerId);
        return ResponseEntity.status(200).body(new ApiResponse("Pet adopted successfully"));
    }


    @GetMapping("/adoption/available")
    public ResponseEntity<?> getAvailablePetsForAdoption() {
        return ResponseEntity.status(200).body(petService.getAvailablePetsForAdoption());
    }



    // Cancel adoption offer
    @PutMapping("/cancelAdoption/{petId}/{ownerId}")
    public ResponseEntity<?> cancelAdoption(@PathVariable Integer petId, @PathVariable Integer ownerId) {
        petService.cancelAdoption(petId, ownerId);
        return ResponseEntity.status(200).body(new ApiResponse("Adoption offer cancelled successfully"));
    }


}
