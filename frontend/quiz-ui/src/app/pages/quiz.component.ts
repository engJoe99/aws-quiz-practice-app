import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatRadioModule } from '@angular/material/radio';
import { QuestionDto } from '../core/models';
import { QuizService } from '../core/quiz.service';

@Component({
  selector: 'app-quiz',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatCardModule, MatButtonModule, MatRadioModule],
  template: `
    <div class="page">
      <mat-card>
        <h2>Quiz</h2>
        <p *ngIf="questions.length === 0">No questions available yet.</p>

        <form [formGroup]="form" (ngSubmit)="submit()" *ngIf="questions.length > 0">
          <mat-card style="margin-top: 16px;" *ngFor="let question of questions; let idx = index">
            <p><strong>Q{{ idx + 1 }}.</strong> {{ question.text }}</p>
            <mat-radio-group [formControlName]="question.id.toString()" class="full-width">
              <mat-radio-button style="display:block;margin:8px 0" *ngFor="let choice of question.choices" [value]="choice.id">
                {{ choice.text }}
              </mat-radio-button>
            </mat-radio-group>
          </mat-card>

          <div style="margin-top:16px">
            <button mat-flat-button color="primary" [disabled]="form.invalid || submitting || submitted">
              {{ submitting ? 'Submitting...' : submitted ? 'Already submitted' : 'Submit Quiz' }}
            </button>
          </div>
        </form>
      </mat-card>
    </div>
  `
})
export class QuizComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly quizService = inject(QuizService);
  private readonly router = inject(Router);

  protected questions: QuestionDto[] = [];
  protected submitting = false;
  protected submitted = false;

  protected form = this.fb.group({});

  ngOnInit(): void {
    this.quizService.getQuestions().subscribe({
      next: (questions) => {
        this.questions = questions;
        const controls: Record<string, ReturnType<FormBuilder['control']>> = {};
        for (const question of questions) {
          controls[question.id.toString()] = this.fb.control<number | null>(null, Validators.required);
        }
        this.form = this.fb.group(controls);
      },
      error: () => {
        this.questions = [];
      }
    });
  }

  submit(): void {
    if (this.form.invalid || this.submitting || this.submitted) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue() as Record<string, number>;
    const answers = Object.entries(raw).map(([questionId, selectedChoiceId]) => ({
      questionId: Number(questionId),
      selectedChoiceId: Number(selectedChoiceId)
    }));

    this.submitting = true;
    this.quizService.submit({ answers }).subscribe({
      next: () => {
        this.submitting = false;
        this.submitted = true;
        this.router.navigateByUrl('/result');
      },
      error: () => {
        this.submitting = false;
      }
    });
  }
}

