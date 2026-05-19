package com.udemycourse.springboot.capstone22.Service;


import com.udemycourse.springboot.capstone22.Api.ApiException;
import com.udemycourse.springboot.capstone22.Email.EmailService;
import com.udemycourse.springboot.capstone22.Model.Pet;
import com.udemycourse.springboot.capstone22.Model.PetOwner;
import com.udemycourse.springboot.capstone22.Repository.PetOwnerRepository;
import com.udemycourse.springboot.capstone22.Repository.PetRepository;
import com.udemycourse.springboot.capstone22.WhatsApp.WhatsAppService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PetService {
    private final PetRepository petRepository;
    private final PetOwnerRepository petOwnerRepository;
    private final WhatsAppService whatsAppService;
    private final EmailService emailService;


    // GET
    public List<Pet> getAllPets() {
        return petRepository.findAll();
    }

    // ADD
    public void addPet(Pet pet) {
        PetOwner owner = petOwnerRepository.findPetOwnerById(pet.getOwnerId());
        if (owner == null) {
            throw new ApiException("Owner not found");
        }
        petRepository.save(pet);
    }

    // UPDATE
    public void updatePet(Integer id, Pet pet) {
        Pet oldPet = petRepository.findPetById(id);
        if (oldPet == null) {
            throw new ApiException("Pet not found");
        }
        oldPet.setName(pet.getName());
        oldPet.setType(pet.getType());
        oldPet.setAge(pet.getAge());
        oldPet.setHealthStatus(pet.getHealthStatus());
        petRepository.save(oldPet);
    }

    // DELETE
    public void deletePet(Integer id) {
        Pet pet = petRepository.findPetById(id);
        if (pet == null) {
            throw new ApiException("Pet not found");
        }
        petRepository.delete(pet);
    }


  // Extra 2: All pets belong to a specific owner
  public List<Pet> getPetsByOwnerId(Integer ownerId) {
      PetOwner owner = petOwnerRepository.findPetOwnerById(ownerId);
      if (owner == null) {
          throw new ApiException("Owner not found");
      }
      List<Pet> pets = petRepository.getPetsByOwnerId(ownerId);
      if (pets.isEmpty()) {
          throw new ApiException("No pets found for this owner");
      }
      return pets;
  }


    // Extra:3
// Make pet available for adoption
    public void makeAvailableForAdoption(Integer petId, Integer ownerId) {
        // Check if pet exists
        Pet pet = petRepository.findPetById(petId);
        if (pet == null) {
            throw new ApiException("Pet not found");
        }
        // Check if owner owns the pet
        if (!pet.getOwnerId().equals(ownerId)) {
            throw new ApiException("You are not the owner of this pet");
        }
        // Check if pet is not already available for adoption
        if (pet.getIsAvailableForAdoption()) {
            throw new ApiException("Pet is already available for adoption");
        }
        // Make pet available for adoption
        pet.setIsAvailableForAdoption(true);
        petRepository.save(pet);
    }

    // Extra:4
// Adopt a pet
    public void adoptPet(Integer petId, Integer newOwnerId) {
        // Check if pet exists
        Pet pet = petRepository.findPetById(petId);
        if (pet == null) {
            throw new ApiException("Pet not found");
        }
        // Check if pet is available for adoption
        if (!pet.getIsAvailableForAdoption()) {
            throw new ApiException("Pet is not available for adoption");
        }
        // Check if new owner exists
        PetOwner newOwner = petOwnerRepository.findPetOwnerById(newOwnerId);
        if (newOwner == null) {
            throw new ApiException("New owner not found");
        }
        // Check if new owner is not the same as current owner
        if (pet.getOwnerId().equals(newOwnerId)) {
            throw new ApiException("You already own this pet");
        }

        // Save old owner before changing
        PetOwner oldOwner = petOwnerRepository.findPetOwnerById(pet.getOwnerId()); // Because of the message

        // Transfer ownership
        pet.setOwnerId(newOwnerId);
        // تغير isAvailableForAdoption = false
        // Make pet unavailable for adoption
        pet.setIsAvailableForAdoption(false);
        petRepository.save(pet);


// Send WhatsApp to old owner
        whatsAppService.sendMessage(
                oldOwner.getPhone(),
                "🐾 مرحباً " + oldOwner.getName() + "!\n" +
                        newOwner.getName() + " تبنى " + pet.getName() + " بنجاح!\n" +
                        "للتواصل معه:\n" +
                        "الجوال: " + newOwner.getPhone()
        );



        // Send Email to old owner
        emailService.sendEmail(
                oldOwner.getEmail(),
                "🐾 تم تبني Pet!",
                "مرحباً " + oldOwner.getName() + "!\n" +
                        newOwner.getName() + " تبنى " + pet.getName() + " بنجاح!\n" +
                        "للتواصل معه: " + newOwner.getEmail()
        );


        // Send Email to old owner
        emailService.sendEmail(
                oldOwner.getEmail(),
                "🐾 تم تبني Pet!",
                "مرحباً " + oldOwner.getName() + "!\n" +
                        newOwner.getName() + " تبنى " + pet.getName() + " بنجاح!\n" +
                        "للتواصل معه:\n" +
                        "الإيميل: " + newOwner.getEmail() + "\n" +
                        "الجوال: " + newOwner.getPhone()
        );

    }

    // Extra: 5
    // Get all pets available for adoption
    public List<Pet> getAvailablePetsForAdoption() {
        List<Pet> pets = petRepository.getAvailablePetsForAdoption();
        if (pets.isEmpty()) {
            throw new ApiException("No pets available for adoption");
        }
        return pets;
    }



    // Extra 19 : Cancel adoption offer : يلغي عرض التبني
    public void cancelAdoption(Integer petId, Integer ownerId) {
        // Check if pet exists
        Pet pet = petRepository.findPetById(petId);
        if (pet == null) {
            throw new ApiException("Pet not found");
        }
        // Check if owner owns the pet
        if (!pet.getOwnerId().equals(ownerId)) {
            throw new ApiException("You are not the owner of this pet");
        }
        // Check if pet is available for adoption
        if (!pet.getIsAvailableForAdoption()) {
            throw new ApiException("Pet is not available for adoption");
        }
        // Cancel adoption offer
        pet.setIsAvailableForAdoption(false);
        petRepository.save(pet);
    }














// // Extra: Filter by type
//    public List<Pet> getPetsByType(String type) {
//        List<Pet> pets = petRepository.getPetsByType(type);
//        if (pets.isEmpty()) {
//            throw new ApiException("No pets found with this type");
//        }
//        return pets;
//    }


}
