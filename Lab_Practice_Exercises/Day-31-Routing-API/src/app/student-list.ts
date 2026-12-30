import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { StudentService, Student } from './student.service';

@Component({
  selector: 'app-list',
  imports: [RouterLink],
  template: `
    @if (loading) { <p>Loading...</p> }
    @if (error) { <p style="color:red">{{ error }}</p> }
    <ul>
      @for (s of students; track s.studentId) {
        <li><a [routerLink]="['/students', s.studentId]">{{ s.studentName }}</a> - {{ s.department }}</li>
      }
    </ul>
  `,
})
export class StudentList {
  private service = inject(StudentService);
  students: Student[] = [];
  loading = true;
  error = '';

  ngOnInit() {
    this.service.getStudents().subscribe({
      next: (data) => { this.students = data; this.loading = false; },
      error: () => { this.error = 'Could not load students. Is the backend running?'; this.loading = false; },
    });
  }
}
