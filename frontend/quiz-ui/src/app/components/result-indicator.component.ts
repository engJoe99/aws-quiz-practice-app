import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { QuestionEvaluationResultDto } from '../core/models';

@Component({
  selector: 'app-result-indicator',
  standalone: true,
  imports: [CommonModule, MatIconModule],
  template: `
    <div class="result" *ngIf="result" [class.correct]="result.correct" [class.wrong]="!result.correct">
      <mat-icon>{{ result.correct ? 'check_circle' : 'cancel' }}</mat-icon>
      <span>{{ result.correct ? 'Correct answer' : 'Wrong answer' }}</span>
    </div>
  `
})
export class ResultIndicatorComponent {
  @Input({ required: true }) result!: QuestionEvaluationResultDto;
}

