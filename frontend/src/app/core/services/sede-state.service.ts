import { Injectable, signal } from '@angular/core';
import { Sede } from '../models';

@Injectable({
  providedIn: 'root'
})
export class SedeStateService {
  sedesDisponibles = signal<Sede[]>([]);

  sedeActiva = signal<Sede | null>(this.obtenerSedeGuardada());

  constructor() {
    const sede = this.sedeActiva();
    if (sede) {
      this.aplicarTema(sede);
    }
  }

  setSedes(sedes: Sede[]): void {
    this.sedesDisponibles.set(sedes);
    if (!this.sedeActiva() && sedes.length > 0) {
      this.seleccionarSede(sedes[0]);
    }
  }

  seleccionarSede(sede: Sede): void {
    this.sedeActiva.set(sede);
    localStorage.setItem('sedeActiva', JSON.stringify(sede));
    this.aplicarTema(sede);
  }

  private aplicarTema(sede: Sede): void {
    const slug = sede.nombre.toLowerCase().replace(/\s+/g, '-');
    document.body.setAttribute('data-tema', slug);
  }

  private obtenerSedeGuardada(): Sede | null {
    const raw = localStorage.getItem('sedeActiva');
    if (!raw) return null;
    try {
      return JSON.parse(raw) as Sede;
    } catch {
      return null;
    }
  }
}
