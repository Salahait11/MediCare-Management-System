/**
 * Phase A — PrimeNG 18 + Aura preset "Atlas"
 * Primary teal médical (#0d9488) aligné sur les design tokens.
 *
 * Usage: providePrimeNG(atlasPrimeNGConfig) dans AppModule.providers
 */
import { definePreset } from '@primeuix/themes';
import Aura from '@primeng/themes/aura';
import type { PrimeNGConfigType } from 'primeng/config';

/** Palette primary teal (échelle 50–950) */
const atlasPrimary = {
  50: '#f0fdfa',
  100: '#ccfbf1',
  200: '#99f6e4',
  300: '#5eead4',
  400: '#2dd4bf',
  500: '#14b8a6',
  600: '#0d9488',
  700: '#0f766e',
  800: '#115e59',
  900: '#134e4a',
  950: '#042f2e'
};

/**
 * Preset Aura customisé Clinique Atlas Santé.
 * darkModeSelector suit ThemeService ([data-theme="dark"]).
 */
export const AtlasAura = definePreset(Aura, {
  semantic: {
    primary: atlasPrimary,
    colorScheme: {
      light: {
        primary: {
          color: '{primary.600}',
          inverseColor: '#ffffff',
          hoverColor: '{primary.700}',
          activeColor: '{primary.800}'
        },
        highlight: {
          background: '{primary.50}',
          focusBackground: '{primary.100}',
          color: '{primary.700}',
          focusColor: '{primary.800}'
        }
      },
      dark: {
        primary: {
          color: '{primary.400}',
          inverseColor: '{primary.950}',
          hoverColor: '{primary.300}',
          activeColor: '{primary.200}'
        },
        highlight: {
          background: 'color-mix(in srgb, {primary.400}, transparent 84%)',
          focusBackground: 'color-mix(in srgb, {primary.400}, transparent 76%)',
          color: 'rgba(255,255,255,.87)',
          focusColor: 'rgba(255,255,255,.87)'
        }
      }
    }
  }
});

/** Config injectée via providePrimeNG(...) */
export const atlasPrimeNGConfig: PrimeNGConfigType = {
  ripple: true,
  inputStyle: 'outlined',
  theme: {
    preset: AtlasAura,
    options: {
      /** Aligné avec ThemeService → document.documentElement data-theme */
      darkModeSelector: '[data-theme="dark"]',
      cssLayer: false
    }
  }
};
