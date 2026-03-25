import { Component, inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatToolbarModule } from '@angular/material/toolbar';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [NgIf, RouterLink, RouterLinkActive, MatToolbarModule, MatButtonModule, MatIconModule],
  template: `
    <mat-toolbar color="primary" class="app-toolbar">
      <span class="app-title" routerLink="/quiz">Quiz System</span>
      <span class="spacer"></span>

      <button class="nav-btn" mat-button routerLink="/quiz" routerLinkActive="nav-active" [routerLinkActiveOptions]="{ exact: true }">
        <span class="btn-inline">
          <span>Quiz</span>
        </span>
      </button>
      <button class="nav-btn" mat-button routerLink="/history" routerLinkActive="nav-active">
        <span class="btn-inline">
          <span>History</span>
        </span>
      </button>

      <button class="nav-btn" mat-button *ngIf="!auth.isAuthenticated()" routerLink="/login">
        <span class="btn-inline">
          <span>Login</span>
        </span>
      </button>
      <button class="nav-btn" mat-button *ngIf="!auth.isAuthenticated()" routerLink="/register">
        <span class="btn-inline">
          <span>Register</span>
        </span>
      </button>

      <button class="nav-btn logout-btn" mat-button color="warn" *ngIf="auth.isAuthenticated()" (click)="logout()">
        <span class="btn-inline">
          <mat-icon>logout</mat-icon>
          <span>Logout</span>
        </span>
      </button>
    </mat-toolbar>
  `
})
export class HeaderComponent {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  logout(): void {
    this.auth.logout();
    this.router.navigateByUrl('/login');
  }
}

