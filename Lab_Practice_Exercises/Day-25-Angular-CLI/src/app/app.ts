import { Component } from '@angular/core';
import { Header } from './header';
import { Footer } from './footer';
import { Home } from './home';
import { Student } from './student';

@Component({
  selector: 'app-root',
  imports: [Header, Footer, Home, Student],
  template: `
    <app-header />
    <app-home />
    <app-student />
    <app-footer />
  `,
})
export class App {

}
