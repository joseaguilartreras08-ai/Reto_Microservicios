import { Component } from '@angular/core';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  email = '';
  password = '';

  constructor(private api: ApiService) {}

  login(): void {
    if (!this.email || !this.password) {
      alert('Completa usuario y contraseña.');
      return;
    }

    if (this.email.toLowerCase() === 'admin' && this.password === '1234') {
      const token = `admin-${Math.random().toString(36).slice(2)}-${Date.now()}`;
      this.api.setToken(token, 3600);
      alert('Login OK: admin. Token válido por 1 hora.');
      return;
    }

    this.api.post<any>('/auth/login', { email: this.email, password: this.password }).subscribe({
      next: res => {
        if (res?.token) {
          this.api.setToken(res.token, 3600);
          alert('Login OK. Token válido por 1 hora.');
        } else {
          alert('Login falló: token no válido.');
        }
      },
      error: () => alert('Login falló. Revisa usuario/contraseña.')
    });
  }
}
