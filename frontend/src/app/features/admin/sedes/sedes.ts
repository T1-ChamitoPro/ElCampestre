import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AdminService } from '../../../core/services/admin.service';
import { Sede } from '../../../core/models';

@Component({
  selector: 'app-sedes',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './sedes.html',
  styleUrl: './sedes.css'
})
export class Sedes implements OnInit {
  private fb = inject(FormBuilder);
  private adminService = inject(AdminService);

  sedes = signal<Sede[]>([]);
  cargando = signal(false);
  guardando = signal(false);
  editandoId = signal<string | null>(null);
  mensaje = signal<{ tipo: 'ok' | 'error'; texto: string } | null>(null);

  form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required]],
    direccion: [''],
    horario: [''],
    activo: [true]
  });

  ngOnInit(): void {
    this.cargarSedes();
  }

  cargarSedes(): void {
    this.cargando.set(true);
    this.adminService.listarTodasSedes().subscribe({
      next: (data) => {
        this.sedes.set(data);
        this.cargando.set(false);
      },
      error: () => {
        this.cargando.set(false);
        this.mostrarMensaje('error', 'No se pudieron cargar las sedes.');
      }
    });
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
      ? this.adminService.actualizarSede(id, payload)
      : this.adminService.crearSede(payload);

    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.mostrarMensaje('ok', id ? 'Sede actualizada correctamente.' : 'Sede creada correctamente.');
        this.cancelarEdicion();
        this.cargarSedes();
      },
      error: (err) => {
        this.guardando.set(false);
        this.mostrarMensaje('error', err.error?.error || 'No se pudo guardar la sede.');
      }
    });
  }

  editar(sede: Sede): void {
    this.editandoId.set(sede.id);
    this.form.patchValue({
      nombre: sede.nombre,
      direccion: sede.direccion || '',
      horario: sede.horario || '',
      activo: sede.activo
    });
  }

  eliminar(id: string): void {
    if (!confirm('¿Estás seguro de eliminar esta sede? Se podrían afectar sus menús y aliados asociados.')) return;

    this.adminService.eliminarSede(id).subscribe({
      next: () => {
        this.mostrarMensaje('ok', 'Sede eliminada.');
        if (this.editandoId() === id) {
          this.cancelarEdicion();
        }
        this.cargarSedes();
      },
      error: () => this.mostrarMensaje('error', 'No se pudo eliminar la sede.')
    });
  }

  cancelarEdicion(): void {
    this.editandoId.set(null);
    this.form.reset({
      nombre: '',
      direccion: '',
      horario: '',
      activo: true
    });
  }

  private mostrarMensaje(tipo: 'ok' | 'error', texto: string): void {
    this.mensaje.set({ tipo, texto });
    setTimeout(() => this.mensaje.set(null), 3500);
  }
}
