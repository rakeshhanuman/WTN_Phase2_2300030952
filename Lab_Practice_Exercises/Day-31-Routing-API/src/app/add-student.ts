import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { StudentService, Student } from './student.service';

@Component({
  selector: 'app-add',
  imports: [FormsModule],
  template: `
    <form #f="ngForm" (ngSubmit)="save(f.value)">
      <input name="studentName" ngModel required placeholder="Name" />
      <input name="department" ngModel required placeholder="Department" />
      <input name="email" type="email" ngModel required email placeholder="Email" />
      <input name="marks" type="number" ngModel required placeholder="Marks" />
      <button [disabled]="f.invalid">Save</button>
    </form>
    <p>{{ error }}</p>
  `,
})
export class AddStudent {
  private service = inject(StudentService);
  private router = inject(Router);
  error = '';
  save(value: Student) {
    this.service.addStudent(value).subscribe({
      next: () => this.router.navigateByUrl('/students'),
      error: () => (this.error = 'Save failed'),
    });
  }
}
