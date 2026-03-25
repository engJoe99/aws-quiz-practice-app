import { Component, Input } from '@angular/core';
import { MatProgressBarModule } from '@angular/material/progress-bar';

@Component({
  selector: 'app-score-bar',
  standalone: true,
  imports: [MatProgressBarModule],
  template: `
    <div class="score-wrap" [class.score-updated]="animate">
      <p class="quiz-score">Live score: {{ displayScore }} / {{ answeredCount }}</p>
      <mat-progress-bar mode="determinate" [value]="progressPercent"></mat-progress-bar>
    </div>
  `
})
export class ScoreBarComponent {
  @Input({ required: true }) displayScore = 0;
  @Input({ required: true }) answeredCount = 0;
  @Input({ required: true }) progressPercent = 0;
  @Input() animate = false;
}

