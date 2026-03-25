import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatRadioModule } from '@angular/material/radio';
import { QuestionDto, QuestionEvaluationResultDto } from '../core/models';
import { ResultFeedbackComponent } from './result-feedback.component';

@Component({
  selector: 'app-question-card',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatRadioModule,
    MatCheckboxModule,
    MatIconModule,
    MatProgressSpinnerModule,
    ResultFeedbackComponent
  ],
  template: `
    <mat-card class="question-card" *ngIf="question">
      <div class="question-header">
        <div class="question-progress">Question #{{ question.displayId || question.id }} ({{ position }} of {{ total }})</div>
        <div class="question-type">{{ question.multipleAnswers ? 'Multi select' : 'Single select' }}</div>
      </div>

      <h3 class="question-title question-text">{{ question.text }}</h3>

      <div *ngIf="!question.multipleAnswers">
        <mat-radio-group [value]="selectedChoiceIds[0] ?? null" (change)="onSingleChange($event.value)" [disabled]="answeredState || submitting">
          <mat-radio-button
            class="choice choice-item"
            *ngFor="let choice of question.choices"
            [value]="choice.id"
            [ngClass]="getChoiceClass(choice.id)">
            {{ choice.text }}
          </mat-radio-button>
        </mat-radio-group>
      </div>

      <div *ngIf="question.multipleAnswers" class="checkbox-list">
        <mat-checkbox
          class="choice choice-item"
          *ngFor="let choice of question.choices"
          [checked]="isSelected(choice.id)"
          [disabled]="answeredState || submitting"
          (change)="onToggle(choice.id, $event.checked)"
          [ngClass]="getChoiceClass(choice.id)">
          {{ choice.text }}
        </mat-checkbox>
      </div>

      <div class="actions question-actions">
        <button mat-stroked-button class="btn-secondary" (click)="previous.emit()" [disabled]="!canGoPrevious || submitting">
          <span class="btn-inline">
            <mat-icon>arrow_back</mat-icon>
            <span>Previous</span>
          </span>
        </button>

        <button class="submit-btn btn-submit" mat-raised-button color="primary" (click)="submitAnswer.emit()" [disabled]="answeredState || submitting || selectedChoiceIds.length === 0">
          <ng-container *ngIf="!submitting; else submittingTpl">
            <span class="btn-inline">
              <mat-icon>task_alt</mat-icon>
              <span>Submit Answer</span>
            </span>
          </ng-container>
          <ng-template #submittingTpl>
            <span class="btn-inline spinner-inline">
              <mat-progress-spinner diameter="20" mode="indeterminate"></mat-progress-spinner>
              <span>Submitting...</span>
            </span>
          </ng-template>
        </button>

        <button mat-raised-button color="accent" class="btn-next" (click)="next.emit()" [disabled]="!isAnswered || !canGoNext || submitting">
          <span class="btn-inline">
            <mat-icon>arrow_forward</mat-icon>
            <span>Next</span>
          </span>
        </button>
      </div>

      <app-result-feedback *ngIf="answeredState && result" [result]="result"></app-result-feedback>
    </mat-card>
  `
})
export class QuestionCardComponent {
  @Input({ required: true }) question!: QuestionDto;
  @Input({ required: true }) position!: number;
  @Input({ required: true }) total!: number;
  @Input() selectedChoiceIds: number[] = [];
  @Input() submitted = false;
  @Input() isAnswered = false;
  @Input() submitting = false;
  @Input() result: QuestionEvaluationResultDto | null = null;
  @Input() canGoPrevious = false;
  @Input() canGoNext = false;

  @Output() selectedChoiceIdsChange = new EventEmitter<number[]>();
  @Output() submitAnswer = new EventEmitter<void>();
  @Output() previous = new EventEmitter<void>();
  @Output() next = new EventEmitter<void>();

  onSingleChange(choiceId: number): void {
    this.selectedChoiceIdsChange.emit([choiceId]);
  }

  onToggle(choiceId: number, checked: boolean): void {
    const set = new Set(this.selectedChoiceIds);
    if (checked) {
      set.add(choiceId);
    } else {
      set.delete(choiceId);
    }
    this.selectedChoiceIdsChange.emit(Array.from(set));
  }

  isSelected(choiceId: number): boolean {
    return this.selectedChoiceIds.includes(choiceId);
  }

  get answeredState(): boolean {
    return this.submitted || this.isAnswered;
  }

  getChoiceClass(choiceId: number): string {
    if (!this.answeredState) {
      return this.isSelected(choiceId) ? 'choice-selected' : '';
    }

    if (!this.result) {
      return 'choice-selected';
    }

    if (this.result.correctAnswers.includes(choiceId)) {
      return 'choice-correct';
    }

    if (this.result.selectedAnswers.includes(choiceId)) {
      return 'choice-wrong';
    }

    return '';
  }
}

