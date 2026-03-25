export interface AuthResponse {
  token: string;
  tokenType: string;
  username: string;
  role: string;
}

export interface ChoiceDto {
  id: number;
  text: string;
}

export interface QuestionDto {
  id: number;
  displayId: number;
  text: string;
  choices: ChoiceDto[];
  multipleAnswers: boolean;
}

export interface QuestionEvaluationResultDto {
  correct: boolean;
  correctAnswers: number[];
  selectedAnswers: number[];
  explanation: string | null;
}

export interface AnswerSubmissionDto {
  questionId: number;
  selectedChoiceId: number;
}

export interface QuestionResultDto {
  questionId: number;
  questionText: string;
  selectedChoiceId: number;
  selectedChoiceText: string;
  correctChoiceId: number;
  correctChoiceText: string;
  correct: boolean;
}

export interface QuizResultDto {
  attemptId: number;
  score: number;
  totalQuestions: number;
  percentage: number;
  submittedAt: string;
  details: QuestionResultDto[];
}

export interface QuizHistoryItemDto {
  attemptId: number;
  score: number;
  totalQuestions: number;
  percentage: number;
  submittedAt: string;
}

