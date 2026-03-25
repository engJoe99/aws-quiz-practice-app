import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { QuestionDto, QuestionEvaluationResultDto, QuizHistoryItemDto, QuizResultDto } from './models';

@Injectable({ providedIn: 'root' })
export class QuizService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api';

  getQuestions(): Observable<QuestionDto[]> {
    return this.http.get<QuestionDto[]>(`${this.baseUrl}/questions`);
  }

  submitAnswer(questionId: number, selectedChoiceIds: number[]): Observable<QuestionEvaluationResultDto> {
    return this.http.post<QuestionEvaluationResultDto>(`${this.baseUrl}/questions/${questionId}/submit`, {
      selectedChoiceIds
    });
  }

  submit(payload: { answers: { questionId: number; selectedChoiceId: number }[] }): Observable<QuizResultDto> {
    return this.http.post<QuizResultDto>(`${this.baseUrl}/quiz/submit`, payload).pipe(
      tap((result) => localStorage.setItem('lastResult', JSON.stringify(result)))
    );
  }

  history(): Observable<QuizHistoryItemDto[]> {
    return this.http.get<QuizHistoryItemDto[]>(`${this.baseUrl}/quiz/history`);
  }

  readLastResult(): QuizResultDto | null {
    const raw = localStorage.getItem('lastResult');
    return raw ? (JSON.parse(raw) as QuizResultDto) : null;
  }
}

