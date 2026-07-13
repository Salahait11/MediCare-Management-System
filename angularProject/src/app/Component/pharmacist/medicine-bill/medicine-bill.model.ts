import { Medicine } from '../medicine/medicine.model';
import { BillStatus } from './medicine-bill-status';

export class MedicineBill {
  id!: number;
  /** Legal sequential number e.g. FAC-2026-000123 */
  invoiceNumber?: string;
  /** INVOICE | CREDIT_NOTE */
  invoiceType?: string;
  relatedInvoiceId?: number;
  name!: string;
  /** Phone as string (e.g. +212 6XX-XXXXXX) */
  phone!: string;
  email!: string;
  address!: string;
  invoiceDate!: Date | string;
  /** Legacy TTC (MAD whole dirhams) */
  totalAmount!: number;
  amountPaid!: number;
  balance!: number;
  status!: BillStatus;
  description!: string;
  currency: string = 'MAD';
  /** Fiscal breakdown (MAD) */
  amountHt?: number;
  tvaRate?: number;
  amountTva?: number;
  amountTtc?: number;
  clientIce?: string;
  clientIf?: string;
  sellerSnapshot?: string;
  fiscalFinalized?: boolean;
  createdAt!: string;
  updatedAt!: string;

  medicineList: Medicine[] = [];
}
