package com.udemycourse.springboot.capstone22.Service;
import com.udemycourse.springboot.capstone22.Api.ApiException;
import com.udemycourse.springboot.capstone22.Email.EmailService;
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

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PetServiceRequestService {
    private final PetServiceRequestRepository petServiceRequestRepository;
    private final PetRepository petRepository;
    private final PetOwnerRepository petOwnerRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final WhatsAppService whatsAppService;
    private final EmailService emailService;

    // GET
    // Get all requests
    public List<PetServiceRequest> getAllRequests() {
        return petServiceRequestRepository.findAll();
    }

//    // GET by ID -
//    // Get request one by ID
//    public PetServiceRequest getRequestById(Integer id) {
//        PetServiceRequest request = petServiceRequestRepository.findPetServiceRequestById(id);
//        if (request == null) {
//            throw new ApiException("Request not found");
//        }
//        return request;
//    }


    // Update request
    public void updateRequest(Integer id, PetServiceRequest request) {
        // Check if request exists
        PetServiceRequest oldRequest = petServiceRequestRepository.findPetServiceRequestById(id);
        if (oldRequest == null) {
            throw new ApiException("Request not found");
        }
        oldRequest.setPetId(request.getPetId());
        oldRequest.setProviderId(request.getProviderId());
        oldRequest.setServiceType(request.getServiceType());
        oldRequest.setPrice(request.getPrice());
        oldRequest.setRequestDate(request.getRequestDate());
        petServiceRequestRepository.save(oldRequest);
    }

    // DELETE -
    // Delete request
    public void deleteRequest(Integer id) {
        // Check if request exists
        PetServiceRequest request = petServiceRequestRepository.findPetServiceRequestById(id);
        if (request == null) {
            throw new ApiException("Request not found");
        }
        petServiceRequestRepository.delete(request);
    }

    // Extra:
    // Book a service(Post)
    public void bookRequest(PetServiceRequest request) {
        // Check if pet exists
        Pet pet = petRepository.findPetById(request.getPetId());
        if (pet == null) {
            throw new ApiException("Pet not found");
        }
        // Check if provider exists
        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(request.getProviderId());
        if (provider == null) {
            throw new ApiException("Provider not found");
        }

        // Check if provider is available
        if (!provider.getAvailable()) {
            throw new ApiException("Provider is not available");
        }

        // Check if service type matches provider specialty
        if (!provider.getServiceType().equals(request.getServiceType())) {
             throw new ApiException("Service type does not match provider specialty");
        }

        // Check if owner has enough balance
        PetOwner owner = petOwnerRepository.findPetOwnerById(pet.getOwnerId());
        if (owner.getBalance() < request.getPrice()) {
            throw new ApiException("Insufficient balance");
        }
        // Deduct from owner balance
        owner.setBalance(owner.getBalance() - request.getPrice());
        petOwnerRepository.save(owner);

        // Add to provider balance
        provider.setBalance(provider.getBalance() + request.getPrice());
        serviceProviderRepository.save(provider);

        //  PENDING
        // Create request with PENDING status
        request.setStatus("PENDING");
        petServiceRequestRepository.save(request);

        // Send WhatsApp to provider
        whatsAppService.sendMessage(
                provider.getPhone(),
                "🐾 مرحباً " + provider.getName() + "!\n" +
                        "لديك طلب خدمة جديد!\n" +
                        "نوع الخدمة: " + request.getServiceType() + "\n" +
                        "السعر: " + request.getPrice() + "\n" +
                        "التاريخ: " + request.getRequestDate()
        );


        // Send Email to provider
        emailService.sendEmail(
                provider.getEmail(),
                "🐾 طلب خدمة جديد!",
                "مرحباً " + provider.getName() + "!\n" +
                        "لديك طلب خدمة جديد!\n" +
                        "نوع الخدمة: " + request.getServiceType() + "\n" +
                        "السعر: " + request.getPrice()
        );


    }


    // Extra: 6
    // Accept request
    public void acceptRequest(Integer id) {
        // Check if request exists
        PetServiceRequest request = petServiceRequestRepository.findPetServiceRequestById(id);
        if (request == null) {
            throw new ApiException("Request not found");
        }
        //  PENDING
        // Check if request is pending
        if (!request.getStatus().equals("PENDING")) {
            throw new ApiException("Request is not pending");
        }
        //
        // Change status to ACCEPTED
        request.setStatus("ACCEPTED");
        petServiceRequestRepository.save(request);

        // Provider becomes unavailable
        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(request.getProviderId());
        provider.setAvailable(false);
        serviceProviderRepository.save(provider);
        // Send WhatsApp to owner
// Send a message to the owner if his request is accepted
        Pet pet = petRepository.findPetById(request.getPetId());
        PetOwner owner = petOwnerRepository.findPetOwnerById(pet.getOwnerId());
        whatsAppService.sendMessage(
                owner.getPhone(),
                "🐾 مرحباً " + owner.getName() + "!\n" +
                        "تم قبول طلب خدمة " + request.getServiceType() + "\n" +
                        "لPet بتاريخ: " + request.getRequestDate()
        );


        // Send Email to owner
        emailService.sendEmail(
                owner.getEmail(),
                "🐾 تم قبول طلبك!",
                "مرحباً " + owner.getName() + "!\n" +
                        "تم قبول طلب خدمة " + request.getServiceType() + "\n" +
                        "بتاريخ: " + request.getRequestDate()
        );


    }

    // Extra:7
    // Reject request :Specifically for the "service provider"
    public void rejectRequest(Integer id) {
        // Check if request exists
        PetServiceRequest request = petServiceRequestRepository.findPetServiceRequestById(id);
        if (request == null) {
            throw new ApiException("Request not found");
        }
        //  PENDING
        // Check if request is pending
        if (!request.getStatus().equals("PENDING")) {
            throw new ApiException("Request is not pending");
        }
        // Change status to REJECTED
        request.setStatus("REJECTED");
        petServiceRequestRepository.save(request);

        //
        // Refund owner balance
        Pet pet = petRepository.findPetById(request.getPetId());
        PetOwner owner = petOwnerRepository.findPetOwnerById(pet.getOwnerId());
        owner.setBalance(owner.getBalance() + request.getPrice());
        petOwnerRepository.save(owner);


        // Deduct from provider balance
        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(request.getProviderId());
        provider.setBalance(provider.getBalance() - request.getPrice());
       serviceProviderRepository.save(provider);
//        provider.setAvailable(true);
//        serviceProviderRepository.save(provider);

        // Send WhatsApp to owner
// إبعث رسالة للمالك إن طلبه اترفض
        whatsAppService.sendMessage(
                owner.getPhone(),
                "🐾 مرحباً " + owner.getName() + "!\n" +
                        "نأسف! تم رفض طلب خدمة " + request.getServiceType() + "\n" +
                        "تم إرجاع مبلغ " + request.getPrice() + " لرصيدك ✅"
        );


        // Send Email to owner
        emailService.sendEmail(
                owner.getEmail(),
                "🐾 تم رفض طلبك!",
                "مرحباً " + owner.getName() + "!\n" +
                        "نأسف! تم رفض طلب خدمة " + request.getServiceType() + "\n" +
                        "تم إرجاع مبلغ " + request.getPrice() + " لرصيدك ✅"
        );

    }

    // Extra:8
    // Complete request
    public void completeRequest(Integer id) {
        // Check if request exists
        PetServiceRequest request = petServiceRequestRepository.findPetServiceRequestById(id);
        if (request == null) {
            throw new ApiException("Request not found");
        }
        //  ACCEPTED
        // Check if request is accepted
        if (!request.getStatus().equals("ACCEPTED")) {
            throw new ApiException("Request is not accepted");
        }
        // Change status to COMPLETED
        request.setStatus("COMPLETED");
        petServiceRequestRepository.save(request);

        // Update health status automatically
        Pet pet = petRepository.findPetById(request.getPetId());
        if (request.getServiceType().equals("VET")) {
            // Vet visit
            pet.setHealthStatus("Healthy");
        } else {
            // Other service
            pet.setHealthStatus("Care Completed");
        }
        petRepository.save(pet);

        // Provider becomes available
        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(request.getProviderId());
        provider.setAvailable(true);
        serviceProviderRepository.save(provider);

        // Send WhatsApp to owner
//        PetOwner owner = petOwnerRepository.findPetOwnerById(pet.getOwnerId());
//        whatsAppService.sendMessage(
//                owner.getPhone(),
//                "🐾 مرحباً " + owner.getName() + "!\n" +
//                        "تمت خدمة " + request.getServiceType() + "\n" +
//                        "لPet بنجاح! ✅\n" +
//                        "الحالة الصحية: " + pet.getHealthStatus()
//        );

        // Send WhatsApp to owner
        PetOwner owner = petOwnerRepository.findPetOwnerById(pet.getOwnerId());
        whatsAppService.sendMessage(
                owner.getPhone(),
                "🐾 مرحباً " + owner.getName() + "!\n" +
                        "تمت خدمة " + request.getServiceType() + "\n" +
                        "لحيوانك الاليف بنجاح! ✅\n" +
                        "الحالة الصحية: " + pet.getHealthStatus() + "\n\n" +
                        "⭐ لا تنسى تقييم مزود الخدمة!\n"

        );

        // Send Email to owner
        emailService.sendEmail(
                owner.getEmail(),
                "🐾 اكتملت الخدمة!",
                "مرحباً " + owner.getName() + "!\n" +
                        "تمت خدمة " + request.getServiceType() + "\n" +
                        "لحيوانك الاليف بنجاح! ✅\n" +
                        "الحالة الصحية: " + pet.getHealthStatus()
        );


    }

    // Extra:9
    // Cancel request : Owner-specific: The owner cancels the request
    public void cancelRequest(Integer id, Integer ownerId) {
        // Check if request exists
        PetServiceRequest request = petServiceRequestRepository.findPetServiceRequestById(id);
        if (request == null) {
            throw new ApiException("Request not found");
        }
        // Check if owner owns the request
        Pet pet = petRepository.findPetById(request.getPetId());
        if (!pet.getOwnerId().equals(ownerId)) {
            throw new ApiException("You are not the owner of this request");
        }
        // Check if request is pending
        if (!request.getStatus().equals("PENDING")) {
            throw new ApiException("Cannot cancel, request is not pending");
        }
        // Change status to CANCELLED
        request.setStatus("CANCELLED");
        petServiceRequestRepository.save(request);

        // Refund owner balance
        PetOwner owner = petOwnerRepository.findPetOwnerById(pet.getOwnerId());
        owner.setBalance(owner.getBalance() + request.getPrice());
        petOwnerRepository.save(owner);

        // Deduct from provider balance
        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(request.getProviderId());
        provider.setBalance(provider.getBalance() - request.getPrice());
        provider.setAvailable(true);
        serviceProviderRepository.save(provider);

        // Send WhatsApp to provider
        whatsAppService.sendMessage(
                provider.getPhone(),
                "🐾 مرحباً " + provider.getName() + "!\n" +
                        "تم إلغاء طلب خدمة " + request.getServiceType() + "\n" +
                        "من قبل المالك!\n" +
                        "تم خصم المبلغ من رصيدك."
        );


    }

    // Extra:10
    // Reschedule request
public void rescheduleRequest(Integer id, Integer ownerId, LocalDate newDate) {
    // Check if request exists
    PetServiceRequest request = petServiceRequestRepository.findPetServiceRequestById(id);
    if (request == null) {
        throw new ApiException("Request not found");
    }

    // Check if owner owns the request
    Pet pet = petRepository.findPetById(request.getPetId());
    if (!pet.getOwnerId().equals(ownerId)) {
        throw new ApiException("You are not the owner of this request");
    }

    // Check if request is pending
    if (!request.getStatus().equals("PENDING")) {
        throw new ApiException("Cannot reschedule, request is not pending");
    }

    // Check if date is in the future
    if (newDate.isBefore(LocalDate.now())) {
        throw new ApiException("Date must be in the future");
    }
    // Update date
    request.setRequestDate(newDate);
    petServiceRequestRepository.save(request);

    // Send WhatsApp to provider
    ServiceProvider provider = serviceProviderRepository.findServiceProviderById(request.getProviderId());
    whatsAppService.sendMessage(
            provider.getPhone(),
            "🐾 مرحباً " + provider.getName() + "!\n" +
                    "قام المالك بإعادة جدولة الطلب!\n" +
                    "التاريخ الجديد: " + newDate
    );

}

   // Extra:11
    // Get all owner requests
    public List<PetServiceRequest> getRequestsByOwnerId(Integer ownerId) {
        PetOwner owner = petOwnerRepository.findPetOwnerById(ownerId);
        if (owner == null) {
            throw new ApiException("Owner not found");
        }
        List<PetServiceRequest> requests = petServiceRequestRepository.getRequestsByOwnerId(ownerId);
        if (requests.isEmpty()) {
            throw new ApiException("No requests found for this owner");
        }
        return requests;
    }

    // Extra:12
    // Get all provider requests :Get a list of previous services provided by the service provider, arranged chronologically.
    public List<PetServiceRequest> getRequestsByProviderId(Integer providerId) {
        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(providerId);
        if (provider == null) {
            throw new ApiException("Provider not found");
        }
        List<PetServiceRequest> requests = petServiceRequestRepository.getRequestsByProviderId(providerId);
        if (requests.isEmpty()) {
            throw new ApiException("No requests found for this provider");
        }
        return requests;
    }


    // Extra: 20
// Update request price by provider
    public void updatePrice(Integer id, Integer providerId, Double newPrice) {
        // Check if request exists
        PetServiceRequest request = petServiceRequestRepository.findPetServiceRequestById(id);
        if (request == null) {
            throw new ApiException("Request not found");
        }
        // Check if provider owns the request
        if (!request.getProviderId().equals(providerId)) {
            throw new ApiException("You are not the provider of this request");
        }
        //  PENDING
        // Check if request is pending
        if (!request.getStatus().equals("PENDING")) {
            throw new ApiException("Cannot update price, request is not pending");
        }
        // Check if new price is positive
        if (newPrice <= 0) {
            throw new ApiException("Price must be greater than 0");
        }

        // Calculate difference
        Double oldPrice = request.getPrice();
        Double difference = newPrice - oldPrice;

        // Get owner
        Pet pet = petRepository.findPetById(request.getPetId());
        PetOwner owner = petOwnerRepository.findPetOwnerById(pet.getOwnerId());

        // Check owner balance if price increased
        if (difference > 0 && owner.getBalance() < difference) {
            throw new ApiException("Owner has insufficient balance");
        }

        // Update balance
        owner.setBalance(owner.getBalance() - difference);
        petOwnerRepository.save(owner);

        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(providerId);
        provider.setBalance(provider.getBalance() + difference);
        serviceProviderRepository.save(provider);

        // Update price
        request.setPrice(newPrice);
        petServiceRequestRepository.save(request);

        // بعث واتساب للمالك
        // Send WhatsApp to owner
        whatsAppService.sendMessage(
                owner.getPhone(),
                "🐾 مرحباً " + owner.getName() + "!\n" +
                        "تم تغيير سعر الخدمة من " + oldPrice + " إلى " + newPrice + "\n" +
                        "لو ما يناسبك ألغِ الطلب وسيُرجع رصيدك كاملاً ✅"
        );
    }



    // Extra 21:
// Expire request after 48 hours
    public void expireRequest(Integer id) {
        // Check if request exists
        PetServiceRequest request = petServiceRequestRepository.findPetServiceRequestById(id);
        if (request == null) {
            throw new ApiException("Request not found");
        }
        // Check if request is pending
        if (!request.getStatus().equals("PENDING")) {
            throw new ApiException("Request is not pending");
        }
        // Check if 48 hours have passed
        if (request.getRequestDate().isAfter(LocalDate.now().minusDays(2))) {
            throw new ApiException("Request has not expired yet, 48 hours have not passed");
        }
        // Change status to EXPIRED
        request.setStatus("EXPIRED");
        petServiceRequestRepository.save(request);

        // Refund owner balance
        Pet pet = petRepository.findPetById(request.getPetId());
        PetOwner owner = petOwnerRepository.findPetOwnerById(pet.getOwnerId());
        owner.setBalance(owner.getBalance() + request.getPrice());
        petOwnerRepository.save(owner);

        // Deduct from provider balance
        ServiceProvider provider = serviceProviderRepository.findServiceProviderById(request.getProviderId());
        provider.setBalance(provider.getBalance() - request.getPrice());
        serviceProviderRepository.save(provider);

        // Send WhatsApp to owner
        whatsAppService.sendMessage(
                owner.getPhone(),
                "🐾 مرحباً " + owner.getName() + "!\n" +
                        "انتهت صلاحية طلب خدمة " + request.getServiceType() + "\n" +
                        "تم إرجاع مبلغ " + request.getPrice() + " لرصيدك ✅"
        );
    }


    // Extra:
    // Get requests by status
//    public List<PetServiceRequest> getRequestsByStatus(String status) {
//        List<PetServiceRequest> requests = petServiceRequestRepository.getRequestsByStatus(status);
//        if (requests.isEmpty()) {
//            throw new ApiException("No requests found with this status");
//        }
//        return requests;
//    }
//



}
