package com.udemycourse.springboot.capstone22.Repository;

import com.udemycourse.springboot.capstone22.Model.PetServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PetServiceRequestRepository extends JpaRepository<PetServiceRequest, Integer> {
    // Get to a specific request using the ID
    PetServiceRequest findPetServiceRequestById(Integer id);


    // Get all requests from a specific provider, sorted from newest to oldest
    @Query("select r from PetServiceRequest r where r.providerId=?1 order by r.requestDate desc ")
    List<PetServiceRequest> getRequestsByProviderId(Integer providerId); // desc: Sort from largest to smallest


    // Get all requests for a specific pet sorted from newest to oldest
    @Query("select r from PetServiceRequest r where r.petId=?1 order by r.requestDate desc")
    List<PetServiceRequest> getRequestsByPetId(Integer petId);


    // Get all requests according to status (PENDING, ACCEPTED, COMPLETED, CANCELLED, REJECTED)
    @Query("select r from PetServiceRequest r where r.status=?1")
    List<PetServiceRequest> getRequestsByStatus(String status); // Status:Filtering based on the value passed


// Gets all the owner's requests through their pets
    @Query("select r from PetServiceRequest r where r.petId in (select p.id from Pet p where p.ownerId=?1) order by r.requestDate desc")
    List<PetServiceRequest> getRequestsByOwnerId(Integer ownerId);  //All the owner's requests are made through his pets.

    // Provider's total earnings are calculated only from completed orders
    @Query("select sum(r.price) from PetServiceRequest r where r.providerId=?1 and r.status='COMPLETED'")
    Double getTotalEarningsByProviderId(Integer providerId);


    // Calculates the number of completed orders for a specific Provider
//   @Query("select count(r) from PetServiceRequest r where r.providerId=?1 and r.status='COMPLETED'")
//   Integer countCompletedRequestsByProviderId(Integer providerId);


    // All ratings are obtained for the Provider (completed requests with a rating)
    @Query("select r from PetServiceRequest r where r.providerId=?1 and r.status='COMPLETED' and r.rating is not null order by r.requestDate desc")
    List<PetServiceRequest> getReviewsByProviderId(Integer providerId);


    // Checks if the Provider currently has an accepted request (for the toggle)
    @Query("select r from PetServiceRequest r where r.providerId=?1 and r.status='ACCEPTED'")
    PetServiceRequest findAcceptedRequestByProviderId(Integer providerId);


}
