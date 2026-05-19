package com.udemycourse.springboot.capstone22.Repository;

import com.udemycourse.springboot.capstone22.Model.PetOwner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PetOwnerRepository extends JpaRepository<PetOwner, Integer> {

    PetOwner findPetOwnerById(Integer id);

    Boolean existsByEmail(String email);

    Boolean existsByPhone(String phone);

}
