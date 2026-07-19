CREATE TABLE encounters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    appointment_id BIGINT,
    encounter_date DATETIME NOT NULL,
    status VARCHAR(50) NOT NULL,
    type VARCHAR(50) NOT NULL,
    notes TEXT,
    diagnosis TEXT,
    CONSTRAINT fk_encounters_patient FOREIGN KEY (patient_id) REFERENCES users(id),
    CONSTRAINT fk_encounters_doctor FOREIGN KEY (doctor_id) REFERENCES users(id),
    CONSTRAINT fk_encounters_appointment FOREIGN KEY (appointment_id) REFERENCES appointments(id)
);

CREATE INDEX idx_encounters_tenant ON encounters(tenant_id);
CREATE INDEX idx_encounters_patient ON encounters(patient_id);
CREATE INDEX idx_encounters_doctor ON encounters(doctor_id);
CREATE INDEX idx_encounters_date ON encounters(encounter_date);
CREATE INDEX idx_encounters_status ON encounters(status);
