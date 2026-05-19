package com.udemycourse.springboot.capstone22.Controller;

import com.udemycourse.springboot.capstone22.Api.ApiResponse;
import com.udemycourse.springboot.capstone22.Model.PetServiceRequest;
import com.udemycourse.springboot.capstone22.Service.PetServiceRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/request")
@RequiredArgsConstructor
public class PetServiceRequestController {
    private final PetServiceRequestService petServiceRequestService;

    // GET
    @GetMapping("/get")
    public ResponseEntity<?> getAllRequests() {
        return ResponseEntity.status(200).body(petServiceRequestService.getAllRequests());
    }

    // UPDATE
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateRequest(@PathVariable Integer id, @RequestBody @Valid PetServiceRequest request) {
        petServiceRequestService.updateRequest(id, request);
        return ResponseEntity.status(200).body(new ApiResponse("Request updated successfully"));
    }

    // Delete
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteRequest(@PathVariable Integer id) {
        petServiceRequestService.deleteRequest(id);
        return ResponseEntity.status(200).body(new ApiResponse("Request deleted successfully"));
    }

    // Extra:
    // Book a service
    @PostMapping("/book")
    public ResponseEntity<?> bookRequest(@RequestBody @Valid PetServiceRequest request) {
        petServiceRequestService.bookRequest(request);
        return ResponseEntity.status(200).body(new ApiResponse("Request booked successfully"));
    }

    // Extra:
    // Accept request
    @PutMapping("/accept/{id}")
    public ResponseEntity<?> acceptRequest(@PathVariable Integer id) {
        petServiceRequestService.acceptRequest(id);
        return ResponseEntity.status(200).body(new ApiResponse("Request accepted successfully"));
    }

    // Extra:
    // Reject request
    @PutMapping("/reject/{id}")
    public ResponseEntity<?> rejectRequest(@PathVariable Integer id) {
        petServiceRequestService.rejectRequest(id);
        return ResponseEntity.status(200).body(new ApiResponse("Request rejected successfully"));
    }

    // Extra:
    // Complete request
    @PutMapping("/complete/{id}")
    public ResponseEntity<?> completeRequest(@PathVariable Integer id) {
        petServiceRequestService.completeRequest(id);
        return ResponseEntity.status(200).body(new ApiResponse("Request completed successfully"));
    }

    // Extra:
    // Cancel request

    @PutMapping("/cancel/{id}/{ownerId}")
    public ResponseEntity<?> cancelRequest(@PathVariable Integer id, @PathVariable Integer ownerId) {
        petServiceRequestService.cancelRequest(id, ownerId);
        return ResponseEntity.status(200).body(new ApiResponse("Request cancelled successfully"));
    }



    // Extra:
    // Reschedule request
    @PutMapping("/reschedule/{id}/{ownerId}/{newDate}")
    public ResponseEntity<?> rescheduleRequest(@PathVariable Integer id, @PathVariable Integer ownerId, @PathVariable LocalDate newDate) {
        petServiceRequestService.rescheduleRequest(id, ownerId, newDate);
        return ResponseEntity.status(200).body(new ApiResponse("Request rescheduled successfully"));
    }


    // Extra:
    // Get all owner requests
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<?> getRequestsByOwnerId(@PathVariable Integer ownerId) {
        return ResponseEntity.status(200).body(petServiceRequestService.getRequestsByOwnerId(ownerId));
    }

    // Extra:
    // Get all provider requests
    @GetMapping("/provider/{providerId}")
    public ResponseEntity<?> getRequestsByProviderId(@PathVariable Integer providerId) {
        return ResponseEntity.status(200).body(petServiceRequestService.getRequestsByProviderId(providerId));
    }



    // Extra:
// Update request price
    @PutMapping("/updatePrice/{id}/{providerId}/{newPrice}")
  public ResponseEntity<?> updatePrice(@PathVariable Integer id, @PathVariable Integer providerId, @PathVariable Double newPrice) {
        petServiceRequestService.updatePrice(id, providerId, newPrice);
        return ResponseEntity.status(200).body(new ApiResponse("Price updated successfully"));
    }



// Expire request
    @PutMapping("/expire/{id}")
    public ResponseEntity<?> expireRequest(@PathVariable Integer id) {
        petServiceRequestService.expireRequest(id);
        return ResponseEntity.status(200).body(new ApiResponse("Request expired successfully"));
    }



}
