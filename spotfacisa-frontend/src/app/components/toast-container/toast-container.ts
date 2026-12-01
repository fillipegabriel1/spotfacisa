import { Component, HostListener, inject } from '@angular/core';

import { ToastService } from '../../services/toast';

@Component({
  selector: 'app-toast-container',
  standalone: true,
  templateUrl: './toast-container.html',
  styleUrl: './toast-container.css',
})
export class ToastContainer {
  readonly toast = inject(ToastService);

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (document.querySelector('.header.menu-open')) {
      return;
    }

    const [maisRecente] = this.toast.toasts();
    if (maisRecente) {
      this.toast.dispensar(maisRecente.id);
    }
  }
}
