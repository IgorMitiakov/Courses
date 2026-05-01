import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-auth-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <section class="auth-layout">
      <article class="frame-card auth-overview">
        <p class="section-label">Авторизация</p>
        <h1>Вход и регистрация в одном окне.</h1>
        <p>
          Войдите в свой аккаунт, чтобы открыть личный кабинет, записываться на курсы
          и продолжать обучение в удобном темпе. Если аккаунта ещё нет, его можно создать за минуту.
        </p>
      </article>

      <article class="frame-card auth-form-card">
        <div class="segmented-switch">
          <button type="button" [class.active]="mode === 'login'" (click)="switchMode('login')">Вход</button>
          <button type="button" [class.active]="mode === 'register'" (click)="switchMode('register')">Регистрация</button>
        </div>

        <h2>{{ mode === 'login' ? 'Добро пожаловать' : 'Создание аккаунта' }}</h2>

        @if (errorMessage) {
          <div class="error-banner">{{ errorMessage }}</div>
        }

        @if (mode === 'login') {
          <form class="form-grid" [formGroup]="loginForm" (ngSubmit)="submitLogin()">
            <label>
              <span>Email</span>
              <input type="email" formControlName="email" placeholder="Введите email" />
            </label>

            <label>
              <span>Пароль</span>
              <input type="password" formControlName="password" placeholder="Введите пароль" />
            </label>

            <button class="primary-button full-width" type="submit" [disabled]="loading || loginForm.invalid">
              {{ loading ? 'Входим...' : 'Войти' }}
            </button>
          </form>
        } @else {
          <form class="form-grid" [formGroup]="registerForm" (ngSubmit)="submitRegister()">
            <label>
              <span>ФИО</span>
              <input type="text" formControlName="fullName" placeholder="Иван Иванов" />
            </label>

            <label>
              <span>Email</span>
              <input type="email" formControlName="email" placeholder="teacher@example.com" />
            </label>

            <label>
              <span>Пароль</span>
              <input type="password" formControlName="password" placeholder="Минимум 8 символов" />
            </label>

            <label>
              <span>Роль</span>
              <select formControlName="role">
                <option value="STUDENT">Студент</option>
                <option value="INSTRUCTOR">Преподаватель</option>
              </select>
            </label>

            <button class="primary-button full-width" type="submit" [disabled]="loading || registerForm.invalid">
              {{ loading ? 'Создаём аккаунт...' : 'Зарегистрироваться' }}
            </button>
          </form>
        }

        <a class="inline-link" routerLink="/courses">Перейти к каталогу</a>
      </article>
    </section>
  `,
})
export class AuthPageComponent {
  private readonly formBuilder = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected mode: 'login' | 'register' = 'login';
  protected loading = false;
  protected errorMessage = '';

  protected readonly loginForm = this.formBuilder.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
  });

  protected readonly registerForm = this.formBuilder.nonNullable.group({
    fullName: ['', [Validators.required, Validators.maxLength(120)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
    role: ['STUDENT' as 'STUDENT' | 'INSTRUCTOR', [Validators.required]],
  });

  protected switchMode(mode: 'login' | 'register'): void {
    this.mode = mode;
    this.errorMessage = '';
  }

  protected submitLogin(): void {
    if (this.loginForm.invalid) {
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    this.authService.login(this.loginForm.getRawValue()).subscribe({
      next: () => {
        this.loading = false;
        this.router.navigateByUrl(this.authService.isAdmin() ? '/admin' : '/profile');
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error.error?.message ?? 'Не удалось выполнить вход.';
      },
    });
  }

  protected submitRegister(): void {
    if (this.registerForm.invalid) {
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    this.authService.register(this.registerForm.getRawValue()).subscribe({
      next: () => {
        this.loading = false;
        this.router.navigateByUrl('/profile');
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error.error?.message ?? 'Не удалось создать аккаунт.';
      },
    });
  }
}
