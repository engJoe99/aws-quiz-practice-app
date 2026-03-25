import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatListModule } from '@angular/material/list';
import { QuizHistoryItemDto } from '../core/models';
import { QuizService } from '../core/quiz.service';

@Component({
  selector: 'app-history',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatListModule],
  template: `
    <div class="page">
      <mat-card>
        <h2>Attempt History</h2>

        <mat-list *ngIf="history.length > 0; else noData">
          <mat-list-item *ngFor="let item of history">
            <div>
              Attempt #{{ item.attemptId }}
              | Score: {{ item.score }}/{{ item.totalQuestions }}
              | {{ item.percentage }}%
              | {{ item.submittedAt | date:'medium' }}
            </div>
          </mat-list-item>
        </mat-list>

        <ng-template #noData>
          <p>No attempts yet.</p>
        </ng-template>
      </mat-card>
    </div>
  `
})
export class HistoryComponent implements OnInit {
  private readonly quizService = inject(QuizService);

  protected history: QuizHistoryItemDto[] = [];

  ngOnInit(): void {
    this.quizService.history().subscribe({
      next: (items) => (this.history = items),
      error: () => (this.history = [])
    });
  }
}

