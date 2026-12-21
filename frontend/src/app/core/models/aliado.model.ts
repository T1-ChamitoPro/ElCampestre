import { Sede } from './sede.model';
import { TipoAliado } from './tipo-aliado.model';

export interface Aliado {
  id: string;
  sede: Sede;
  nombre: string;
  tipo: TipoAliado;
  tieneMenu: boolean;
  descripcion?: string;
  fechaHorario?: string;
  imagenUrl?: string;
  activo: boolean;
  creadoEn: string;
}
