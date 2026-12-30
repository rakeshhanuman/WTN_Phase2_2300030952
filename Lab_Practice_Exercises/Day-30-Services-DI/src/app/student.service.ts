import { Injectable } from '@angular/core';

export interface Student { id: number; name: string; dept: string; }

@Injectable({ providedIn: 'root' })
export class StudentService {
  private students: Student[] = [{ id: 1, name: 'Asha', dept: 'CSE' }];
  private nextId = 2;

  getStudents(): Student[] { return this.students; }
  getStudentById(id: number) { return this.students.find((s) => s.id === id); }
  addStudent(name: string, dept: string) { this.students.push({ id: this.nextId++, name, dept }); }
  updateStudent(student: Student) { this.students = this.students.map((s) => (s.id === student.id ? student : s)); }
  deleteStudent(id: number) { this.students = this.students.filter((s) => s.id !== id); }
}
