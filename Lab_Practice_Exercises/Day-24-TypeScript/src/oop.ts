interface Printable {
  details(): string;
}

class Person {
  constructor(public name: string) {}
  greet(): string { return `Hello, ${this.name}`; }
}

class Student extends Person implements Printable {
  constructor(public id: number, name: string, public department: string) {
    super(name);
  }
  details(): string { return `${this.id} - ${this.name} (${this.department})`; }
}

const students: Student[] = [new Student(1, 'Asha', 'CSE'), new Student(2, 'Ravi', 'ECE')];
students.forEach((s) => console.log(s.greet(), '|', s.details()));
