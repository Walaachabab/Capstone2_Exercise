package com.udemycourse.springboot.capstone22.Controller;


import com.udemycourse.springboot.capstone22.Api.ApiResponse;
import com.udemycourse.springboot.capstone22.Model.ServiceProvider;
import com.udemycourse.springboot.capstone22.Service.ServiceProviderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/provider")
@RequiredArgsConstructor
public class ServiceProviderController {

    private final ServiceProviderService serviceProviderService;

    // Get all providers
    @GetMapping("/get")
    public ResponseEntity<?> getAllProviders() {
        return ResponseEntity.status(200).body(serviceProviderService.getAllProviders());
    }

    // Add new provider
    @PostMapping("/add")
    public ResponseEntity<?> addProvider(@RequestBody @Valid ServiceProvider provider) {
        serviceProviderService.addProvider(provider);
        return ResponseEntity.status(200).body(new ApiResponse("Provider added successfully"));
    }

    // Update provider
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateProvider(@PathVariable Integer id, @RequestBody @Valid ServiceProvider provider) {
        serviceProviderService.updateProvider(id, provider);
        return ResponseEntity.status(200).body(new ApiResponse("Provider updated successfully"));
    }

    // Delete provider
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteProvider(@PathVariable Integer id) {
        serviceProviderService.deleteProvider(id);
        return ResponseEntity.status(200).body(new ApiResponse("Provider deleted successfully"));
    }

    // Extra:  المزودين المتاحين بنوع الخدمة
    // Get available providers by service type
    @GetMapping("/available/{serviceType}")
    public ResponseEntity<?> getAvailableProvidersByServiceType(@PathVariable String serviceType) {
        return ResponseEntity.status(200).body(serviceProviderService.getAvailableProvidersByServiceType(serviceType));
    }

    // Extra: سحب رصيد المزود
    // Withdraw provider balance
    @PutMapping("/withdraw/{id}/{amount}")
    public ResponseEntity<?> withdraw(@PathVariable Integer id, @PathVariable Double amount) {
        serviceProviderService.withdraw(id, amount);
        return ResponseEntity.status(200).body(new ApiResponse("Balance withdrawn successfully"));
    }

    // Extra: ... مقدم الخدمة يتحكم في حالته في النظام : تبديل حالة التوفر
    // Toggle provider availability
    @PutMapping("/toggle/{id}")
    public ResponseEntity<?> toggleAvailability(@PathVariable Integer id) {
        serviceProviderService.toggleAvailability(id);
        return ResponseEntity.status(200).body(new ApiResponse("Provider availability toggled successfully"));
    }

    // Extra: تقييم المزود
    // Rate provider

    @PutMapping("/rate/{requestId}/{ownerId}/{rating}")
    public ResponseEntity<?> rateProvider(@PathVariable Integer requestId, @PathVariable Integer ownerId, @PathVariable Double rating) {
        serviceProviderService.rateProvider(requestId, ownerId, rating);
        return ResponseEntity.status(200).body(new ApiResponse("Provider rated successfully"));
    }



    // Extra:
    // Get provider earnings
    @GetMapping("/earnings/{id}")
    public ResponseEntity<?> getProviderEarnings(@PathVariable Integer id) {
        return ResponseEntity.status(200).body(serviceProviderService.getProviderEarnings(id));
    }

    // Extra:
    // Get provider reviews
    @GetMapping("/reviews/{id}")
    public ResponseEntity<?> getProviderReviews(@PathVariable Integer id) {
        return ResponseEntity.status(200).body(serviceProviderService.getProviderReviews(id));
    }



// Get provider stats
    @GetMapping("/stats/{id}")
    public ResponseEntity<?> getProviderStats(@PathVariable Integer id) {
        return ResponseEntity.status(200).body(serviceProviderService.getProviderStats(id));
    }





}
