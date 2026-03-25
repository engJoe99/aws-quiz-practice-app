import { Component, Input } from '@angular/core';
import { MatProgressBarModule } from '@angular/material/progress-bar';

@Component({
  selector: 'app-score-bar',
  standalone: true,
  imports: [MatProgressBarModule],
  template: `
    <div class="top-bar score-wrap" [class.score-updated]="animate">
      <div class="progress-section">
        <span class="progress-label">Question {{ currentPosition }} of {{ totalQuestions }}</span>
        <mat-progress-bar mode="determinate" [value]="progressPercent"></mat-progress-bar>
      </div>

      <div class="score-section score-card">
        <span class="quiz-score-label">Score</span>
        <h2 class="quiz-score">{{ displayScore }}</h2>
        <small class="score-meta">Answered {{ answeredCount }} / {{ totalQuestions }}</small>
      </div>
    </div>
  `
})
export class ScoreBarComponent {
  @Input({ required: true }) currentPosition = 1;
  @Input({ required: true }) totalQuestions = 0;
  @Input({ required: true }) displayScore = 0;
  @Input({ required: true }) answeredCount = 0;
  @Input({ required: true }) progressPercent = 0;
  @Input() animate = false;
}

