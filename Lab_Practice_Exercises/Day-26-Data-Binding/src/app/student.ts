import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-student',
  imports: [FormsModule],
  template: `
    <h2>{{ name }} ({{ department }})</h2>
    <img [src]="photo" [alt]="name" width="80" />
    <button [disabled]="!name" (click)="addMark()">Add 1 mark</button>
    <p>Marks: {{ marks }}</p>
    <input [(ngModel)]="name" placeholder="Name" />
  `,
})
export class StudentComponent {
  name = 'Asha';
  department = 'CSE';
  marks = 80;
  photo = 'favicon.ico';
  addMark() { this.marks++; }
}
