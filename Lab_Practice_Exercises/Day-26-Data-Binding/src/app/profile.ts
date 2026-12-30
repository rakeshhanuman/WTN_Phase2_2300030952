import { Component } from '@angular/core';

@Component({
  selector: 'app-profile',
  imports: [],
  template: `
    <h2>Student Profile</h2>
    <p>Roll: {{ student.roll }} | Email: {{ student.email }}</p>
  `,
})
export class Profile {
  student = { roll: 'WTN001', email: 'asha@example.com' };
}
