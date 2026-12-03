import { DOCUMENT } from '@angular/common';
import { Injectable, inject } from '@angular/core';

export type Theme = 'light' | 'dark';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly document = inject(DOCUMENT);
  tema: Theme = this.lerPreferencia();

  constructor() {
    this.aplicarTema(this.tema);
  }

  alternarTema(): void {
    this.aplicarTema(this.tema === 'light' ? 'dark' : 'light');
    try {
      localStorage.setItem('zelo-theme', this.tema);
    } catch {
      // A aplicação continua funcionando mesmo se o armazenamento estiver indisponível.
    }
  }

  private lerPreferencia(): Theme {
    try {
      return localStorage.getItem('zelo-theme') === 'dark' ? 'dark' : 'light';
    } catch {
      return 'light';
    }
  }

  private aplicarTema(theme: Theme): void {
    this.tema = theme;
    this.document.documentElement.setAttribute('data-theme', theme);
    this.document.documentElement.style.colorScheme = theme;
  }
}
