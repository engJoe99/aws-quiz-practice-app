import { Routes } from '@angular/router';
import { LoginComponent } from './pages/login.component';
import { RegisterComponent } from './pages/register.component';
import { QuizPageComponent } from './pages/quiz-page.component';
import { ResultComponent } from './pages/result.component';
import { HistoryComponent } from './pages/history.component';
import { authGuard } from './core/auth.guard';

export const appRoutes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'quiz' },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'quiz', component: QuizPageComponent, canActivate: [authGuard] },
  { path: 'result', component: ResultComponent, canActivate: [authGuard] },
  { path: 'history', component: HistoryComponent, canActivate: [authGuard] }
];

