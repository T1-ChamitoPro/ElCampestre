import { Aliado } from './aliado.model';

export interface AliadoProducto {
  id: string;
  aliado: Aliado;
  nombre: string;
  descripcion?: string;
  precio: number;
  imagenUrl?: string;
  creadoEn: string;
}
