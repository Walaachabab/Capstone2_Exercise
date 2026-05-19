package com.udemycourse.springboot.capstone22.Repository;

import com.udemycourse.springboot.capstone22.Model.ServiceProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Integer> {

    ServiceProvider findServiceProviderById(Integer id);

    @Query("select s from ServiceProvider s where s.serviceType=?1 and s.available=true order by s.rating desc")
    List<ServiceProvider> getAvailableProvidersByServiceType(String serviceType);

    @Query("select r from PetServiceRequest r where r.providerId=?1 and r.status='ACCEPTED'")
    Boolean existsByProviderIdAndStatusAccepted(Integer providerId);

}
