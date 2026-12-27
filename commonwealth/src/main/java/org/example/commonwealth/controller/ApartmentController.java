package org.example.commonwealth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.commonwealth.dto.request.ApartmentRequest;
import org.example.commonwealth.dto.response.ApartmentResponse;
import org.example.commonwealth.service.ApartmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/apartments")
@RequiredArgsConstructor
public class ApartmentController {
    private final ApartmentService apartmentService;

    @PostMapping()
    public ResponseEntity<ApartmentResponse> createApartment(@Valid @RequestPart ApartmentRequest request,
                                                             @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        ApartmentResponse response = apartmentService.createApartment(request, files);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{apartmentId}")
    public ResponseEntity<ApartmentResponse> updateApartment(@PathVariable Long apartmentId,
                                                             @Valid @RequestPart ApartmentRequest request,
                                                             @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return ResponseEntity.ok(apartmentService.changeApartmentData(apartmentId, request, files));
    }

    @PatchMapping("/{apartmentId}/owner")
    public ResponseEntity<Void> assignOrChangeOwner(@PathVariable Long apartmentId,
                                                      @RequestParam Long ownerId) {
        apartmentService.assignOrChangeOwner(apartmentId, ownerId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<ApartmentResponse>> getApartments(@RequestParam(required = false) Long userId,
                                                               Principal principal) {
        return ResponseEntity.ok(apartmentService.getFilteredApartments(userId, principal.getName()));
    }

    @GetMapping("/{apartmentId}")
    public ResponseEntity<ApartmentResponse> getApartmentById(@PathVariable Long apartmentId,
                                                              Principal principal) {
        return ResponseEntity.ok(apartmentService.getApartmentById(apartmentId, principal.getName()));
    }

}
