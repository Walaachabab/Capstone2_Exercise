package com.udemycourse.springboot.capstone22.Repository;


import com.udemycourse.springboot.capstone22.Model.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PetRepository extends JpaRepository<Pet, Integer> {

    Pet findPetById(Integer id);

    @Query("select p from Pet p where p.ownerId=?1")
    List<Pet> getPetsByOwnerId(Integer ownerId);


    @Query("select p from Pet p where p.isAvailableForAdoption=true")
    List<Pet> getAvailablePetsForAdoption();

//    @Query("select p from Pet p where p.type=?1")
//    List<Pet> getPetsByType(String type);
//    Boolean existsByIdAndOwnerId(Integer id, Integer ownerId);


}
