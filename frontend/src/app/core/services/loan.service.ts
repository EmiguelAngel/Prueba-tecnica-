import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CreateLoanRequest, Loan } from '../../models';

@Injectable({ providedIn: 'root' })
export class LoanService {

  private readonly loansSubject = new BehaviorSubject<Loan[]>([]);
  readonly loans$ = this.loansSubject.asObservable();

  constructor(private readonly http: HttpClient) {}

  loadLoans(): Observable<Loan[]> {
    return this.http.get<Loan[]>(`${environment.apiUrl}/loans`).pipe(
      tap(loans => this.loansSubject.next(loans))
    );
  }

  requestLoan(request: CreateLoanRequest): Observable<Loan> {
    return this.http.post<Loan>(`${environment.apiUrl}/loans`, request).pipe(
      tap(() => this.loadLoans().subscribe())
    );
  }

  approveLoan(id: number): Observable<Loan> {
    return this.http.patch<Loan>(`${environment.apiUrl}/loans/${id}/approve`, {}).pipe(
      tap(() => this.loadLoans().subscribe())
    );
  }

  rejectLoan(id: number): Observable<Loan> {
    return this.http.patch<Loan>(`${environment.apiUrl}/loans/${id}/reject`, {}).pipe(
      tap(() => this.loadLoans().subscribe())
    );
  }

  getStatusLabel(status: string): string {
    const labels: Record<string, string> = {
      PENDIENTE: 'pendiente',
      APROBADO: 'aprobado',
      RECHAZADO: 'rechazado'
    };
    return labels[status] ?? status.toLowerCase();
  }
}
