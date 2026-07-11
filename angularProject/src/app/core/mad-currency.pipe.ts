import { Pipe, PipeTransform } from '@angular/core';
import { CLINIC } from './branding';

/**
 * Formats amounts in Moroccan Dirham (MAD).
 * Examples: 1250 → "1 250,00 MAD"
 */
@Pipe({ name: 'mad' })
export class MadCurrencyPipe implements PipeTransform {
  transform(value: number | string | null | undefined, showCode = true): string {
    if (value === null || value === undefined || value === '') {
      return showCode ? `0,00 ${CLINIC.currency}` : '0,00';
    }
    const n = typeof value === 'string' ? Number(value) : value;
    if (Number.isNaN(n)) {
      return String(value);
    }
    const formatted = new Intl.NumberFormat('fr-MA', {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2
    }).format(n);
    return showCode ? `${formatted} ${CLINIC.currency}` : formatted;
  }
}
