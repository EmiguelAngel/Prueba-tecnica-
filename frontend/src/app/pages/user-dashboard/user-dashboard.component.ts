import { Component, OnInit } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { LoanService } from '../../core/services/loan.service';
import { AuthService } from '../../core/services/auth.service';
import { Loan, ApiError } from '../../models';

@Component({
  selector: 'app-user-dashboard',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="page-container">
      <div class="header-bar">
        <h1>Bienvenido, {{ authService.currentUser?.fullName ?? 'Usuario' }}</h1>
        <button class="btn btn-outline" (click)="logout()">Cerrar Sesión</button>
      </div>

      <div class="card">
        <h2>Solicitar Préstamo</h2>
        <p class="subtitle">Ingrese el monto y plazo que desea solicitar</p>

        @if (successMessage) {
          <div class="alert alert-success">{{ successMessage }}</div>
        }
        @if (errorMessage) {
          <div class="alert alert-error">{{ errorMessage }}</div>
        }

        <form [formGroup]="loanForm" (ngSubmit)="submitLoan()">
          <div class="form-group">
            <label for="amount">Monto</label>
            <input id="amount" type="number" formControlName="amount" placeholder="Monto"
                   [class.invalid]="isInvalid('amount')" />
            @if (isInvalid('amount')) {
              <div class="error-msg">Monto numérico positivo requerido</div>
            }
          </div>

          <div class="form-group">
            <label for="termMonths">Plazo (meses)</label>
            <input id="termMonths" type="number" formControlName="termMonths" placeholder="Plazo en meses"
                   [class.invalid]="isInvalid('termMonths')" />
            @if (isInvalid('termMonths')) {
              <div class="error-msg">Plazo entre 1 y 360 meses</div>
            }
          </div>

          <button type="submit" class="btn btn-primary" [disabled]="submitting || loanForm.invalid">
            {{ submitting ? 'Enviando...' : 'Solicitar' }}
          </button>
        </form>
      </div>

      <div class="card">
        <h2>Mis Préstamos</h2>
        @if (loans.length === 0) {
          <p class="empty-state">No tiene préstamos registrados.</p>
        } @else {
          @for (loan of loans; track loan.id) {
            <div class="loan-item">
              <span class="loan-info">
                Monto: {{ formatAmount(loan.amount) }} — Plazo: {{ loan.termMonths }} meses —
                Estado: <span [class]="'status-' + loanService.getStatusLabel(loan.status)">
                  {{ loanService.getStatusLabel(loan.status) }}
                </span>
              </span>
            </div>
          }
        }
      </div>
    </div>
  `
})
export class UserDashboardComponent implements OnInit {

  loans: Loan[] = [];
  submitting = false;
  successMessage = '';
  errorMessage = '';

  readonly loanForm = this.fb.group({
    amount: [null as number | null, [Validators.required, Validators.min(0.01)]],
    termMonths: [null as number | null, [Validators.required, Validators.min(1), Validators.max(360)]]
  });

  constructor(
    private readonly fb: FormBuilder,
    readonly loanService: LoanService,
    readonly authService: AuthService,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    if (this.authService.isAdmin) {
      this.router.navigate(['/admin']);
      return;
    }
    this.loadLoans();
    this.loanService.loans$.subscribe(loans => this.loans = loans);
  }

  loadLoans(): void {
    this.loanService.loadLoans().subscribe();
  }

  isInvalid(field: string): boolean {
    const control = this.loanForm.get(field);
    return !!(control && control.invalid && control.touched);
  }

  submitLoan(): void {
    if (this.loanForm.invalid) {
      this.loanForm.markAllAsTouched();
      return;
    }

    this.submitting = true;
    this.successMessage = '';
    this.errorMessage = '';
    const { amount, termMonths } = this.loanForm.getRawValue();

    this.loanService.requestLoan({ amount: amount!, termMonths: termMonths! }).subscribe({
      next: () => {
        this.successMessage = 'Solicitud enviada correctamente';
        this.loanForm.reset();
      },
      error: (err) => {
        const apiError = err.error as ApiError;
        this.errorMessage = apiError?.message ?? 'Error al solicitar préstamo';
      },
      complete: () => { this.submitting = false; }
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  formatAmount(amount: number): string {
    return '$' + amount;
  }
}
