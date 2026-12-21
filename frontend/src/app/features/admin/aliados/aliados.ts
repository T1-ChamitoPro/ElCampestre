import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AdminService } from '../../../core/services/admin.service';
import { Aliado, AliadoProducto, Sede, TipoAliado } from '../../../core/models';

@Component({
  selector: 'app-aliados',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './aliados.html',
  styleUrl: './aliados.css'
})
export class Aliados implements OnInit {
  private fb = inject(FormBuilder);
  private adminService = inject(AdminService);

  sedes = signal<Sede[]>([]);
  sedeSeleccionadaId = signal<string>('');
  aliados = signal<Aliado[]>([]);
  aliadoSeleccionado = signal<Aliado | null>(null);
  productos = signal<AliadoProducto[]>([]);

  cargando = signal(false);
  cargandoProductos = signal(false);
  guardandoAliado = signal(false);
  guardandoProducto = signal(false);
  subiendoImagenProducto = signal(false);
  arrastrandoProducto = signal(false);

  editandoAliadoId = signal<string | null>(null);
  editandoProductoId = signal<string | null>(null);
  mensaje = signal<{ tipo: 'ok' | 'error'; texto: string } | null>(null);
  productoSeleccionado = signal<any | null>(null);
  
  aliadoForm = this.fb.nonNullable.group({
    sedeId: ['', [Validators.required]],
    nombre: ['', [Validators.required]],
    tipo: ['CONSUMO' as TipoAliado, [Validators.required]],
    tieneMenu: [false],
    descripcion: [''],
    fechaHorario: [''],
    imagenUrl: [''],
    activo: [true]
  });

  productoForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required]],
    descripcion: [''],
    precio: [0, [Validators.required, Validators.min(0)]],
    imagenUrl: ['']
  });

  ngOnInit(): void {
    this.cargarSedes();
  }

  cargarSedes(): void {
    this.adminService.listarTodasSedes().subscribe({
      next: (data) => {
        this.sedes.set(data);
        if (data.length > 0 && !this.sedeSeleccionadaId()) {
          this.seleccionarSede(data[0].id);
        }
      },
      error: () => this.mostrarMensaje('error', 'No se pudieron cargar las sedes.')
    });
  }

  seleccionarSede(sedeId: string): void {
    this.sedeSeleccionadaId.set(sedeId);
    this.aliadoForm.patchValue({ sedeId });
    this.cerrarProductos();
    this.cancelarEdicionAliado();
    this.cargarAliados(sedeId);
  }

  cargarAliados(sedeId: string): void {
    if (!sedeId) return;
    this.cargando.set(true);
    this.adminService.listarAliadosPorSede(sedeId).subscribe({
      next: (data) => {
        this.aliados.set(data);
        this.cargando.set(false);
      },
      error: () => {
        this.cargando.set(false);
        this.mostrarMensaje('error', 'Error al cargar los aliados de esta sede.');
      }
    });
  }

  guardarAliado(): void {
    if (this.aliadoForm.invalid) {
      this.aliadoForm.markAllAsTouched();
      return;
    }

    const payload = this.aliadoForm.getRawValue();
    this.guardandoAliado.set(true);
    const id = this.editandoAliadoId();

    const peticion = id
      ? this.adminService.actualizarAliado(id, payload)
      : this.adminService.crearAliado(payload);

    peticion.subscribe({
      next: () => {
        this.guardandoAliado.set(false);
        this.mostrarMensaje('ok', id ? 'Aliado actualizado.' : 'Aliado creado correctamente.');
        this.cancelarEdicionAliado();
        this.cargarAliados(this.sedeSeleccionadaId());
      },
      error: (err) => {
        this.guardandoAliado.set(false);
        this.mostrarMensaje('error', err.error?.error || 'No se pudo guardar el aliado.');
      }
    });
  }

  editarAliado(aliado: Aliado): void {
    this.editandoAliadoId.set(aliado.id);
    this.aliadoForm.patchValue({
      sedeId: aliado.sede.id,
      nombre: aliado.nombre,
      tipo: aliado.tipo,
      tieneMenu: aliado.tieneMenu,
      descripcion: aliado.descripcion || '',
      fechaHorario: aliado.fechaHorario || '',
      imagenUrl: aliado.imagenUrl || '',
      activo: aliado.activo
    });
  }

  eliminarAliado(id: string): void {
    if (!confirm('¿Eliminar este aliado y sus productos asociados?')) return;

    this.adminService.eliminarAliado(id).subscribe({
      next: () => {
        this.mostrarMensaje('ok', 'Aliado eliminado.');
        if (this.aliadoSeleccionado()?.id === id) {
          this.cerrarProductos();
        }
        this.cargarAliados(this.sedeSeleccionadaId());
      },
      error: () => this.mostrarMensaje('error', 'No se pudo eliminar el aliado.')
    });
  }

  cancelarEdicionAliado(): void {
    this.editandoAliadoId.set(null);
    this.aliadoForm.reset({
      sedeId: this.sedeSeleccionadaId(),
      nombre: '',
      tipo: 'CONSUMO',
      tieneMenu: false,
      descripcion: '',
      fechaHorario: '',
      imagenUrl: '',
      activo: true
    });
  }

  // --- PRODUCTOS DEL ALIADO ---
  verProductos(aliado: Aliado): void {
    this.aliadoSeleccionado.set(aliado);
    this.cancelarEdicionProducto();
    this.cargarProductos(aliado.id);
  }

  cerrarProductos(): void {
    this.aliadoSeleccionado.set(null);
    this.productos.set([]);
    this.cancelarEdicionProducto();
  }

  cargarProductos(aliadoId: string): void {
    this.cargandoProductos.set(true);
    this.adminService.listarProductosAliado(aliadoId).subscribe({
      next: (data) => {
        this.productos.set(data);
        this.cargandoProductos.set(false);
      },
      error: () => {
        this.cargandoProductos.set(false);
        this.mostrarMensaje('error', 'No se pudieron cargar los productos del aliado.');
      }
    });
  }

  guardarProducto(): void {
    const aliado = this.aliadoSeleccionado();
    if (!aliado || this.productoForm.invalid) {
      this.productoForm.markAllAsTouched();
      return;
    }

    const payload = {
      aliadoId: aliado.id,
      ...this.productoForm.getRawValue()
    };

    this.guardandoProducto.set(true);
    const id = this.editandoProductoId();

    const peticion = id
      ? this.adminService.actualizarProductoAliado(id, payload)
      : this.adminService.crearProductoAliado(payload);

    peticion.subscribe({
      next: () => {
        this.guardandoProducto.set(false);
        this.mostrarMensaje('ok', id ? 'Producto actualizado.' : 'Producto agregado.');
        this.cancelarEdicionProducto();
        this.cargarProductos(aliado.id);
      },
      error: (err) => {
        this.guardandoProducto.set(false);
        this.mostrarMensaje('error', err.error?.error || 'No se pudo guardar el producto.');
      }
    });
  }

  editarProducto(prod: AliadoProducto): void {
    this.editandoProductoId.set(prod.id);
    this.productoForm.patchValue({
      nombre: prod.nombre,
      descripcion: prod.descripcion || '',
      precio: prod.precio,
      imagenUrl: prod.imagenUrl || ''
    });
  }

  eliminarProducto(id: string): void {
    const aliado = this.aliadoSeleccionado();
    if (!aliado || !confirm('¿Eliminar este producto?')) return;

    this.adminService.eliminarProductoAliado(id).subscribe({
      next: () => {
        this.mostrarMensaje('ok', 'Producto eliminado.');
        this.cargarProductos(aliado.id);
      },
      error: () => this.mostrarMensaje('error', 'No se pudo eliminar el producto.')
    });
  }

  cancelarEdicionProducto(): void {
    this.editandoProductoId.set(null);
    this.productoForm.reset({
      nombre: '',
      descripcion: '',
      precio: 0,
      imagenUrl: ''
    });
  }

  private mostrarMensaje(tipo: 'ok' | 'error', texto: string): void {
    this.mensaje.set({ tipo, texto });
    setTimeout(() => this.mensaje.set(null), 3500);
  }

  onDragOverProducto(event: DragEvent): void {
    event.preventDefault();
    this.arrastrandoProducto.set(true);
  }

  onDragLeaveProducto(event: DragEvent): void {
    event.preventDefault();
    this.arrastrandoProducto.set(false);
  }

  onDropProducto(event: DragEvent): void {
    event.preventDefault();
    this.arrastrandoProducto.set(false);
    const file = event.dataTransfer?.files?.[0];
    if (file) {
      this.procesarImagenProducto(file);
    }
  }

  onFileSelectedProducto(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (file) {
      this.procesarImagenProducto(file);
    }
    input.value = '';
  }

  quitarImagenProducto(): void {
    this.productoForm.patchValue({ imagenUrl: '' });
  }

  private procesarImagenProducto(file: File): void {
    if (!file.type.startsWith('image/')) {
      this.mostrarMensaje('error', 'Solo se permiten archivos de imagen.');
      return;
    }

    if (file.size > 5 * 1024 * 1024) {
      this.mostrarMensaje('error', 'La imagen supera el máximo de 5 MB.');
      return;
    }

    this.subiendoImagenProducto.set(true);
    this.adminService.subirImagen(file).subscribe({
      next: (res) => {
        this.productoForm.patchValue({ imagenUrl: res.url });
        this.subiendoImagenProducto.set(false);
        this.mostrarMensaje('ok', 'Imagen del producto subida correctamente.');
      },
      error: (err) => {
        this.subiendoImagenProducto.set(false);
        this.mostrarMensaje('error', err.error?.error || 'Error al subir la imagen.');
      }
    });
  }

  verDetalleProducto(prod: any): void {
    this.productoSeleccionado.set(prod);
  }

  cerrarDetalleProducto(): void {
    this.productoSeleccionado.set(null);
  }

}
