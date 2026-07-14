export interface FiscalProfileModel {
  id?: number;
  legalName: string;
  tradeName?: string;
  ice?: string;
  ifTaxId?: string;
  rc?: string;
  patente?: string;
  cnss?: string;
  addressLine?: string;
  city?: string;
  postalCode?: string;
  country?: string;
  phone?: string;
  email?: string;
  website?: string;
  capitalMad?: number;
  defaultTvaRate?: number;
  invoicePrefix?: string;
  legalFooter?: string;
  bankRib?: string;
  bankName?: string;
  currency?: string;
  active?: boolean;
}
