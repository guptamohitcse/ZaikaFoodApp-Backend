package com.foodapp.auth.controller;

import com.foodapp.auth.dto.UserResponse;
import com.foodapp.auth.entity.User;
import com.foodapp.auth.entity.UserAddress;
import com.foodapp.auth.repository.UserAddressRepository;
import com.foodapp.auth.repository.UserRepository;
import com.foodapp.common.ApiResponse;
import com.foodapp.common.exception.BadRequestException;
import com.foodapp.common.exception.ResourceNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserProfileController {

    private final UserRepository userRepository;
    private final UserAddressRepository addressRepository;
    private final PasswordEncoder passwordEncoder;

    public UserProfileController(UserRepository userRepository,
                                 UserAddressRepository addressRepository,
                                 PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private User getAuthUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @PutMapping("/profile")
    @Transactional
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getAuthUser(userDetails);

        if (body.containsKey("fullName") && !body.get("fullName").trim().isEmpty()) {
            user.setFullName(body.get("fullName").trim());
        }
        if (body.containsKey("phone")) {
            user.setPhone(body.get("phone") != null ? body.get("phone").trim() : null);
        }
        if (body.containsKey("houseNumber")) {
            user.setHouseNumber(body.get("houseNumber") != null ? body.get("houseNumber").trim() : null);
        }
        if (body.containsKey("city")) {
            user.setCity(body.get("city") != null ? body.get("city").trim() : null);
        }
        if (body.containsKey("state")) {
            user.setState(body.get("state") != null ? body.get("state").trim() : null);
        }
        if (body.containsKey("pincode")) {
            user.setPincode(body.get("pincode") != null ? body.get("pincode").trim() : null);
        }

        userRepository.save(user);

        UserResponse res = UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .houseNumber(user.getHouseNumber())
                .city(user.getCity())
                .state(user.getState())
                .pincode(user.getPincode())
                .createdAt(user.getCreatedAt())
                .build();

        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", res));
    }

    @PostMapping("/change-password")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getAuthUser(userDetails);
        String currentPassword = body.getOrDefault("currentPassword", "");
        String newPassword = body.getOrDefault("newPassword", "");

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (newPassword.length() < 6) {
            throw new BadRequestException("New password must be at least 6 characters");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully!", null));
    }

    @GetMapping("/addresses")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAddresses(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getAuthUser(userDetails);
        List<Map<String, Object>> list = addressRepository.findByUserIdOrderByIsDefaultDescIdDesc(user.getId())
                .stream()
                .map(a -> Map.<String, Object>of(
                        "id", a.getId(),
                        "label", a.getLabel(),
                        "houseNumber", a.getHouseNumber(),
                        "city", a.getCity(),
                        "state", a.getState(),
                        "pincode", a.getPincode(),
                        "isDefault", Boolean.TRUE.equals(a.getIsDefault())
                ))
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Addresses retrieved", list));
    }

    @PostMapping("/addresses")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> addAddress(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getAuthUser(userDetails);
        String label = String.valueOf(body.getOrDefault("label", "Home")).trim();
        String houseNumber = String.valueOf(body.getOrDefault("houseNumber", "")).trim();
        String city = String.valueOf(body.getOrDefault("city", "")).trim();
        String state = String.valueOf(body.getOrDefault("state", "")).trim();
        String pincode = String.valueOf(body.getOrDefault("pincode", "")).trim();
        boolean isDefault = Boolean.parseBoolean(String.valueOf(body.getOrDefault("isDefault", "false")));

        if (houseNumber.isEmpty() || city.isEmpty() || state.isEmpty() || pincode.isEmpty()) {
            throw new BadRequestException("Please fill in all address fields");
        }

        if (isDefault) {
            List<UserAddress> existing = addressRepository.findByUserIdOrderByIsDefaultDescIdDesc(user.getId());
            for (UserAddress ea : existing) {
                ea.setIsDefault(false);
            }
            addressRepository.saveAll(existing);
            user.setHouseNumber(houseNumber);
            user.setCity(city);
            user.setState(state);
            user.setPincode(pincode);
            userRepository.save(user);
        }

        UserAddress addr = new UserAddress();
        addr.setUser(user);
        addr.setLabel(label.isEmpty() ? "Home" : label);
        addr.setHouseNumber(houseNumber);
        addr.setCity(city);
        addr.setState(state);
        addr.setPincode(pincode);
        addr.setIsDefault(isDefault);
        UserAddress saved = addressRepository.save(addr);

        return ResponseEntity.ok(ApiResponse.success("Address saved successfully", Map.of(
                "id", saved.getId(),
                "label", saved.getLabel(),
                "houseNumber", saved.getHouseNumber(),
                "city", saved.getCity(),
                "state", saved.getState(),
                "pincode", saved.getPincode(),
                "isDefault", Boolean.TRUE.equals(saved.getIsDefault())
        )));
    }

    @PutMapping("/addresses/{id}/default")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> setDefaultAddress(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getAuthUser(userDetails);
        List<UserAddress> existing = addressRepository.findByUserIdOrderByIsDefaultDescIdDesc(user.getId());
        UserAddress target = existing.stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        for (UserAddress a : existing) {
            a.setIsDefault(a.getId().equals(id));
        }
        addressRepository.saveAll(existing);

        user.setHouseNumber(target.getHouseNumber());
        user.setCity(target.getCity());
        user.setState(target.getState());
        user.setPincode(target.getPincode());
        userRepository.save(user);

        return ResponseEntity.ok(ApiResponse.success("Default address updated", null));
    }

    @DeleteMapping("/addresses/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = getAuthUser(userDetails);
        UserAddress addr = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        if (!addr.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Unauthorized to delete this address");
        }
        addressRepository.delete(addr);
        return ResponseEntity.ok(ApiResponse.success("Address deleted", null));
    }
}
