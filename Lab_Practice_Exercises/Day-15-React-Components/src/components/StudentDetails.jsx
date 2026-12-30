export default function StudentDetails({ student }) {
  if (!student) return <p>Click a student to see details.</p>;
  return <h2>Selected: {student.name} ({student.department}), {student.marks} marks</h2>;
}
