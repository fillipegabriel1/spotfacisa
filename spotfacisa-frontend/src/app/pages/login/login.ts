import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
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

  private readonly auth = inject(Auth);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly changeDetector = inject(ChangeDetectorRef);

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
      next: () => {
        this.carregando = false;
        this.changeDetector.markForCheck();
        void this.router.navigateByUrl(this.destinoAposLogin());
      },
      error: (error: { status?: number }) => {
        this.carregando = false;
        if (error.status === 404) {
          this.erro = 'Não encontramos uma conta com este e-mail. Crie uma conta para começar.';
        } else if (error.status === 401) {
          this.erro = 'A senha está incorreta. Confira e tente novamente.';
        } else if (error.status === 0) {
          this.erro = 'Não foi possível conectar ao Spotfacisa. Verifique se o servidor está ativo e tente novamente.';
        } else {
          this.erro = 'Não foi possível entrar agora. Confira os dados e tente novamente.';
        }
        this.changeDetector.markForCheck();
      },
    });

    if (this.criandoConta) {
      this.auth.register(this.email, this.password, this.displayName).subscribe({
        next: () => {
          this.mensagem = 'Conta criada. Entrando…';
          this.changeDetector.markForCheck();
          entrar();
        },
        error: (error) => {
          this.carregando = false;
          this.erro = error.status === 409
            ? 'Este e-mail já possui uma conta. Clique em “Já tenho uma conta” para entrar.'
            : error.status === 400
              ? 'Confira os campos. O nome e o e-mail são obrigatórios e a senha deve ter pelo menos 10 caracteres.'
              : 'Não foi possível criar sua conta agora. Tente novamente.';
          this.changeDetector.markForCheck();
        },
      });
      return;
    }
    entrar();
  }

  private destinoAposLogin(): string {
    const raw = this.route.snapshot.queryParamMap.get('returnUrl')?.trim() ?? '';
    if (!raw.startsWith('/') || raw.startsWith('//') || raw.includes('://')) {
      return '/sessoes';
    }
    return raw;
  }
}
