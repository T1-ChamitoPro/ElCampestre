import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Aliado, AliadoProducto, Menu, Sede } from '../models';
import {
  AdminPerfilResponse,
  AliadoProductoRequest,
  AliadoRequest,
  CambiarPasswordRequest,
  MenuRequest,
  SedeRequest
} from '../dto';

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  private http = inject(HttpClient);
  private apiUrl = `${environment.apiUrl}/admin`;

  listarTodasSedes(): Observable<Sede[]> {
    return this.http.get<Sede[]>(`${this.apiUrl}/sedes`);
  }

  crearSede(req: SedeRequest): Observable<Sede> {
    return this.http.post<Sede>(`${this.apiUrl}/sedes`, req);
  }

  actualizarSede(id: string, req: SedeRequest): Observable<Sede> {
    return this.http.put<Sede>(`${this.apiUrl}/sedes/${id}`, req);
  }

  eliminarSede(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/sedes/${id}`);
  }

  listarMenuPorSede(sedeId: string): Observable<Menu[]> {
    return this.http.get<Menu[]>(`${this.apiUrl}/sedes/${sedeId}/menu`);
  }

  crearPlato(req: MenuRequest): Observable<Menu> {
    return this.http.post<Menu>(`${this.apiUrl}/menu`, req);
  }

  actualizarPlato(id: string, req: MenuRequest): Observable<Menu> {
    return this.http.put<Menu>(`${this.apiUrl}/menu/${id}`, req);
  }

  eliminarPlato(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/menu/${id}`);
  }

  listarAliadosPorSede(sedeId: string): Observable<Aliado[]> {
    return this.http.get<Aliado[]>(`${this.apiUrl}/sedes/${sedeId}/aliados`);
  }

  crearAliado(req: AliadoRequest): Observable<Aliado> {
    return this.http.post<Aliado>(`${this.apiUrl}/aliados`, req);
  }

  actualizarAliado(id: string, req: AliadoRequest): Observable<Aliado> {
    return this.http.put<Aliado>(`${this.apiUrl}/aliados/${id}`, req);
  }

  eliminarAliado(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/aliados/${id}`);
  }

  listarProductosAliado(aliadoId: string): Observable<AliadoProducto[]> {
    return this.http.get<AliadoProducto[]>(`${this.apiUrl}/aliados/${aliadoId}/productos`);
  }

  crearProductoAliado(req: AliadoProductoRequest): Observable<AliadoProducto> {
    return this.http.post<AliadoProducto>(`${this.apiUrl}/aliados/productos`, req);
  }

  actualizarProductoAliado(id: string, req: AliadoProductoRequest): Observable<AliadoProducto> {
    return this.http.put<AliadoProducto>(`${this.apiUrl}/aliados/productos/${id}`, req);
  }

  eliminarProductoAliado(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/aliados/productos/${id}`);
  }

  obtenerPerfil(): Observable<AdminPerfilResponse> {
    return this.http.get<AdminPerfilResponse>(`${this.apiUrl}/me`);
  }

  cambiarPassword(req: CambiarPasswordRequest): Observable<{ mensaje: string }> {
    return this.http.put<{ mensaje: string }>(`${this.apiUrl}/password`, req);
  }

  subirImagen(file: File) {
  const formData = new FormData();
  formData.append('file', file);
  return this.http.post<{ url: string }>(`${this.apiUrl}/upload`, formData);
}

}
