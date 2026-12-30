import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { StudentService, Student } from './student.service';

@Component({
  selector: 'app-detail',
  imports: [],
  template: `
    @if (student) {
      <h3>{{ student.studentName }}</h3>
      <p>{{ student.department }} | {{ student.email }} | {{ student.marks }}</p>
      <button (click)="remove()">Delete</button>
    } @else { <p>{{ message }}</p> }
  `,
})
export class StudentDetail {
  private service = inject(StudentService);
  private router = inject(Router);
  private id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
  student?: Student;
  message = 'Loading...';

  ngOnInit() {
    this.service.getStudentById(this.id).subscribe({
      next: (s) => (this.student = s),
      error: () => (this.message = 'Student not found'),
    });
  }
  remove() { this.service.deleteStudent(this.id).subscribe(() => this.router.navigateByUrl('/students')); }
}
