package com.hms.projectSpringBoot.security.service;

import com.hms.projectSpringBoot.hospital.entity.Department;
import com.hms.projectSpringBoot.hospital.repository.DepartmentRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.security.dto.UserMapper;
import com.hms.projectSpringBoot.security.dto.UserRequestDto;
import com.hms.projectSpringBoot.security.entity.DoctorProfile;
import com.hms.projectSpringBoot.security.entity.NurseProfile;
import com.hms.projectSpringBoot.security.entity.PatientProfile;
import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import com.hms.projectSpringBoot.security.upload.ImageUploadException;
import com.hms.projectSpringBoot.security.upload.SecureImageStorage;
import com.hms.projectSpringBoot.util.ApiResponse;
import com.hms.projectSpringBoot.util.PageResponses;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SecureImageStorage secureImageStorage;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DepartmentRepository departmentRepository;

    public ApiResponse findAll() {
        return findAll(0, PageResponses.DEFAULT_SIZE);
    }

    public ApiResponse findAll(Integer page, Integer size) {
        ApiResponse response = new ApiResponse();
        try {
            Pageable pageable = PageResponses.of(page, size, "id", "desc");
            Page<User> users = userRepository.findAll(pageable);
            if (users.isEmpty() && users.getTotalElements() == 0) {
                return response.error("No users found");
            }
            PageResponses.putPageMapped(response, "users", users, userMapper::toResponse);
            response.success("Successfully retrieved users");
            return response;
        } catch (Exception e) {
            return response.error(e.getMessage());
        }
    }

    public ApiResponse findUsersByRole(String role) {
        return findUsersByRole(role, 0, PageResponses.MAX_SIZE);
    }

    public ApiResponse findUsersByRole(String role, Integer page, Integer size) {
        ApiResponse response = new ApiResponse();
        try {
            Pageable pageable = PageResponses.of(page, size, "id", "asc");
            Page<User> users = userRepository.findAllByRole(Role.valueOf(role.toUpperCase()), pageable);
            if (users.isEmpty() && users.getTotalElements() == 0) {
                return response.error("No users found");
            }
            PageResponses.putPageMapped(response, "users", users, userMapper::toResponse);
            response.success("Successfully retrieved users");
            return response;
        } catch (Exception e) {
            return response.error(e.getMessage());
        }
    }

    /**
     * Public self-registration from API DTO. Role always PATIENT.
     */
    @Transactional
    public ApiResponse registerPatient(UserRequestDto dto, MultipartFile avatar) {
        if (dto == null) {
            return new ApiResponse().error("User is required");
        }
        User user = userMapper.toEntity(dto);
        applyDepartment(user, dto.getDepartmentId());
        user.setRole(Role.PATIENT);
        sanitizePublicRegistrationFields(user);
        syncProfilesFromDto(user, dto);
        return persistNewUser(user, avatar);
    }

    /**
     * Entity overload for unit tests / internal callers.
     */
    @Transactional
    public ApiResponse registerPatient(User user, MultipartFile avatar) {
        if (user == null) {
            return new ApiResponse().error("User is required");
        }
        user.setRole(Role.PATIENT);
        sanitizePublicRegistrationFields(user);
        return persistNewUser(user, avatar);
    }

    @Transactional
    public ApiResponse createByAdmin(UserRequestDto dto, MultipartFile avatar) {
        if (dto == null) {
            return new ApiResponse().error("User is required");
        }
        if (dto.getRole() == null) {
            return new ApiResponse().error("Role is required");
        }
        User currentUser = SecurityUtils.currentUser();
        if (currentUser != null && currentUser.getRole() == Role.RECEPTIONIST) {
            if (dto.getRole() != Role.PATIENT) {
                return new ApiResponse().error("Receptionists are only authorized to create PATIENT accounts.");
            }
        }
        User user = userMapper.toEntity(dto);
        applyDepartment(user, dto.getDepartmentId());
        syncProfilesFromDto(user, dto);
        return persistNewUser(user, avatar);
    }

    @Transactional
    public ApiResponse createByAdmin(User user, MultipartFile avatar) {
        if (user == null) {
            return new ApiResponse().error("User is required");
        }
        if (user.getRole() == null) {
            return new ApiResponse().error("Role is required");
        }
        User currentUser = SecurityUtils.currentUser();
        if (currentUser != null && currentUser.getRole() == Role.RECEPTIONIST) {
            if (user.getRole() != Role.PATIENT) {
                return new ApiResponse().error("Receptionists are only authorized to create PATIENT accounts.");
            }
        }
        return persistNewUser(user, avatar);
    }

    /**
     * @deprecated Use {@link #registerPatient} or {@link #createByAdmin}.
     */
    @Transactional
    public ApiResponse save(User user, MultipartFile avatar) {
        return registerPatient(user, avatar);
    }

    private void sanitizePublicRegistrationFields(User user) {
        user.setDoctorProfile(null);
        user.setNurseProfile(null);
        user.setDepartment(null);
    }

    /**
     * Keep role-specific data in profile tables; DTO stays flat for the FE.
     */
    private void syncProfilesFromDto(User user, UserRequestDto dto) {
        if (user == null || dto == null) {
            return;
        }
        Role role = user.getRole();
        if (role == Role.DOCTOR) {
            DoctorProfile p = user.getDoctorProfile();
            if (p == null) {
                p = DoctorProfile.of(user, dto.getDoctorDegree(), dto.getDoctorSpeciality(), dto.getDoctorLicense());
                user.setDoctorProfile(p);
            } else {
                if (dto.getDoctorDegree() != null) {
                    p.setDegree(dto.getDoctorDegree());
                }
                if (dto.getDoctorSpeciality() != null) {
                    p.setSpeciality(dto.getDoctorSpeciality());
                }
                if (dto.getDoctorLicense() != null) {
                    p.setLicense(dto.getDoctorLicense());
                }
            }
            user.setNurseProfile(null);
            user.setPatientProfile(null);
        } else if (role == Role.NURSE) {
            NurseProfile p = user.getNurseProfile();
            if (p == null) {
                p = NurseProfile.of(user, dto.getNurseDegree(), dto.getNurseSpeciality(), dto.getNurseLicense());
                user.setNurseProfile(p);
            } else {
                if (dto.getNurseDegree() != null) {
                    p.setDegree(dto.getNurseDegree());
                }
                if (dto.getNurseSpeciality() != null) {
                    p.setSpeciality(dto.getNurseSpeciality());
                }
                if (dto.getNurseLicense() != null) {
                    p.setLicense(dto.getNurseLicense());
                }
            }
            user.setDoctorProfile(null);
            user.setPatientProfile(null);
        } else if (role == Role.PATIENT) {
            PatientProfile p = user.getPatientProfile();
            if (p == null) {
                p = PatientProfile.of(user, dto.getCin(), dto.getAmoNumber());
                user.setPatientProfile(p);
            } else {
                if (dto.getCin() != null) {
                    p.setCin(dto.getCin());
                }
                if (dto.getAmoNumber() != null) {
                    p.setAmoNumber(dto.getAmoNumber());
                }
            }
            user.setDoctorProfile(null);
            user.setNurseProfile(null);
        } else {
            // ADMIN / PHARMACIST / LAB / RECEPTIONIST — no role profile
            user.setDoctorProfile(null);
            user.setNurseProfile(null);
            user.setPatientProfile(null);
        }
    }

    private void applyDepartment(User user, Integer departmentId) {
        if (departmentId == null) {
            return;
        }
        Department dept = departmentRepository.findById(departmentId).orElse(null);
        user.setDepartment(dept);
    }

    private ApiResponse persistNewUser(User user, MultipartFile avatar) {
        ApiResponse response = new ApiResponse();
        try {
            user.setTenantId(resolveTenantId());
            if (user.getEmail() == null || user.getEmail().isBlank()) {
                return response.error("Email is required");
            }
            if (user.getPassword() == null || user.getPassword().isBlank()) {
                return response.error("Password is required");
            }

            User emailDuplicate = userRepository.findByEmail(user.getEmail()).orElse(null);
            if (emailDuplicate != null) {
                return response.error("Email already exists");
            }

            if (avatar != null && !avatar.isEmpty()) {
                user.setImage(secureImageStorage.storeAvatar(avatar));
            }

            user.setPassword(passwordEncoder.encode(user.getPassword()));
            userRepository.save(user);

            response.setData("user", userMapper.toResponse(user));
            response.success("Saved Successfully");
            return response;
        } catch (ImageUploadException e) {
            return response.error(e.getMessage());
        } catch (Exception e) {
            return response.error(e.getMessage());
        }
    }

    @Transactional
    public ApiResponse update(UserRequestDto dto, MultipartFile avatar) {
        if (dto == null || dto.getId() == null) {
            return new ApiResponse().error("User id is required");
        }
        ApiResponse response = new ApiResponse();
        try {
            User oldUser = userRepository.findDetailedById(dto.getId()).orElse(null);
            if (oldUser == null) {
                return response.error("User not found");
            }

            if (dto.getEmail() != null) {
                User emailDuplicate = userRepository.findByEmail(dto.getEmail()).orElse(null);
                if (emailDuplicate != null && !emailDuplicate.getId().equals(dto.getId())) {
                    return response.error("Email already exists");
                }
            }

            userMapper.updateEntityFromRequest(dto, oldUser);

            User current = SecurityUtils.currentUser();
            if (!SecurityUtils.isRole(current, Role.ADMIN)) {
                // role already not updated from dto if we ignore — force keep
            } else if (dto.getRole() != null) {
                oldUser.setRole(dto.getRole());
            }

            if (dto.getDepartmentId() != null) {
                applyDepartment(oldUser, dto.getDepartmentId());
            }

            if (avatar != null && !avatar.isEmpty()) {
                oldUser.setImage(secureImageStorage.storeAvatar(avatar));
            }

            if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
                oldUser.setPassword(passwordEncoder.encode(dto.getPassword()));
            }

            oldUser.setTenantId(resolveTenantId(oldUser));

            syncProfilesFromDto(oldUser, dto);

            userRepository.save(oldUser);
            response.setData("user", userMapper.toResponse(oldUser));
            response.success("Updated Successfully");
            return response;
        } catch (ImageUploadException e) {
            return response.error(e.getMessage());
        } catch (Exception e) {
            return response.error(e.getMessage());
        }
    }

    /**
     * Entity overload kept for internal callers.
     */
    @Transactional
    public ApiResponse update(User user, MultipartFile avatar) {
        if (user == null || user.getId() == null) {
            return new ApiResponse().error("User id is required");
        }
        DoctorProfile dp = user.getDoctorProfile();
        NurseProfile np = user.getNurseProfile();
        PatientProfile pp = user.getPatientProfile();
        UserRequestDto dto = UserRequestDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .password(user.getPassword())
                .cell(user.getCell())
                .cin(pp != null ? pp.getCin() : null)
                .amoNumber(pp != null ? pp.getAmoNumber() : null)
                .preferredLanguage(user.getPreferredLanguage())
                .gender(user.getGender())
                .birthday(user.getBirthday())
                .address(user.getAddress())
                .image(user.getImage())
                .doctorDegree(dp != null ? dp.getDegree() : null)
                .doctorSpeciality(dp != null ? dp.getSpeciality() : null)
                .doctorLicense(dp != null ? dp.getLicense() : null)
                .nurseDegree(np != null ? np.getDegree() : null)
                .nurseSpeciality(np != null ? np.getSpeciality() : null)
                .nurseLicense(np != null ? np.getLicense() : null)
                .departmentId(user.getDepartment() != null ? user.getDepartment().getId() : null)
                .role(user.getRole())
                .build();
        // If password is already a BCrypt hash (entity reload), blank it so we keep existing
        if (dto.getPassword() != null && dto.getPassword().startsWith("$2")) {
            dto.setPassword(null);
        }
        return update(dto, avatar);
    }

    private String resolveTenantId() {
        return resolveTenantId(SecurityUtils.currentUser());
    }

    private String resolveTenantId(User user) {
        if (user != null && user.getTenantId() != null && !user.getTenantId().isBlank()) {
            return user.getTenantId();
        }
        User current = SecurityUtils.currentUser();
        if (current != null && current.getTenantId() != null && !current.getTenantId().isBlank()) {
            return current.getTenantId();
        }
        return TenantScopedEntity.DEFAULT_TENANT_ID;
    }

    public ApiResponse findById(Long id) {
        ApiResponse response = new ApiResponse();
        try {
            User user = userRepository.findDetailedById(id).orElse(null);
            if (user == null) {
                return response.error("User not found");
            }
            response.setData("user", userMapper.toResponse(user));
            response.success("Successfully retrieved user");
            return response;
        } catch (Exception e) {
            return response.error(e.getMessage());
        }
    }

    public ApiResponse deleteById(Long id) {
        ApiResponse response = new ApiResponse();
        try {
            User user = userRepository.findById(id).orElse(null);
            if (user == null) {
                return response.error("User not found");
            }
            userRepository.deleteById(id);
            response.success("Deleted Successfully");
            return response;
        } catch (Exception e) {
            return response.error(e.getMessage());
        }
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            throw new UsernameNotFoundException("Invalid credentials");
        } else {
            return user;
        }
    }

    public User findDoctorById(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null && user.getRole() == Role.DOCTOR) {
            return user;
        }
        return null;
    }
}
