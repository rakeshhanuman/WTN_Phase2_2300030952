import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { StudentService, Student } from './student.service';

@Component({
  selector: 'app-reactive',
  imports: [ReactiveFormsModule],
  template: `
    <form [formGroup]="form" (ngSubmit)="save()">
      @for (field of fields; track field) {
        <div>
          <input [formControlName]="field" [placeholder]="field" [type]="field === 'marks' ? 'number' : 'text'" />
          @if (form.get(field)!.invalid && form.get(field)!.touched) {
            <span style="color:red">{{ field }}: {{ errorText(field) }}</span>
          }
        </div>
      }
      <button>Submit</button>
    </form>
    <p>{{ message }}</p>
  `,
})
export class ReactiveForm {
  private service = inject(StudentService);
  fields = ['studentName', 'department', 'email', 'marks'];
  message = '';
  form = inject(FormBuilder).nonNullable.group({
    studentName: ['', [Validators.required, Validators.minLength(3)]],
    department: ['', [Validators.required, Validators.pattern(/^[A-Z]{2,5}$/)]],
    email: ['', [Validators.required, Validators.email]],
    marks: [0, [Validators.required, Validators.min(0), Validators.max(100)]],
  });

  errorText(field: string) { return Object.keys(this.form.get(field)!.errors ?? {}).join(', '); }

  save() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.service.addStudent(this.form.getRawValue()).subscribe({
      next: () => { this.message = 'Saved'; this.form.reset(); },
      error: () => (this.message = 'Save failed'),
    });
  }
}
