export interface Encounter {
  id?: number;
  patientId: number;
  patientName?: string;
  doctorId: number;
  doctorName?: string;
  appointmentId?: number;
  encounterDate: string;
  status: 'PLANNED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
  type: 'INITIAL' | 'FOLLOW_UP' | 'EMERGENCY';
  notes?: string;
  diagnosis?: string;
}

export type EncounterStatusFilter = 'ALL' | 'PLANNED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
