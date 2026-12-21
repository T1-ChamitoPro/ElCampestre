import { Sede } from './sede.model';

export interface Menu {
  id: string;
  sede: Sede;
  nombre: string;
  descripcion?: string;
  precio: number;
  imagenUrl?: string;
  creadoEn: string;
}
