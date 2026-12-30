import { Component, inject, ViewChild } from '@angular/core';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatTableModule, MatTableDataSource } from '@angular/material/table';
import { MatPaginatorModule, MatPaginator } from '@angular/material/paginator';
import { MatSortModule, MatSort } from '@angular/material/sort';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialog } from '@angular/material/dialog';
import { StudentDialog } from './student-dialog';
import { StudentService, Student } from './student.service';

@Component({
  selector: 'app-root',
  imports: [MatToolbarModule, MatSidenavModule, MatTableModule, MatPaginatorModule, MatSortModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatDialogModule],
  template: `
    <mat-toolbar>
      <button mat-button (click)="nav.toggle()">Menu</button> Student Management Dashboard
    </mat-toolbar>
    <mat-sidenav-container>
      <mat-sidenav #nav mode="side" opened style="width:160px">
        <button mat-button (click)="edit()">Add student</button>
        <button mat-button (click)="load()">Refresh</button>
      </mat-sidenav>
      <mat-sidenav-content style="padding:16px">
        <mat-form-field>
          <mat-label>Search</mat-label>
          <input matInput (input)="search($event)" />
        </mat-form-field>
        @if (message) { <p>{{ message }}</p> }
        <table mat-table [dataSource]="source" matSort>
          @for (c of textColumns; track c) {
            <ng-container [matColumnDef]="c">
              <th mat-header-cell *matHeaderCellDef mat-sort-header>{{ c }}</th>
              <td mat-cell *matCellDef="let s">{{ s[c] }}</td>
            </ng-container>
          }
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef>actions</th>
            <td mat-cell *matCellDef="let s">
              <button mat-button (click)="edit(s)">Edit</button>
              <button mat-button (click)="remove(s)">Delete</button>
            </td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="columns"></tr>
          <tr mat-row *matRowDef="let row; columns: columns"></tr>
        </table>
        <mat-paginator [pageSizeOptions]="[5, 10, 20]" />
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
})
export class App {
  private service = inject(StudentService);
  private dialog = inject(MatDialog);
  textColumns = ['studentId', 'studentName', 'department', 'email', 'marks'];
  columns = [...this.textColumns, 'actions'];
  source = new MatTableDataSource<Student>();
  message = '';
  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;

  ngAfterViewInit() {
    this.source.paginator = this.paginator;
    this.source.sort = this.sort;
    this.load();
  }
  load() {
    this.service.getStudents().subscribe({
      next: (data) => { this.source.data = data; this.message = ''; },
      error: () => (this.message = 'Backend not reachable'),
    });
  }
  search(event: Event) { this.source.filter = (event.target as HTMLInputElement).value.trim().toLowerCase(); }
  edit(student?: Student) {
    this.dialog.open(StudentDialog, { data: student ?? null }).afterClosed().subscribe((value?: Student) => {
      if (!value) return;
      const call = student ? this.service.updateStudent(student.studentId!, value) : this.service.addStudent(value);
      call.subscribe({ next: () => this.load(), error: () => (this.message = 'Save failed') });
    });
  }
  remove(s: Student) { this.service.deleteStudent(s.studentId!).subscribe(() => this.load()); }
}
