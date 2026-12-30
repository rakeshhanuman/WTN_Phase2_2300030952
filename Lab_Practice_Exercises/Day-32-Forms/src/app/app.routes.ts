import { Routes } from '@angular/router';
import { Home } from './home';
import { StudentList } from './student-list';
import { StudentDetail } from './student-detail';
import { AddStudent } from './add-student';
import { ReactiveForm } from './reactive-form';

export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', component: Home },
  { path: 'students', component: StudentList },
  { path: 'students/:id', component: StudentDetail },
  { path: 'add-student', component: AddStudent },
  { path: 'reactive', component: ReactiveForm },
];
