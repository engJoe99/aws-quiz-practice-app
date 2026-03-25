import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { QuestionCardComponent } from '../components/question-card.component';
import { ScoreBarComponent } from '../components/score-bar.component';
import { QuestionDto, QuestionEvaluationResultDto } from '../core/models';
import { QuizService } from '../core/quiz.service';

@Component({
  selector: 'app-quiz-page',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatSnackBarModule, ScoreBarComponent, QuestionCardComponent],
  template: `
    <div class="page quiz-layout">
      <mat-card class="quiz-shell" *ngIf="questions.length > 0; else emptyState">
        <div class="quiz-header">
          <h2>Quiz</h2>
          <p class="quiz-subtitle">Answer each question and get instant feedback.</p>
        </div>

        <app-score-bar
          [displayScore]="displayScore"
          [answeredCount]="answeredCount"
          [progressPercent]="progressPercent"
          [animate]="scoreAnimating">
        </app-score-bar>

        <app-question-card
          [question]="currentQuestion"
          [position]="currentIndex + 1"
          [total]="questions.length"
          [selectedChoiceIds]="selectedByQuestion[currentQuestion.id] ?? []"
          [submitted]="isSubmitted(currentQuestion.id)"
          [isAnswered]="isSubmitted(currentQuestion.id)"
          [submitting]="isSubmitting(currentQuestion.id)"
          [result]="resultsByQuestion[currentQuestion.id] ?? null"
          (selectedChoiceIdsChange)="onSelectionChange(currentQuestion.id, $event)"
          (submitAnswer)="submitCurrentQuestion()"
          (next)="nextQuestion()">
        </app-question-card>
      </mat-card>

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
  protected selectedByQuestion: Record<number, number[]> = {};
  protected resultsByQuestion: Record<number, QuestionEvaluationResultDto> = {};
  protected submittingQuestionIds = new Set<number>();
  protected score = 0;
  protected displayScore = 0;
  protected scoreAnimating = false;

  get currentQuestion(): QuestionDto {
    return this.questions[this.currentIndex];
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
    if (this.currentIndex < this.questions.length - 1) {
      this.currentIndex += 1;
      setTimeout(() => {
        document.querySelector('.question-card')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }, 80);
    }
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
}

