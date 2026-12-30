import { Component } from '@angular/core';
import { Lifecycle } from './lifecycle';

@Component({
  selector: 'app-root',
  imports: [Lifecycle],
  template: `
    <button (click)="show = !show">Toggle child</button>
    <button (click)="n = n + 1">Change title</button>
    @if (show) { <app-lifecycle [title]="'Students v' + n" /> }
  `,
})
export class App {
  show = true;
  n = 1;
}
