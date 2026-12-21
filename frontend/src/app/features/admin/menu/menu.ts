import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AdminService } from '../../../core/services/admin.service';
import { Menu as MenuModel, Sede } from '../../../core/models';

@Component({
  selector: 'app-menu',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './menu.html',
  styleUrl: './menu.css'
})
export class Menu implements OnInit {
  private fb = inject(FormBuilder);
  private adminService = inject(AdminService);

  sedes = signal<Sede[]>([]);
  sedeSeleccionadaId = signal<string>('');
  platos = signal<MenuModel[]>([]);
  platoSeleccionado = signal<MenuModel | null>(null);

  cargando = signal(false);
  guardando = signal(false);
  editandoId = signal<string | null>(null);
  mensaje = signal<{ tipo: 'ok' | 'error'; texto: string } | null>(null);

  subiendoImagen = signal(false);
  arrastrando = signal(false);

  form = this.fb.nonNullable.group({
    sedeId: ['', [Validators.required]],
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
    this.form.patchValue({ sedeId });
    this.cerrarDetalle();
    this.cancelarEdicion();
    this.cargarPlatos(sedeId);
  }

  cargarPlatos(sedeId: string): void {
    if (!sedeId) return;
    this.cargando.set(true);
    this.adminService.listarMenuPorSede(sedeId).subscribe({
      next: (data) => {
        this.platos.set(data);
        this.cargando.set(false);
      },
      error: () => {
        this.cargando.set(false);
        this.mostrarMensaje('error', 'Error al cargar el menú de esta sede.');
      }
    });
  }

  verDetalle(plato: MenuModel): void {
    this.platoSeleccionado.set(plato);
  }

  cerrarDetalle(): void {
    this.platoSeleccionado.set(null);
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    this.arrastrando.set(true);
  }

  onDragLeave(event: DragEvent): void {
    event.preventDefault();
    this.arrastrando.set(false);
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    this.arrastrando.set(false);
    const file = event.dataTransfer?.files?.[0];
    if (file) {
      this.procesarImagen(file);
    }
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (file) {
      this.procesarImagen(file);
    }
    input.value = '';
  }

  quitarImagen(): void {
    this.form.patchValue({ imagenUrl: '' });
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload = this.form.getRawValue();
    this.guardando.set(true);
    const id = this.editandoId();

    const peticion = id
      ? this.adminService.actualizarPlato(id, payload)
      : this.adminService.crearPlato(payload);

    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.mostrarMensaje('ok', id ? 'Plato actualizado correctamente.' : 'Plato agregado al menú.');
        this.cancelarEdicion();
        this.cargarPlatos(this.sedeSeleccionadaId());
      },
      error: (err) => {
        this.guardando.set(false);
        this.mostrarMensaje('error', err.error?.error || 'No se pudo guardar el plato.');
      }
    });
  }

  editar(plato: MenuModel): void {
    this.editandoId.set(plato.id);
    this.form.patchValue({
      sedeId: plato.sede.id,
      nombre: plato.nombre,
      descripcion: plato.descripcion || '',
      precio: plato.precio,
      imagenUrl: plato.imagenUrl || ''
    });
  }

  eliminar(id: string): void {
    if (!confirm('¿Estás seguro de eliminar este plato del menú?')) return;

    this.adminService.eliminarPlato(id).subscribe({
      next: () => {
        if (this.platoSeleccionado()?.id === id) {
          this.cerrarDetalle();
        }
        this.mostrarMensaje('ok', 'Plato eliminado.');
        this.cargarPlatos(this.sedeSeleccionadaId());
      },
      error: () => this.mostrarMensaje('error', 'No se pudo eliminar el plato.')
    });
  }

  cancelarEdicion(): void {
    this.editandoId.set(null);
    this.form.reset({
      sedeId: this.sedeSeleccionadaId(),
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

  private procesarImagen(file: File): void {
    if (!file.type.startsWith('image/')) {
      this.mostrarMensaje('error', 'Solo se permiten archivos de imagen.');
      return;
    }

    if (file.size > 5 * 1024 * 1024) {
      this.mostrarMensaje('error', 'La imagen supera el máximo de 5 MB.');
      return;
    }

    this.subiendoImagen.set(true);
    this.adminService.subirImagen(file).subscribe({
      next: (res) => {
        this.form.patchValue({ imagenUrl: res.url });
        this.subiendoImagen.set(false);
        this.mostrarMensaje('ok', 'Imagen subida correctamente.');
      },
      error: (err) => {
        this.subiendoImagen.set(false);
        this.mostrarMensaje('error', err.error?.error || 'Error al subir la imagen.');
      }
    });
  }
}
