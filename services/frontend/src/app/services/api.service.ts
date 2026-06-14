import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly TOKEN_KEY = 'auth_token';
  private readonly EXPIRY_KEY = 'auth_token_expires';
  base = 'http://localhost:8080';
  token: string | null = null;
  private expiry = 0;

  constructor(private http: HttpClient) {
    this.loadToken();
  }

  private loadToken(): void {
    const token = localStorage.getItem(this.TOKEN_KEY);
    const expiresAt = Number(localStorage.getItem(this.EXPIRY_KEY));

    if (!token || Number.isNaN(expiresAt) || Date.now() > expiresAt) {
      this.clearToken();
      return;
    }

    this.token = token;
    this.expiry = expiresAt;
  }

  private clearToken(): void {
    this.token = null;
    this.expiry = 0;
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.EXPIRY_KEY);
  }

  logout(): void {
    this.clearToken();
  }

  setToken(token: string, expiresInSeconds = 3600): void {
    this.token = token;
    const expiresAt = Date.now() + expiresInSeconds * 1000;
    this.expiry = expiresAt;
    localStorage.setItem(this.TOKEN_KEY, token);
    localStorage.setItem(this.EXPIRY_KEY, expiresAt.toString());
  }

  getToken(): string | null {
    this.loadToken();
    return this.token;
  }

  getTokenRemainingSeconds(): number | null {
    if (!this.getToken()) {
      return null;
    }

    const remaining = Math.floor((this.expiry - Date.now()) / 1000);
    return remaining > 0 ? remaining : null;
  }

  get isLoggedIn(): boolean {
    return !!this.getToken();
  }

  get<T>(path: string): Observable<T> {
    const options: { headers?: HttpHeaders } = {};
    const token = this.getToken();
    if (token) {
      options.headers = new HttpHeaders({ 'Authorization': `Bearer ${token}` });
    }
    return this.http.get<T>(`${this.base}${path}`, options);
  }

  post<T>(path: string, body: any): Observable<T> {
    const options: { headers?: HttpHeaders } = {};
    const token = this.getToken();
    if (token) {
      options.headers = new HttpHeaders({ 'Authorization': `Bearer ${token}` });
    }
    return this.http.post<T>(`${this.base}${path}`, body, options);
  }
}
