import { Component } from '@angular/core';
import { StudentCard } from './student-card';
import { Student } from './student.model';

@Component({
  selector: 'app-parent',
  imports: [StudentCard],
  template: `
    <h2>Selected: {{ current?.name ?? 'none' }}</h2>
    @for (s of students; track s.id) {
      <app-student-card [student]="s" (selected)="current = $event" />
    }
  `,
})
export class Parent {
  students: Student[] = [{ id: 1, name: 'Asha', dept: 'CSE' }, { id: 2, name: 'Ravi', dept: 'ECE' }];
  current?: Student;
}
