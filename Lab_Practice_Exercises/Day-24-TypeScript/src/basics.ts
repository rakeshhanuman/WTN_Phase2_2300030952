const course: string = 'Full Stack';
let count: number = 3;
const active: boolean = true;
const marks: number[] = [78, 45, 91];

function average(values: number[]): number {
  return values.reduce((a, b) => a + b, 0) / values.length;
}

for (const m of marks) {
  if (m >= 75) console.log(`${m}: Distinction`);
  else if (m >= 40) console.log(`${m}: Pass`);
  else console.log(`${m}: Fail`);
}

console.log(course, count, active, average(marks).toFixed(2));
