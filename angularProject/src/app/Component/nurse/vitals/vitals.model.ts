export interface VitalsEntry {
  id?: number;
  patientId: number;
  systolic?: number;
  diastolic?: number;
  temperature?: number;
  weight?: number;
  heartRate?: number;
  oxygenSaturation?: number;
  respiratoryRate?: number;
  notes?: string;
  recordedAt?: Date;
  recordedBy?: string;
}

export interface VitalsRange {
  min: number;
  max: number;
  unit: string;
  labelKey: string;
}

export const VITALS_RANGES: Record<string, VitalsRange> = {
  systolic:    { min: 90, max: 140, unit: 'mmHg', labelKey: 'VITALS.SYSTOLIC' },
  diastolic:   { min: 60, max: 90,  unit: 'mmHg', labelKey: 'VITALS.DIASTOLIC' },
  temperature: { min: 36.0, max: 37.5, unit: '°C', labelKey: 'VITALS.TEMPERATURE' },
  weight:      { min: 30, max: 200, unit: 'kg', labelKey: 'VITALS.WEIGHT' },
  heartRate:   { min: 60, max: 100, unit: 'bpm', labelKey: 'VITALS.HEART_RATE' },
  oxygenSaturation: { min: 95, max: 100, unit: '%', labelKey: 'VITALS.O2_SAT' },
  respiratoryRate:  { min: 12, max: 20, unit: '/min', labelKey: 'VITALS.RESP_RATE' }
};
