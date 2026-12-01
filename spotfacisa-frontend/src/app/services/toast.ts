import { Injectable, signal } from '@angular/core';

export type ToastTipo = 'sucesso' | 'erro';

export interface Toast {
  id: number;
  tipo: ToastTipo;
  mensagem: string;
}

const MAX_TOASTS = 3;
const AUTO_DISMISS_MS = 5000;

@Injectable({ providedIn: 'root' })
export class ToastService {
  readonly toasts = signal<Toast[]>([]);

  private nextId = 1;
  private readonly timers = new Map<number, ReturnType<typeof setTimeout>>();
  private readonly remaining = new Map<number, number>();
  private readonly startedAt = new Map<number, number>();
  private readonly paused = new Set<number>();

  sucesso(mensagem: string): void {
    this.push('sucesso', mensagem);
  }

  erro(mensagem: string): void {
    this.push('erro', mensagem);
  }

  dispensar(id: number): void {
    this.clearTimer(id);
    this.toasts.update((list) => list.filter((toast) => toast.id !== id));
  }

  pausar(id: number): void {
    if (this.paused.has(id) || !this.timers.has(id)) {
      return;
    }

    const started = this.startedAt.get(id) ?? Date.now();
    const remaining = this.remaining.get(id) ?? AUTO_DISMISS_MS;
    const elapsed = Date.now() - started;
    this.remaining.set(id, Math.max(0, remaining - elapsed));
    this.clearTimer(id, false);
    this.paused.add(id);
  }

  retomar(id: number): void {
    if (!this.paused.has(id)) {
      return;
    }

    this.paused.delete(id);
    const remaining = this.remaining.get(id) ?? AUTO_DISMISS_MS;
    this.schedule(id, remaining);
  }

  private push(tipo: ToastTipo, mensagem: string): void {
    const toast: Toast = { id: this.nextId++, tipo, mensagem };
    this.toasts.update((list) => {
      const next = [toast, ...list];
      while (next.length > MAX_TOASTS) {
        const removed = next.pop();
        if (removed) {
          this.clearTimer(removed.id);
        }
      }
      return next;
    });
    this.schedule(toast.id, AUTO_DISMISS_MS);
  }

  private schedule(id: number, delay: number): void {
    this.clearTimer(id, false);
    this.remaining.set(id, delay);
    this.startedAt.set(id, Date.now());
    this.timers.set(
      id,
      setTimeout(() => this.dispensar(id), delay),
    );
  }

  private clearTimer(id: number, clearMeta = true): void {
    const timer = this.timers.get(id);
    if (timer !== undefined) {
      clearTimeout(timer);
      this.timers.delete(id);
    }
    if (clearMeta) {
      this.remaining.delete(id);
      this.startedAt.delete(id);
      this.paused.delete(id);
    }
  }
}
