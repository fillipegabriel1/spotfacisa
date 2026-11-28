import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Auth } from '../../services/auth';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  email = '';
  password = '';
  displayName = '';
  criandoConta = false;
  erro = '';
  mensagem = '';
  carregando = false;

  constructor(private auth: Auth, private router: Router) {}

  alternarModo(): void {
    this.criandoConta = !this.criandoConta;
    this.erro = '';
    this.mensagem = '';
  }

  enviar(): void {
    this.erro = '';
    this.mensagem = '';
    this.carregando = true;
    const entrar = () => this.auth.login(this.email, this.password).subscribe({
      next: () => { this.carregando = false; void this.router.navigateByUrl('/sessoes'); },
      error: () => { this.carregando = false; this.erro = 'Não foi possível entrar. Confira seus dados e tente novamente.'; },
    });

    if (this.criandoConta) {
      this.auth.register(this.email, this.password, this.displayName).subscribe({
        next: () => { this.mensagem = 'Conta criada. Entrando…'; entrar(); },
        error: (error) => {
          this.carregando = false;
          this.erro = error.status === 409 ? 'Este e-mail já possui uma conta.' : 'Não foi possível criar sua conta. Confira os campos.';
        },
      });
      return;
    }
    entrar();
  }
}
