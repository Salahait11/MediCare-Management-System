/**
 * Role shortcuts for route data (shared by feature route modules).
 */
export const R = {
  ADMIN: ['ADMIN'],
  STAFF_ADMIN: ['ADMIN'],
  DOCTOR: ['ADMIN', 'DOCTOR'],
  NURSE: ['ADMIN', 'NURSE'],
  RECEPTION: ['ADMIN', 'RECEPTIONIST'],
  PHARMA: ['ADMIN', 'PHARMACIST'],
  LAB: ['ADMIN', 'LAB'],
  PATIENT: ['ADMIN', 'PATIENT'],
  MEDICAL: ['ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST'],
  CLINICAL_READ: ['ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST', 'PATIENT'],
  ALL_STAFF: ['ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST', 'PHARMACIST', 'LAB'],
  AUTH: [
    'ADMIN',
    'DOCTOR',
    'NURSE',
    'RECEPTIONIST',
    'PHARMACIST',
    'LAB',
    'PATIENT',
  ],
} as const;
