package com.hms.projectSpringBoot.security.service;

import com.hms.projectSpringBoot.hospital.repository.DepartmentRepository;
import com.hms.projectSpringBoot.security.dto.UserMapper;
import com.hms.projectSpringBoot.security.dto.UserResponseDto;
import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import com.hms.projectSpringBoot.security.upload.SecureImageStorage;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Security: public registration must never honour a client-supplied elevated role.
 */
@ExtendWith(MockitoExtension.class)
class UserRegistrationSecurityTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private SecureImageStorage secureImageStorage;

    @Mock
    private UserMapper userMapper;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        lenient().when(passwordEncoder.encode(any())).thenReturn("encoded-hash");
        lenient().when(userRepository.findByEmail(any())).thenReturn(Optional.empty());
        lenient().when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(userMapper.toResponse(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            return UserResponseDto.builder()
                    .id(u.getId())
                    .name(u.getName())
                    .email(u.getEmail())
                    .role(u.getRole())
                    .build();
        });
    }

    @Test
    void registerPatient_ignoresClientAdminRole() {
        User payload = new User();
        payload.setName("Attacker");
        payload.setEmail("attacker@example.com");
        payload.setPassword("Secret1!");
        payload.setRole(Role.ADMIN); // malicious client payload
        // Inject staff profile — public registration must strip it
        payload.setDoctorProfile(com.hms.projectSpringBoot.security.entity.DoctorProfile.of(
                payload, "MD-FAKE", null, "LIC-FAKE"));

        ApiResponse response = userService.registerPatient(payload, null);

        assertTrue(response.isSuccessful(), "registration should succeed");
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertEquals(Role.PATIENT, saved.getRole(), "role must be forced to PATIENT");
        assertNull(saved.getDoctorProfile(), "doctor profile must be cleared on public reg");
        assertNull(saved.getNurseProfile(), "nurse profile must be cleared on public reg");
        assertEquals("encoded-hash", saved.getPassword());
    }

    @Test
    void save_alias_alsoForcesPatient() {
        User payload = new User();
        payload.setName("Legacy");
        payload.setEmail("legacy@example.com");
        payload.setPassword("Secret1!");
        payload.setRole(Role.DOCTOR);

        userService.save(payload, null);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(Role.PATIENT, captor.getValue().getRole());
    }

    @Test
    void createByAdmin_preservesRequestedRole() {
        User payload = new User();
        payload.setName("Dr Test");
        payload.setEmail("dr@clinique-atlas.ma");
        payload.setPassword("Secret1!");
        payload.setRole(Role.DOCTOR);

        ApiResponse response = userService.createByAdmin(payload, null);

        assertTrue(response.isSuccessful());
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(Role.DOCTOR, captor.getValue().getRole());
    }

    @Test
    void createByAdmin_requiresRole() {
        User payload = new User();
        payload.setName("No Role");
        payload.setEmail("norole@example.com");
        payload.setPassword("Secret1!");
        payload.setRole(null);

        ApiResponse response = userService.createByAdmin(payload, null);

        assertFalse(response.isSuccessful());
        verify(userRepository, never()).save(any());
    }
}
