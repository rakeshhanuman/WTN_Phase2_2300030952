import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { StudentService, Student } from './student.service';

@Component({
  selector: 'app-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>{{ data ? 'Edit' : 'Add' }} student</h2>
    <form [formGroup]="form" (ngSubmit)="ref.close(form.getRawValue())">
      <mat-dialog-content>
        @for (f of fields; track f) {
          <mat-form-field style="display:block">
            <mat-label>{{ f }}</mat-label>
            <input matInput [formControlName]="f" [type]="f === 'marks' ? 'number' : 'text'" />
          </mat-form-field>
        }
      </mat-dialog-content>
      <mat-dialog-actions>
        <button mat-button type="button" mat-dialog-close>Cancel</button>
        <button mat-flat-button [disabled]="form.invalid">Save</button>
      </mat-dialog-actions>
    </form>
  `,
})
export class StudentDialog {
  data = inject<Student | null>(MAT_DIALOG_DATA);
  ref = inject(MatDialogRef<StudentDialog>);
  fields = ['studentName', 'department', 'email', 'marks'];
  form = inject(FormBuilder).nonNullable.group({
    studentName: [this.data?.studentName ?? '', Validators.required],
    department: [this.data?.department ?? '', Validators.required],
    email: [this.data?.email ?? '', [Validators.required, Validators.email]],
    marks: [this.data?.marks ?? 0, [Validators.min(0), Validators.max(100)]],
  });
}
