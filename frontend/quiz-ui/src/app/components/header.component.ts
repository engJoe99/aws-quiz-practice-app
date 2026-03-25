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
    <header class="app-header app-toolbar">
      <div class="app-brand" routerLink="/quiz">
        <mat-icon>school</mat-icon>
        <span class="app-title">Quiz System</span>
      </div>

      <nav class="app-nav">
        <button class="nav-btn" mat-button routerLink="/quiz" routerLinkActive="nav-active" [routerLinkActiveOptions]="{ exact: true }">Quiz</button>
        <button class="nav-btn" mat-button routerLink="/history" routerLinkActive="nav-active">History</button>

        <button class="nav-btn" mat-button *ngIf="!auth.isAuthenticated()" routerLink="/login">Login</button>
        <button class="nav-btn" mat-button *ngIf="!auth.isAuthenticated()" routerLink="/register">Register</button>

        <button class="nav-btn logout-btn" mat-button color="warn" *ngIf="auth.isAuthenticated()" (click)="logout()">
          <span class="btn-inline">
            <mat-icon>logout</mat-icon>
            <span>Logout</span>
          </span>
        </button>
      </nav>
    </header>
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

