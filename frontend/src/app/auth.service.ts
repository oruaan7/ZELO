import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface UsuarioAutenticado {
  id: number;
  username: string;
  role: string;
}

interface LoginResponse {
  token: string;
  tipo: string;
  expiresIn: number;
  usuario: UsuarioAutenticado;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly tokenKey = 'portaria_access_token';

  get token(): string | null {
    return sessionStorage.getItem(this.tokenKey);
  }

  get possuiToken(): boolean {
    return !!this.token;
  }

  login(username: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>('/api/auth/login', { username, password }).pipe(
      tap(response => sessionStorage.setItem(this.tokenKey, response.token))
    );
  }

  usuarioAtual(): Observable<UsuarioAutenticado> {
    return this.http.get<UsuarioAutenticado>('/api/auth/me');
  }

  logout(): void {
    sessionStorage.removeItem(this.tokenKey);
  }
}
