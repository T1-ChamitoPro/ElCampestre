import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Aliado, AliadoProducto, Menu, Sede } from '../models';

@Injectable({
  providedIn: 'root'
})
export class PublicService {
  private http = inject(HttpClient);
  private apiUrl = `${environment.apiUrl}/public`;

  listarSedesActivas(): Observable<Sede[]> {
    return this.http.get<Sede[]>(`${this.apiUrl}/sedes`);
  }

  listarMenuPorSede(sedeId: string): Observable<Menu[]> {
    return this.http.get<Menu[]>(`${this.apiUrl}/sedes/${sedeId}/menu`);
  }

  listarAliadosPorSede(sedeId: string): Observable<Aliado[]> {
    return this.http.get<Aliado[]>(`${this.apiUrl}/sedes/${sedeId}/aliados`);
  }

  listarProductosDeAliado(aliadoId: string): Observable<AliadoProducto[]> {
    return this.http.get<AliadoProducto[]>(`${this.apiUrl}/aliados/${aliadoId}/productos`);
  }
}
