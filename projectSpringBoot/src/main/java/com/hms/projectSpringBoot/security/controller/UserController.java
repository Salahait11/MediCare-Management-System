package com.hms.projectSpringBoot.security.controller;

import com.hms.projectSpringBoot.security.dto.UserRequestDto;
import com.hms.projectSpringBoot.security.service.UserService;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/findAllUsers")
    public ApiResponse findAll(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return userService.findAll(page, size);
    }

    @GetMapping("/findUsersByRole")
    public ApiResponse findUsersByRole(
            @RequestParam String role,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return userService.findUsersByRole(role, page, size);
    }

    @GetMapping("/findById/{id}")
    public ApiResponse findById(@PathVariable Long id) {
        return userService.findById(id);
    }

    /**
     * Public self-registration. Accepts {@link UserRequestDto} (not JPA entity).
     * Role is forced to PATIENT on the server.
     */
    @PostMapping("/saveUser")
    public ApiResponse saveUser(@RequestPart("user") UserRequestDto user,
                                @RequestPart(value = "imageFile", required = false) MultipartFile image) {
        return userService.registerPatient(user, image);
    }

    /**
     * Admin-only user creation (any role). Protected: ROLE_ADMIN only.
     */
    @PostMapping("/createByAdmin")
    public ApiResponse createByAdmin(@RequestPart("user") UserRequestDto user,
                                     @RequestPart(value = "imageFile", required = false) MultipartFile image) {
        return userService.createByAdmin(user, image);
    }

    @PutMapping("/updateUser")
    public ApiResponse updateUser(@RequestPart("user") UserRequestDto user,
                                  @RequestPart(value = "imageFile", required = false) MultipartFile image) {
        return userService.update(user, image);
    }

    @DeleteMapping("/deleteById/{id}")
    public ApiResponse deleteById(@PathVariable Long id) {
        return userService.deleteById(id);
    }
}
