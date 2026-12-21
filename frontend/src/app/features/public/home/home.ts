import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { PublicService } from '../../../core/services/public.service';
import { Aliado, AliadoProducto, Menu, Sede } from '../../../core/models';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class Home implements OnInit {
  private publicService = inject(PublicService);

  sedes = signal<Sede[]>([]);
  sedeActiva = signal<Sede | null>(null);
  platos = signal<Menu[]>([]);
  aliados = signal<Aliado[]>([]);

  cargandoSedes = signal(true);
  cargandoContenido = signal(false);

  platoDetalle = signal<Menu | null>(null);
  aliadoModal = signal<Aliado | null>(null);
  productosAliado = signal<AliadoProducto[]>([]);
  cargandoProductos = signal(false);
  productoDetalle = signal<AliadoProducto | null>(null);

  esTemaBar = computed(() =>
    (this.sedeActiva()?.nombre || '').toLowerCase().includes('bar')
  );

  ngOnInit(): void {
    this.publicService.listarSedesActivas().subscribe({
      next: (data) => {
        this.sedes.set(data);
        this.cargandoSedes.set(false);
      },
      error: () => this.cargandoSedes.set(false)
    });
  }

  elegirSede(sede: Sede): void {
    this.sedeActiva.set(sede);
    this.cerrarModales();
    this.cargarContenidoSede(sede.id);
  }

  cambiarSede(): void {
    this.sedeActiva.set(null);
    this.platos.set([]);
    this.aliados.set([]);
    this.cerrarModales();
  }

  private cargarContenidoSede(sedeId: string): void {
    this.cargandoContenido.set(true);

    this.publicService.listarMenuPorSede(sedeId).subscribe({
      next: (menu) => {
        this.platos.set(menu);
        this.cargandoContenido.set(false);
      },
      error: () => this.cargandoContenido.set(false)
    });

    this.publicService.listarAliadosPorSede(sedeId).subscribe({
      next: (aliados) => this.aliados.set(aliados),
      error: () => this.aliados.set([])
    });
  }

  verPlato(plato: Menu): void {
    this.platoDetalle.set(plato);
  }

  cerrarPlato(): void {
    this.platoDetalle.set(null);
  }

  verProductosAliado(aliado: Aliado): void {
    this.aliadoModal.set(aliado);
    this.productosAliado.set([]);
    this.cargandoProductos.set(true);

    this.publicService.listarProductosDeAliado(aliado.id).subscribe({
      next: (prods) => {
        this.productosAliado.set(prods);
        this.cargandoProductos.set(false);
      },
      error: () => this.cargandoProductos.set(false)
    });
  }

  cerrarAliadoModal(): void {
    this.aliadoModal.set(null);
    this.productosAliado.set([]);
    this.productoDetalle.set(null);
  }

  verProductoDetalle(prod: AliadoProducto): void {
    this.productoDetalle.set(prod);
  }

  cerrarProductoDetalle(): void {
    this.productoDetalle.set(null);
  }

  private cerrarModales(): void {
    this.platoDetalle.set(null);
    this.aliadoModal.set(null);
    this.productoDetalle.set(null);
  }
}
