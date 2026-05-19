package com.udemycourse.springboot.capstone22.Service;

import com.udemycourse.springboot.capstone22.Api.ApiException;
import com.udemycourse.springboot.capstone22.Model.Pet;
import com.udemycourse.springboot.capstone22.Model.PetOwner;
import com.udemycourse.springboot.capstone22.Model.PetServiceRequest;
import com.udemycourse.springboot.capstone22.Model.ServiceProvider;
import com.udemycourse.springboot.capstone22.Repository.PetOwnerRepository;
import com.udemycourse.springboot.capstone22.Repository.PetRepository;
import com.udemycourse.springboot.capstone22.Repository.PetServiceRequestRepository;
import com.udemycourse.springboot.capstone22.Repository.ServiceProviderRepository;
import com.udemycourse.springboot.capstone22.WhatsApp.WhatsAppService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ServiceProviderService {
    private final ServiceProviderRepository serviceProviderRepository;
    private final PetServiceRequestRepository petServiceRequestRepository;
    private final PetRepository petRepository;
    private final PetOwnerRepository petOwnerRepository;
    private final WhatsAppService whatsAppService;

    // GET
    public List<ServiceProvider> getAllProviders() {
        return serviceProviderRepository.findAll();
    }

    // ADD
    public void addProvider(ServiceProvider provider) {
        serviceProviderRepository.save(provider);
    }

    // UPDATE
    public void updateProvider(Integer id, ServiceProvider provider) {
        //  Check if provider exists
        ServiceProvider oldProvider = serviceProviderRepository.findServiceProviderById(id);
        if (oldProvider == null) {
            throw new ApiException("Provider not found");
        }
        oldProvider.setName(provider.getName());
        oldProvider.setServiceType(provider.getServiceType());
        oldProvider.setAvailable(provider.getAvailable());
        serviceProviderRepository.save(oldProvider);
    }

    // DELETE
    public void deleteProvider(Integer id) {
        //  Check if provider exists
        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(id);
        if (provider == null) {
            throw new ApiException("Provider not found");
        }
        serviceProviderRepository.delete(provider);
    }

    // Extra: 13 - Before booking, the owner can see which service providers
    // are available for the type of service the owner wants.
    // Get available providers by service type
    public List<ServiceProvider> getAvailableProvidersByServiceType(String serviceType) {
        List<ServiceProvider> providers = serviceProviderRepository.getAvailableProvidersByServiceType(serviceType);
        if (providers.isEmpty()) {
            throw new ApiException("No available providers found for this service type");
        }
        return providers;
    }

    // Extra: 14 / Withdraw provider balance
    public void withdraw(Integer id, Double amount) {
        //  Check if provider exists
        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(id);
        if (provider == null) {
            throw new ApiException("Provider not found");
        }
        //  / Check if amount is greater than 0
        if (amount <= 0) {
            throw new ApiException("Amount must be greater than 0");
        }
        //  Check if balance is enough
        if (provider.getBalance() < amount) {
            throw new ApiException("Insufficient balance");
        }
        provider.setBalance(provider.getBalance() - amount);
        serviceProviderRepository.save(provider);
    }

    // Extra:15 ... Toggle provider availability
    public void toggleAvailability(Integer id) {
        //  Check if provider exists
        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(id);
        if (provider == null) {
            throw new ApiException("Provider not found");
        }
        //  Check if provider has no active request
        PetServiceRequest activeRequest = petServiceRequestRepository.findAcceptedRequestByProviderId(id);
        if (activeRequest != null) {
            throw new ApiException("Cannot toggle, provider has an active request");
        }
        //  Toggle availability
        provider.setAvailable(!provider.getAvailable());
        serviceProviderRepository.save(provider);
    }

    // Extra:16 ... Rate provider : The owner evaluates the service provider after the service is completed.
        public void rateProvider(Integer requestId, Integer ownerId, Double rating) {
            // Check if request exists
            PetServiceRequest request = petServiceRequestRepository.findPetServiceRequestById(requestId);
            if (request == null) {
                throw new ApiException("Request not found");
            }
            // Check if request is completed
            if (!request.getStatus().equals("COMPLETED")) {
                throw new ApiException("Cannot rate, request is not completed");
            }
            // Check if owner owns the request
            Pet pet = petRepository.findPetById(request.getPetId());
            if (!pet.getOwnerId().equals(ownerId)) {
                throw new ApiException("You are not the owner of this request");
            }
            // Check if rating is between 0 and 5
            if (rating < 0 || rating > 5) {
                throw new ApiException("Rating must be between 0 and 5");
            }
            // Calculate new average rating
            ServiceProvider provider = serviceProviderRepository.findServiceProviderById(request.getProviderId());
            double newRating = (provider.getRating() * provider.getTotalRatings() + rating) / (provider.getTotalRatings() + 1);
            provider.setRating(newRating);
            provider.setTotalRatings(provider.getTotalRatings() + 1);

            // Save rating in request
            request.setRating(rating);
            petServiceRequestRepository.save(request);
            serviceProviderRepository.save(provider);

            // Send WhatsApp to provider
// إبعث رسالة للمزود إن تم تقييمه
            whatsAppService.sendMessage(
                    provider.getPhone(),
                    "🐾 مرحباً " + provider.getName() + "!\n" +
                            "تم تقييمك من قبل أحد العملاء!\n" +
                            "التقييم: " + rating + " ⭐\n" +
                            "متوسط تقييمك الحالي: " + String.format("%.2f", newRating) + " ⭐"
            );
        }


    // Extra: 17 / Get provider earnings :The service provider sees its total profits from completed services.
    public Double getProviderEarnings(Integer id) {
        //  Check if provider exists
        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(id);
        if (provider == null) {
            throw new ApiException("Provider not found");
        }
        //   If no earnings return 0
        Double earnings = petServiceRequestRepository.getTotalEarningsByProviderId(id);
        return earnings != null ? earnings : 0.0;
    }


    // Extra: 18  Get provider reviews
    public List<PetServiceRequest> getProviderReviews(Integer id) {
        //   Check if provider exists
        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(id);
        if (provider == null) {
            throw new ApiException("Provider not found");
        }
        List<PetServiceRequest> reviews = petServiceRequestRepository.getReviewsByProviderId(id);
        if (reviews.isEmpty()) {
            throw new ApiException("No reviews found for this provider");
        }
        return reviews;
    }



    // Extra:22
// Get provider stats
    public Map<String, Object> getProviderStats(Integer id) {
        // Check if provider exists
        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(id);
        if (provider == null) {
            throw new ApiException("Provider not found");
        }
        // Get all requests
        List<PetServiceRequest> allRequests = petServiceRequestRepository.getRequestsByProviderId(id);

        // Calculate stats
        long completed  = allRequests.stream().filter(r -> r.getStatus().equals("COMPLETED")).count();
        long cancelled  = allRequests.stream().filter(r -> r.getStatus().equals("CANCELLED")).count();
        long rejected   = allRequests.stream().filter(r -> r.getStatus().equals("REJECTED")).count();
        long pending    = allRequests.stream().filter(r -> r.getStatus().equals("PENDING")).count();

        Double totalEarnings = petServiceRequestRepository.getTotalEarningsByProviderId(id);
        Map<String, Object> stats = new HashMap<>();
        stats.put("providerName",       provider.getName());
        stats.put("serviceType",        provider.getServiceType());
        stats.put("available",          provider.getAvailable());
        stats.put("totalRequests",      allRequests.size());
        stats.put("completedRequests",  completed);
        stats.put("cancelledRequests",  cancelled);
        stats.put("rejectedRequests",   rejected);
        stats.put("pendingRequests",    pending);
        stats.put("totalEarnings",      totalEarnings != null ? totalEarnings : 0.0);
        stats.put("averageRating",      provider.getRating());
        stats.put("totalRatings",       provider.getTotalRatings());
        stats.put("currentBalance",     provider.getBalance());
        return stats;
    }







}

