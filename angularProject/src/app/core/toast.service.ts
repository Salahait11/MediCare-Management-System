import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export type ToastType = 'success' | 'error' | 'info' | 'warning';

export interface ToastMessage {
  id: number;
  type: ToastType;
  text: string;
}

@Injectable({ providedIn: 'root' })
export class ToastService {
  private seq = 0;
  private readonly messagesSubject = new BehaviorSubject<ToastMessage[]>([]);
  readonly messages$ = this.messagesSubject.asObservable();

  success(text: string, ms = 3200): void {
    this.push('success', text, ms);
  }

  error(text: string, ms = 4500): void {
    this.push('error', text, ms);
  }

  info(text: string, ms = 3200): void {
    this.push('info', text, ms);
  }

  warning(text: string, ms = 3800): void {
    this.push('warning', text, ms);
  }

  dismiss(id: number): void {
    this.messagesSubject.next(this.messagesSubject.value.filter(m => m.id !== id));
  }

  private push(type: ToastType, text: string, ms: number): void {
    const id = ++this.seq;
    this.messagesSubject.next([...this.messagesSubject.value, { id, type, text }]);
    if (ms > 0) {
      setTimeout(() => this.dismiss(id), ms);
    }
  }
}
