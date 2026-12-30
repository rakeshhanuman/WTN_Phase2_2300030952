import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-root',
  imports: [CommonModule, FormsModule],
  template: `
    <select [(ngModel)]="dept">
      <option value="">All</option><option>CSE</option><option>ECE</option>
    </select>

    <h3>New control flow</h3>
    @if (filtered.length === 0) { <p>No students</p> }
    <ul>
      @for (s of filtered; track s.id) {
        <li [ngClass]="{ pass: s.marks >= 40 }" [ngStyle]="{ color: s.marks >= 40 ? 'green' : 'red' }">
          {{ s.name | uppercase }} / {{ s.name | lowercase }} - joined {{ s.joined | date: 'mediumDate' }},
          fee {{ s.fee | currency: 'INR' }}, marks {{ s.marks | number: '1.1-2' }}
          @switch (s.dept) {
            @case ('CSE') { <b>Computer Science</b> }
            @case ('ECE') { <b>Electronics</b> }
            @default { <b>Other</b> }
          }
        </li>
      }
    </ul>

    <h3>Traditional directives</h3>
    <p *ngIf="filtered.length">Count: {{ filtered.length }}</p>
    <div *ngFor="let s of filtered" [ngSwitch]="s.dept">
      {{ s.name }}: <span *ngSwitchCase="'CSE'">CS</span><span *ngSwitchDefault>Non-CS</span>
    </div>
  `,
})
export class App {
  dept = '';
  students = [
    { id: 1, name: 'Asha', dept: 'CSE', marks: 82, fee: 45000, joined: new Date(2025, 6, 1) },
    { id: 2, name: 'Ravi', dept: 'ECE', marks: 35, fee: 42000, joined: new Date(2025, 6, 3) },
  ];
  get filtered() { return this.students.filter((s) => !this.dept || s.dept === this.dept); }
}
