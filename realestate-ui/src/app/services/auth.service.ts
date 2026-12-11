import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs';
import { LoginRequest, LoginResponse } from '../models/auth';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private http = inject(HttpClient);

  private currentUser = signal<LoginResponse | null>(null);

  user = this.currentUser.asReadonly();

  login(request: LoginRequest) {
    return this.http.post<LoginResponse>(
      '/api/auth/login',
      request
    ).pipe(
      tap(response => {
        this.currentUser.set(response);
      })
    );
  }

  getToken(): string | null {
    return this.currentUser()?.token ?? null;
  }

  logout(): void {
    this.currentUser.set(null);
  }

  isLoggedIn(): boolean {
    return this.currentUser() !== null;
  }

  isBuyer(): boolean {
    return this.currentUser()?.role === 'BUYER';
  }

  isAgent(): boolean {
    return this.currentUser()?.role === 'AGENT';
  }
}