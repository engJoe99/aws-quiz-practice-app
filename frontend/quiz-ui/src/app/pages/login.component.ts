import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule
  ],
  template: `
    <div class="login-container">
      <div class="login-shell">
        <mat-card class="login-card">
          <div class="login-card-header">
            <mat-icon class="login-logo-icon">quiz</mat-icon>
            <h2 class="login-title">Welcome Back</h2>
            <p class="login-subtitle">Login to continue your quiz journey</p>
          </div>

          <form [formGroup]="form" (ngSubmit)="submit()">
            <mat-form-field class="full-width" appearance="outline">
              <mat-label>Username</mat-label>
              <mat-icon matPrefix>person</mat-icon>
              <input matInput formControlName="username" autocomplete="username" />
            </mat-form-field>

            <mat-form-field class="full-width" appearance="outline">
              <mat-label>Password</mat-label>
              <mat-icon matPrefix>lock</mat-icon>
              <input matInput type="password" formControlName="password" autocomplete="current-password" />
            </mat-form-field>

            <p class="login-error" *ngIf="error">
              <mat-icon class="login-error-icon">error_outline</mat-icon>
              {{ error }}
            </p>

            <button
              class="login-submit-btn"
              mat-raised-button
              color="primary"
              type="submit"
              [disabled]="form.invalid || loading">
              <span *ngIf="!loading" class="btn-content">
                <mat-icon>login</mat-icon>
                Login
              </span>
              <span *ngIf="loading" class="btn-content">
                <mat-progress-spinner diameter="20" mode="indeterminate"></mat-progress-spinner>
                Signing in...
              </span>
            </button>
          </form>

          <p class="login-footer">
            Don't have an account?
            <a routerLink="/register" class="login-footer-link">Create account</a>
          </p>
        </mat-card>
      </div>
    </div>
  `
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected loading = false;
  protected error = '';

  protected readonly form = this.fb.group({
    username: ['', [Validators.required]],
    password: ['', [Validators.required]]
  });

  submit(): void {
    if (this.form.invalid || this.loading) {
      return;
    }

    this.error = '';
    this.loading = true;
    const { username, password } = this.form.getRawValue();

    this.authService.login(username ?? '', password ?? '').subscribe({
      next: () => {
        this.loading = false;
        this.router.navigateByUrl('/quiz');
      },
      error: () => {
        this.loading = false;
        this.error = 'Login failed. Please check your credentials.';
      }
    });
  }
}

