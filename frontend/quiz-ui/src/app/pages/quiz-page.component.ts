import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { QuestionCardComponent } from '../components/question-card.component';
import { ScoreBarComponent } from '../components/score-bar.component';
import { QuestionDto, QuestionEvaluationResultDto } from '../core/models';
import { QuizService } from '../core/quiz.service';

@Component({
  selector: 'app-quiz-page',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatButtonModule,
    MatSnackBarModule,
    ScoreBarComponent,
    QuestionCardComponent
  ],
  template: `
    <div class="page quiz-layout">
      <div class="quiz-container" *ngIf="questions.length > 0; else emptyState">
        <div class="quiz-header">
          <h2>Quiz</h2>
          <p class="quiz-subtitle">Answer each question and get instant feedback.</p>
        </div>

        <app-score-bar
          [currentPosition]="currentIndex + 1"
          [totalQuestions]="questions.length"
          [displayScore]="displayScore"
          [answeredCount]="answeredCount"
          [progressPercent]="progressPercent"
          [animate]="scoreAnimating">
        </app-score-bar>

        <div class="jump-wrapper">
          <div class="jump-box jump-container">
            <span class="icon">
              <mat-icon>search</mat-icon>
            </span>
            <input
              type="number"
              [(ngModel)]="jumpId"
              placeholder="Go to question #"
              min="1"
              (ngModelChange)="onJumpInputChange()"
              (keyup.enter)="goToQuestion()"
            />
            <button class="jump-go" type="button" (click)="goToQuestion()" [disabled]="switchingQuestion">Go</button>
          </div>
          <p class="jump-error" *ngIf="jumpErrorMessage">{{ jumpErrorMessage }}</p>
        </div>

        <mat-card class="quiz-shell quiz-card question-container" [attr.data-question-id]="currentQuestion.id">
          <div class="switching-overlay" *ngIf="switchingQuestion">
            <mat-progress-spinner diameter="32" mode="indeterminate"></mat-progress-spinner>
          </div>

          <app-question-card
            [question]="currentQuestion"
            [position]="currentIndex + 1"
            [total]="questions.length"
            [selectedChoiceIds]="selectedByQuestion[currentQuestion.id] ?? []"
            [submitted]="isSubmitted(currentQuestion.id)"
            [isAnswered]="isSubmitted(currentQuestion.id)"
            [submitting]="isSubmitting(currentQuestion.id)"
            [result]="resultsByQuestion[currentQuestion.id] ?? null"
            [canGoPrevious]="canGoPrevious"
            [canGoNext]="canGoNext"
            (selectedChoiceIdsChange)="onSelectionChange(currentQuestion.id, $event)"
            (previous)="previousQuestion()"
            (submitAnswer)="submitCurrentQuestion()"
            (next)="nextQuestion()">
          </app-question-card>
        </mat-card>
      </div>

      <ng-template #emptyState>
        <mat-card>
          <h3>No questions available</h3>
          <p>Import questions first, then reload this page.</p>
        </mat-card>
      </ng-template>
    </div>
  `
})
export class QuizPageComponent implements OnInit {
  private readonly quizService = inject(QuizService);
  private readonly snackBar = inject(MatSnackBar);

  protected questions: QuestionDto[] = [];
  protected currentIndex = 0;
  protected currentQuestionId: number | null = null;
  protected currentQuestionData: QuestionDto | null = null;
  protected jumpId: number | null = null;
  protected jumpErrorMessage: string | null = null;
  protected selectedByQuestion: Record<number, number[]> = {};
  protected resultsByQuestion: Record<number, QuestionEvaluationResultDto> = {};
  protected submittingQuestionIds = new Set<number>();
  protected score = 0;
  protected displayScore = 0;
  protected scoreAnimating = false;
  protected switchingQuestion = false;

  get currentQuestion(): QuestionDto {
    return this.currentQuestionData as QuestionDto;
  }

  get canGoPrevious(): boolean {
    return this.currentIndex > 0;
  }

  get canGoNext(): boolean {
    return this.currentIndex < this.questions.length - 1;
  }

  get answeredCount(): number {
    return Object.keys(this.resultsByQuestion).length;
  }

  get progressPercent(): number {
    if (this.questions.length === 0) {
      return 0;
    }
    return Math.round((this.answeredCount / this.questions.length) * 100);
  }

  ngOnInit(): void {
    this.quizService.getQuestions().subscribe({
      next: (questions) => {
        this.questions = questions;
        if (questions.length > 0) {
          this.currentQuestionData = questions[0];
          this.currentQuestionId = questions[0].id;
          this.currentIndex = 0;
        }
        this.displayScore = this.score;
      },
      error: () => {
        this.questions = [];
      }
    });
  }

  onSelectionChange(questionId: number, selectedChoiceIds: number[]): void {
    this.selectedByQuestion[questionId] = selectedChoiceIds;
  }

  submitCurrentQuestion(): void {
    const question = this.currentQuestion;
    const selectedChoiceIds = this.selectedByQuestion[question.id] ?? [];

    if (selectedChoiceIds.length === 0) {
      this.snackBar.open('Please select at least one answer first.', 'Close', { duration: 2200 });
      return;
    }

    if (this.isSubmitted(question.id) || this.isSubmitting(question.id)) {
      return;
    }

    this.submittingQuestionIds.add(question.id);
    this.quizService.submitAnswer(question.id, selectedChoiceIds).subscribe({
      next: (result) => {
        this.submittingQuestionIds.delete(question.id);
        this.resultsByQuestion[question.id] = result;
        this.snackBar.open(result.correct ? 'Correct answer!' : 'Wrong answer!', 'Close', { duration: 2200 });
        if (result.correct) {
          this.score += 1;
          this.animateScore(this.displayScore, this.score);
          this.scoreAnimating = true;
          setTimeout(() => {
            this.scoreAnimating = false;
          }, 350);
        }
      },
      error: () => {
        this.submittingQuestionIds.delete(question.id);
        this.snackBar.open('Could not submit answer. Please try again.', 'Close', { duration: 2600 });
      }
    });
  }

  nextQuestion(): void {
    if (!this.currentQuestionId || !this.canGoNext) {
      return;
    }

    this.switchingQuestion = true;
    this.quizService.getNextQuestion(this.currentQuestionId).subscribe({
      next: (question) => {
        this.setCurrentQuestion(question);
        this.switchingQuestion = false;
        this.scrollQuestionIntoView();
      },
      error: () => {
        this.switchingQuestion = false;
        this.snackBar.open('No next question available.', 'Close', { duration: 2000 });
      }
    });
  }

  previousQuestion(): void {
    if (!this.currentQuestionId || !this.canGoPrevious) {
      return;
    }

    this.switchingQuestion = true;
    this.quizService.getPreviousQuestion(this.currentQuestionId).subscribe({
      next: (question) => {
        this.setCurrentQuestion(question);
        this.switchingQuestion = false;
        this.scrollQuestionIntoView();
      },
      error: () => {
        this.switchingQuestion = false;
        this.snackBar.open('No previous question available.', 'Close', { duration: 2000 });
      }
    });
  }

  goToQuestion(): void {
    this.jumpErrorMessage = null;
    if (!this.isValidJumpId(this.jumpId)) {
      this.jumpErrorMessage = 'Enter a valid positive question ID.';
      return;
    }

    this.switchingQuestion = true;
    this.quizService.getByDisplayId(this.jumpId).subscribe({
      next: (question) => {
        this.setCurrentQuestion(question);
        this.jumpErrorMessage = null;
        this.switchingQuestion = false;
        this.scrollQuestionIntoView();
      },
      error: () => {
        this.switchingQuestion = false;
        this.jumpErrorMessage = 'Question ID not found.';
        this.snackBar.open('Question not found.', 'OK', { duration: 2000 });
      }
    });
  }

  onJumpInputChange(): void {
    this.jumpErrorMessage = null;
  }

  isSubmitted(questionId: number): boolean {
    return !!this.resultsByQuestion[questionId];
  }

  isSubmitting(questionId: number): boolean {
    return this.submittingQuestionIds.has(questionId);
  }

  private animateScore(from: number, to: number): void {
    if (from >= to) {
      this.displayScore = to;
      return;
    }

    const steps = Math.max(1, (to - from) * 6);
    const duration = 300;
    let currentStep = 0;

    const timer = setInterval(() => {
      currentStep += 1;
      const value = from + ((to - from) * currentStep) / steps;
      this.displayScore = Math.round(value);

      if (currentStep >= steps) {
        clearInterval(timer);
        this.displayScore = to;
      }
    }, duration / steps);
  }

  private setCurrentQuestion(question: QuestionDto): void {
    this.currentQuestionData = question;
    this.currentQuestionId = question.id;
    const idx = this.questions.findIndex((q) => q.id === question.id);
    if (idx >= 0) {
      this.currentIndex = idx;
    }
  }

  private scrollQuestionIntoView(): void {
    setTimeout(() => {
      document.querySelector('.question-card')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }, 80);
  }

  private isValidJumpId(value: number | null): value is number {
    return typeof value === 'number' && Number.isInteger(value) && value > 0;
  }
}

