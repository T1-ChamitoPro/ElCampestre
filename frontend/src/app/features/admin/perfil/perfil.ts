import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AdminService } from '../../../core/services/admin.service';
import { AdminPerfilResponse } from '../../../core/dto';

@Component({
  selector: 'app-perfil',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './perfil.html',
  styleUrl: './perfil.css'
})
export class Perfil implements OnInit {
  private fb = inject(FormBuilder);
  private adminService = inject(AdminService);

  perfil = signal<AdminPerfilResponse | null>(null);
  cargando = signal(false);
  guardando = signal(false);
  mensaje = signal<{ tipo: 'ok' | 'error'; texto: string } | null>(null);

  form = this.fb.nonNullable.group({
    passwordActual: ['', [Validators.required]],
    passwordNueva: ['', [Validators.required, Validators.minLength(6)]]
  });

  ngOnInit(): void {
    this.cargarPerfil();
  }

  cargarPerfil(): void {
    this.cargando.set(true);
    this.adminService.obtenerPerfil().subscribe({
      next: (data) => {
        this.perfil.set(data);
        this.cargando.set(false);
      },
      error: () => {
        this.cargando.set(false);
        this.mostrarMensaje('error', 'No se pudo cargar la información del perfil.');
      }
    });
  }

  cambiarPassword(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.guardando.set(true);
    this.adminService.cambiarPassword(this.form.getRawValue()).subscribe({
      next: (res) => {
        this.guardando.set(false);
        this.mostrarMensaje('ok', res.mensaje || 'Contraseña actualizada correctamente.');
        this.form.reset({
          passwordActual: '',
          passwordNueva: ''
        });
      },
      error: (err) => {
        this.guardando.set(false);
        this.mostrarMensaje('error', err.error?.error || 'No se pudo actualizar la contraseña.');
      }
    });
  }

  private mostrarMensaje(tipo: 'ok' | 'error', texto: string): void {
    this.mensaje.set({ tipo, texto });
    setTimeout(() => this.mensaje.set(null), 4000);
  }
}
