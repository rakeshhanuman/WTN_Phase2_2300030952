import { Component } from '@angular/core';
import { StudentComponent } from './student';
import { Profile } from './profile';

@Component({
  selector: 'app-root',
  imports: [StudentComponent, Profile],
  template: `
    <app-student />
    <app-profile />
  `,
})
export class App {

}
