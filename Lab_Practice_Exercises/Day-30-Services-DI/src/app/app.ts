import { Component } from '@angular/core';
import { StudentComponent } from './student';

@Component({
  selector: 'app-root',
  imports: [StudentComponent],
  template: `
    <app-student />
  `,
})
export class App {

}
