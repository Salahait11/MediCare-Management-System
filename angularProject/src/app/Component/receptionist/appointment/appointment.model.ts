import { UserModel } from "../../../user/user.model";

export enum AppointmentStatus {
  PENDING = 'PENDING',
  CONFIRMED = 'CONFIRMED',
  ARRIVED = 'ARRIVED',
  WAITING = 'WAITING',
  IN_CONSULTATION = 'IN_CONSULTATION',
  COMPLETED = 'COMPLETED',
  CANCELLED = 'CANCELLED',
  NO_SHOW = 'NO_SHOW',
  LATE = 'LATE',
  URGENT = 'URGENT',
  VERY_URGENT = 'VERY_URGENT'
}

export enum AppointmentPriority {
  NORMAL = 'NORMAL',
  URGENT = 'URGENT',
  VERY_URGENT = 'VERY_URGENT'
}

export class AppointmentModel {
  id!: number;
  name!: string;
  email!: string;
  phone!: string;
  gender!: string;
  age!: number;
  birthday!: Date;
  date!: Date;
  time!: string;
  notes!: string;
  status?: AppointmentStatus = AppointmentStatus.PENDING;
  priority?: AppointmentPriority = AppointmentPriority.NORMAL;

  requestedBy: UserModel = new UserModel();
  doctor?: UserModel;

  // Timestamps
  arrivedAt?: Date;
  consultationStartedAt?: Date;
  noShowAt?: Date;

  // Cancellation tracking
  cancellationReason?: string;
  cancelledBy?: string;
}