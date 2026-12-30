import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterOutlet],
  template: `
    <nav><a routerLink="/home">Home</a> | <a routerLink="/students">Students</a> | <a routerLink="/add-student">Add</a></nav>
    <router-outlet />
  `,
})
export class App {

}
