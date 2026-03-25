import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { QuizService } from '../core/quiz.service';

@Component({
  selector: 'app-result',
  standalone: true,
  imports: [CommonModule, RouterLink, MatCardModule, MatButtonModule],
  template: `
    <div class="page" *ngIf="result; else empty">
      <mat-card>
        <h2>Quiz Result</h2>
        <p><strong>Score:</strong> {{ result.score }} / {{ result.totalQuestions }}</p>
        <p><strong>Percentage:</strong> {{ result.percentage }}%</p>
      </mat-card>

      <mat-card style="margin-top: 16px;" *ngFor="let item of result.details">
        <p><strong>{{ item.questionText }}</strong></p>
        <p [style.color]="item.correct ? '#2e7d32' : '#c62828'">
          Your answer: {{ item.selectedChoiceText }}
        </p>
        <p>Correct answer: {{ item.correctChoiceText }}</p>
      </mat-card>

      <div style="margin-top:16px" class="row">
        <a mat-flat-button color="primary" routerLink="/quiz">Try Again</a>
        <a mat-button routerLink="/history">View History</a>
      </div>
    </div>

    <ng-template #empty>
      <div class="page">
        <mat-card>
          <p>No result found. Complete a quiz first.</p>
          <a mat-button routerLink="/quiz">Go to Quiz</a>
        </mat-card>
      </div>
    </ng-template>
  `
})
export class ResultComponent {
  private readonly quizService = inject(QuizService);
  private readonly router = inject(Router);

  protected readonly result = this.quizService.readLastResult();

  constructor() {
    if (!this.result) {
      this.router.navigateByUrl('/quiz');
    }
  }
}

