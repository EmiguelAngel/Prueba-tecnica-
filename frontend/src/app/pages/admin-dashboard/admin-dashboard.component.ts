import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { LoanService } from '../../core/services/loan.service';
import { AuthService } from '../../core/services/auth.service';
import { Loan, ApiError } from '../../models';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="page-container">
      <div class="header-bar">
        <h1>Hola, {{ authService.currentUser?.fullName ?? 'Admin' }}</h1>
        <button class="btn btn-outline" (click)="logout()">Cerrar Sesión</button>
      </div>

      <div class="card">
        <h2>Gestionar Solicitudes de Préstamos</h2>

        @if (errorMessage) {
          <div class="alert alert-error">{{ errorMessage }}</div>
        }

        @if (loans.length === 0) {
          <p class="empty-state">No hay solicitudes de préstamos.</p>
        } @else {
          @for (loan of loans; track loan.id) {
            <div class="loan-item">
              <span class="loan-info">
                Usuario: {{ loan.userEmail }} —
                Monto: {{ formatAmount(loan.amount) }} —
                Plazo: {{ loan.termMonths }} meses —
                Estado: <span [class]="'status-' + loanService.getStatusLabel(loan.status)">
                  {{ loanService.getStatusLabel(loan.status) }}
                </span>
              </span>
              @if (loan.status === 'PENDIENTE') {
                <div class="loan-actions">
                  <button class="btn btn-primary" [disabled]="processingId === loan.id"
                          (click)="approve(loan.id)">Aprobar</button>
                  <button class="btn btn-danger" [disabled]="processingId === loan.id"
                          (click)="reject(loan.id)">Rechazar</button>
                </div>
              }
            </div>
          }
        }
      </div>
    </div>
  `
})
export class AdminDashboardComponent implements OnInit {

  loans: Loan[] = [];
  processingId: number | null = null;
  errorMessage = '';

  constructor(
    readonly loanService: LoanService,
    readonly authService: AuthService,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    this.loanService.loadLoans().subscribe();
    this.loanService.loans$.subscribe(loans => this.loans = loans);
  }

  approve(id: number): void {
    this.processingId = id;
    this.errorMessage = '';
    this.loanService.approveLoan(id).subscribe({
      error: (err) => {
        const apiError = err.error as ApiError;
        this.errorMessage = apiError?.message ?? 'Error al aprobar';
        this.processingId = null;
      },
      complete: () => { this.processingId = null; }
    });
  }

  reject(id: number): void {
    this.processingId = id;
    this.errorMessage = '';
    this.loanService.rejectLoan(id).subscribe({
      error: (err) => {
        const apiError = err.error as ApiError;
        this.errorMessage = apiError?.message ?? 'Error al rechazar';
        this.processingId = null;
      },
      complete: () => { this.processingId = null; }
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
