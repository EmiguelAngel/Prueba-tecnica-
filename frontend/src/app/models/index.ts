export type Role = 'USER' | 'ADMIN';

export type LoanStatus = 'PENDIENTE' | 'APROBADO' | 'RECHAZADO';

export interface AuthResponse {
  token: string;
  email: string;
  fullName: string;
  role: Role;
}

export interface Loan {
  id: number;
  amount: number;
  termMonths: number;
  status: LoanStatus;
  userId: number;
  userEmail: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateLoanRequest {
  amount: number;
  termMonths: number;
}

export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: { field: string; message: string }[];
}

export interface AuthUser {
  token: string;
  email: string;
  fullName: string;
  role: Role;
}
