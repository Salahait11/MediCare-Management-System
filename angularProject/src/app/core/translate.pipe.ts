import { ChangeDetectorRef, OnDestroy, Pipe, PipeTransform } from '@angular/core';
import { Subscription } from 'rxjs';
import { LanguageService } from './language.service';

@Pipe({
  name: 't',
  pure: false // re-evaluate when language changes
})
export class TranslatePipe implements PipeTransform, OnDestroy {
  private lastKey = '';
  private lastValue = '';
  private sub: Subscription;

  constructor(
    private languageService: LanguageService,
    private cdr: ChangeDetectorRef
  ) {
    this.sub = this.languageService.dict$.subscribe(() => {
      this.lastKey = '';
      this.cdr.markForCheck();
    });
  }

  transform(key: string, params?: Record<string, string | number>): string {
    if (!key) {
      return '';
    }
    const value = this.languageService.instant(key, params);
    this.lastKey = key;
    this.lastValue = value;
    return value;
  }

  ngOnDestroy(): void {
    this.sub?.unsubscribe();
  }
}
