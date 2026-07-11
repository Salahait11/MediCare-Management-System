import { Medicine } from '../medicine/medicine.model';

export class MedicineBill {
  id!: number;
  name!: string;
  /** Phone as string (e.g. +212 6XX-XXXXXX) */
  phone!: string;
  email!: string;
  address!: string;
  invoiceDate!: Date | string;
  totalAmount!: number;
  amountPaid!: number;
  balance!: number;
  status!: string;
  description!: string;
  currency: string = 'MAD';
  createdAt!: string;
  updatedAt!: string;

  medicineList: Medicine[] = [];
}
