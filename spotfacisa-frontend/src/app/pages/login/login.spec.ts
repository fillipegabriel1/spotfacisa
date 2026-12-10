import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { throwError } from 'rxjs';
import { Auth } from '../../services/auth';
import { Login } from './login';

describe('Login', () => {
  let fixture: ComponentFixture<Login>;
  let auth: { login: ReturnType<typeof vi.fn>; register: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    auth = {
      login: vi.fn(() => throwError(() => ({ status: 401 }))),
      register: vi.fn(() => throwError(() => ({ status: 409 }))),
    };
    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [provideRouter([]), { provide: Auth, useValue: auth }],
    }).compileComponents();

    fixture = TestBed.createComponent(Login);
    fixture.detectChanges();
  });

  it('identifies a wrong password and re-enables login', () => {
    fixture.componentInstance.email = 'ana@example.org';
    fixture.componentInstance.password = 'senha-errada';

    fixture.componentInstance.enviar();
    fixture.detectChanges();

    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('[role="alert"]')?.textContent).toContain('A senha está incorreta');
    expect(page.querySelector('button[type="submit"]')?.textContent).toContain('Entrar');
    expect(page.querySelector('button[type="submit"]')?.textContent).not.toContain('Aguarde');
    expect(fixture.componentInstance.carregando).toBe(false);
  });

  it('asks the user to create an account when the email is not registered', () => {
    auth.login.mockReturnValue(throwError(() => ({ status: 404 })));
    fixture.componentInstance.email = 'nova@example.org';
    fixture.componentInstance.password = 'senha-qualquer';

    fixture.componentInstance.enviar();
    fixture.detectChanges();

    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('[role="alert"]')?.textContent).toContain('Não encontramos uma conta');
    expect(page.querySelector('[role="alert"]')?.textContent).toContain('Crie uma conta');
    expect(page.querySelector('.text-button')?.textContent).toContain('Criar uma conta');
  });

  it('explains that the account already exists when registration returns a conflict', () => {
    fixture.componentInstance.criandoConta = true;
    fixture.componentInstance.email = 'ana@example.org';
    fixture.componentInstance.password = 'senha-segura-123';
    fixture.componentInstance.displayName = 'Ana';

    fixture.componentInstance.enviar();
    fixture.detectChanges();

    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('[role="alert"]')?.textContent).toContain('já possui uma conta');
    expect(page.querySelector('[role="alert"]')?.textContent).toContain('Já tenho uma conta');
    expect(fixture.componentInstance.carregando).toBe(false);
  });
});
