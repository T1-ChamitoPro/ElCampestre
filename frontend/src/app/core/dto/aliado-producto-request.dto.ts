export interface AliadoProductoRequest {
  aliadoId: string;
  nombre: string;
  descripcion?: string;
  precio: number;
  imagenUrl?: string;
}
