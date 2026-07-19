package com.hms.projectSpringBoot.hospital.dto;

import com.hms.projectSpringBoot.hospital.entity.Appointment;
import com.hms.projectSpringBoot.hospital.entity.Bill;
import com.hms.projectSpringBoot.hospital.entity.BillStatus;
import com.hms.projectSpringBoot.hospital.entity.Department;
import com.hms.projectSpringBoot.hospital.entity.Manufacturer;
import com.hms.projectSpringBoot.hospital.entity.Medicine;
import com.hms.projectSpringBoot.hospital.entity.Prescription;
import com.hms.projectSpringBoot.hospital.entity.Report;
import com.hms.projectSpringBoot.hospital.entity.TestEntity;
import com.hms.projectSpringBoot.hospital.entity.Encounter;
import com.hms.projectSpringBoot.security.dto.UserMapper;
import com.hms.projectSpringBoot.security.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        uses = UserMapper.class,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface HospitalMapper {

    // ---- Department ----
    DepartmentSummaryDto toDepartmentResponse(Department department);

    List<DepartmentSummaryDto> toDepartmentResponseList(List<Department> departments);

    Department toDepartmentEntity(DepartmentRequestDto dto);

    // ---- Appointment ----
    AppointmentResponseDto toAppointmentResponse(Appointment appointment);

    List<AppointmentResponseDto> toAppointmentResponseList(List<Appointment> appointments);

    @Mapping(target = "requestedBy", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    Appointment toAppointmentEntity(AppointmentRequestDto dto);

    // ---- Medicine / Manufacturer ----
    MedicineResponseDto toMedicineResponse(Medicine medicine);

    List<MedicineResponseDto> toMedicineResponseList(List<Medicine> medicines);

    @Mapping(target = "manufacturer", ignore = true)
    Medicine toMedicineEntity(MedicineRequestDto dto);

    ManufacturerSummaryDto toManufacturerSummary(Manufacturer manufacturer);

    // ---- Bill ----
    BillResponseDto toBillResponse(Bill bill);

    List<BillResponseDto> toBillResponseList(List<Bill> bills);

    @Mapping(target = "patient", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "pharmacist", ignore = true)
    @Mapping(target = "medicineList", ignore = true)
    Bill toBillEntity(BillRequestDto dto);

    // ---- Prescription / Report / Test ----
    PrescriptionResponseDto toPrescriptionResponse(Prescription prescription);

    List<PrescriptionResponseDto> toPrescriptionResponseList(List<Prescription> prescriptions);

    ReportResponseDto toReportResponse(Report report);

    List<ReportResponseDto> toReportResponseList(List<Report> reports);

    TestSummaryDto toTestSummary(TestEntity test);

    List<TestSummaryDto> toTestSummaryList(List<TestEntity> tests);

    // ---- Encounter ----
    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "patientName", source = "patient.name")
    @Mapping(target = "doctorId", source = "doctor.id")
    @Mapping(target = "doctorName", source = "doctor.name")
    @Mapping(target = "appointmentId", source = "appointment.id")
    EncounterResponseDto toEncounterResponse(Encounter encounter);

    List<EncounterResponseDto> toEncounterResponseList(List<Encounter> encounters);

    @Mapping(target = "patient", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "appointment", ignore = true)
    Encounter toEncounterEntity(EncounterRequestDto dto);


    default User mapUserIdOnly(Long id) {
        if (id == null) {
            return null;
        }
        User u = new User();
        u.setId(id);
        return u;
    }

    default BillStatus mapBillStatus(String value) {
        return BillStatus.fromValue(value);
    }

    default String mapBillStatus(BillStatus status) {
        return status == null ? null : status.name();
    }
}
