package com.udemycourse.springboot.capstone22.AI;


import com.udemycourse.springboot.capstone22.Api.ApiException;
import com.udemycourse.springboot.capstone22.Model.Pet;
import com.udemycourse.springboot.capstone22.Model.PetServiceRequest;
import com.udemycourse.springboot.capstone22.Repository.PetRepository;
import com.udemycourse.springboot.capstone22.Repository.PetServiceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;
    private final PetRepository petRepository;
    private final PetServiceRequestRepository petServiceRequestRepository;

    // Get pet health report
    @GetMapping("/health-report/{petId}")
    public ResponseEntity<?> getPetHealthReport(@PathVariable Integer petId) {

        Pet pet = petRepository.findPetById(petId);
        if (pet == null) {
            throw new ApiException("Pet not found");
        }

        List<PetServiceRequest> vetVisits = petServiceRequestRepository
                .getRequestsByPetId(petId)
                .stream()
                .filter(r -> r.getServiceType().equals("VET")
                        && r.getStatus().equals("COMPLETED"))
                .toList();

        String lastVetVisit = vetVisits.isEmpty() ?
                "No VET visits recorded" :
                vetVisits.get(0).getRequestDate().toString();

        String report = aiService.getPetHealthReport(pet, lastVetVisit);

        // json
        Map<String, Object> response = new HashMap<>();
        response.put("petName", pet.getName());
        response.put("petType", pet.getType());
        response.put("petAge", pet.getAge());
        response.put("healthStatus", pet.getHealthStatus());
        response.put("lastVetVisit", lastVetVisit);
        response.put("aiReport", report);

        return ResponseEntity.status(200).body(response);
    }
}
