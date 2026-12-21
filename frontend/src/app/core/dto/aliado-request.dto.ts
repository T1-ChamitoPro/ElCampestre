import { TipoAliado } from '../models/tipo-aliado.model';

export interface AliadoRequest {
  sedeId: string;
  nombre: string;
  tipo: TipoAliado;
  tieneMenu?: boolean;
  descripcion?: string;
  fechaHorario?: string;
  imagenUrl?: string;
  activo?: boolean;
}
