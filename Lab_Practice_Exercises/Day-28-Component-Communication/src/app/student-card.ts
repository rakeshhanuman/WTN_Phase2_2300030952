import { Component, Input, Output, EventEmitter } from '@angular/core';
import { Student } from './student.model';

@Component({
  selector: 'app-student-card',
  imports: [],
  template: `
    <div style="border:1px solid #ccc;padding:8px;margin:8px;max-width:250px">
      <b>{{ student.name }}</b> - {{ student.dept }}
      <button (click)="selected.emit(student)">Select</button>
    </div>
  `,
})
export class StudentCard {
  @Input({ required: true }) student!: Student;
  @Output() selected = new EventEmitter<Student>();
}
