import { Component, inject } from '@angular/core';
import { StudentService } from './student.service';

@Component({
  selector: 'app-student',
  imports: [],
  template: `
    <input #name placeholder="Name" /><input #dept placeholder="Department" />
    <button (click)="service.addStudent(name.value, dept.value)">Add</button>
    <ul>
      @for (s of service.getStudents(); track s.id) {
        <li>{{ s.id }}. {{ s.name }} - {{ s.dept }}
          <button (click)="service.updateStudent({ id: s.id, name: s.name + ' *', dept: s.dept })">Update</button>
          <button (click)="show(s.id)">View</button>
          <button (click)="service.deleteStudent(s.id)">Delete</button>
        </li>
      }
    </ul>
    <p>{{ viewed }}</p>
  `,
})
export class StudentComponent {
  service = inject(StudentService);
  viewed = '';
  show(id: number) { this.viewed = JSON.stringify(this.service.getStudentById(id)); }
}
