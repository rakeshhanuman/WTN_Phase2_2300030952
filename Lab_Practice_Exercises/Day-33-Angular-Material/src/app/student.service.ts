import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface Student { studentId?: number; studentName: string; department: string; email: string; marks: number; }

@Injectable({ providedIn: 'root' })
export class StudentService {
  private http = inject(HttpClient);
  private url = 'http://localhost:8080/students';

  getStudents() { return this.http.get<Student[]>(this.url); }
  getStudentById(id: number) { return this.http.get<Student>(`${this.url}/${id}`); }
  addStudent(s: Student) { return this.http.post<Student>(this.url, s); }
  updateStudent(id: number, s: Student) { return this.http.put<Student>(`${this.url}/${id}`, s); }
  deleteStudent(id: number) { return this.http.delete<void>(`${this.url}/${id}`); }
}
