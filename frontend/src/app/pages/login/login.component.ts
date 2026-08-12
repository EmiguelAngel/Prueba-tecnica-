import { Component } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../core/services/auth.service';
import { ApiError } from '../../models';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="login-page">
      <div class="card login-card">
        <h2>Iniciar Sesión</h2>
        <p class="subtitle">Ingrese sus credenciales para acceder</p>

        @if (errorMessage) {
          <div class="alert alert-error">{{ errorMessage }}</div>
        }

        <form [formGroup]="form" (ngSubmit)="onSubmit()">
          <div class="form-group">
            <label for="email">Email</label>
            <input id="email" type="email" formControlName="email" placeholder="Email"
                   [class.invalid]="isInvalid('email')" />
            @if (isInvalid('email')) {
              <div class="error-msg">Email válido requerido</div>
            }
          </div>

          <div class="form-group">
            <label for="password">Contraseña</label>
            <input id="password" type="password" formControlName="password" placeholder="Contraseña"
                   [class.invalid]="isInvalid('password')" />
            @if (isInvalid('password')) {
              <div class="error-msg">Contraseña requerida</div>
            }
          </div>

          <button type="submit" class="btn btn-primary" [disabled]="loading || form.invalid">
            {{ loading ? 'Ingresando...' : 'Ingresar' }}
          </button>
        </form>
      </div>
    </div>
  `
})
export class LoginComponent {

  loading = false;
  errorMessage = '';

  readonly form = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(3)]]
  });

  constructor(
    private readonly fb: FormBuilder,
    private readonly authService: AuthService,
    private readonly router: Router
  ) {}

  isInvalid(field: string): boolean {
    const control = this.form.get(field);
    return !!(control && control.invalid && control.touched);
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    const { email, password } = this.form.getRawValue();

    this.authService.login(email!, password!).subscribe({
      next: (response) => {
        this.authService.setSession(response);
        this.router.navigate([response.role === 'ADMIN' ? '/admin' : '/usuario']);
      },
      error: (err) => {
        this.loading = false;
        const apiError = err.error as ApiError;
        this.errorMessage = apiError?.message ?? 'Credenciales inválidas';
      },
      complete: () => { this.loading = false; }
    });
  }
}
