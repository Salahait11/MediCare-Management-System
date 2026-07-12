/**
 * Unified clinic identity — Morocco (PFE).
 * Use these constants everywhere (navbar, footer, invoices, emails).
 */
export const CLINIC = {
  name: 'Clinique Atlas Santé',
  nameShort: 'Atlas Santé',
  domain: 'www.clinique-atlas.ma',
  email: 'contact@clinique-atlas.ma',
  phone: '+212 522 000 000',
  phoneSecondary: '+212 661 000 000',
  address: 'Boulevard Zerktouni, Casablanca 20000, Maroc',
  city: 'Casablanca',
  country: 'Maroc',
  currency: 'MAD',
  currencySymbol: 'DH',
  timezone: 'Africa/Casablanca',
  /** Demo fiscal IDs — replace before real production */
  fiscal: {
    legalName: 'Clinique Atlas Santé SARL',
    ice: '001234567000012',
    ifTaxId: '12345678',
    rc: 'RC Casablanca 123456',
    defaultTvaRate: 20,
  },
} as const;
