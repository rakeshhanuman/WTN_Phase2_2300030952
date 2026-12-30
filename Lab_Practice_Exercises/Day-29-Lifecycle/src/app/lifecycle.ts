import { Component, Input, SimpleChanges } from '@angular/core';

@Component({
  selector: 'app-lifecycle',
  imports: [],
  template: `
    <h3>{{ title }}</h3>
    <ul>@for (s of students; track s) { <li>{{ s }}</li> }</ul>
  `,
})
export class Lifecycle {
  @Input() title = '';
  students: string[] = [];
  private timer?: ReturnType<typeof setInterval>;

  ngOnChanges(changes: SimpleChanges) { console.log('ngOnChanges', changes); }
  ngOnInit() {
    console.log('ngOnInit');
    this.students = ['Asha', 'Ravi'];
    this.timer = setInterval(() => console.log('tick'), 3000);
  }
  ngOnDestroy() {
    console.log('ngOnDestroy');
    clearInterval(this.timer);
  }
  ngDoCheck() { console.log('ngDoCheck'); }
  ngAfterContentInit() { console.log('ngAfterContentInit'); }
  ngAfterContentChecked() { console.log('ngAfterContentChecked'); }
  ngAfterViewInit() { console.log('ngAfterViewInit'); }
  ngAfterViewChecked() { console.log('ngAfterViewChecked'); }
}
