import { Component } from '@angular/core';
import { Parent } from './parent';

@Component({
  selector: 'app-root',
  imports: [Parent],
  template: `
    <app-parent />
  `,
})
export class App {

}
