export default function Welcome() {
  const student = { name: 'Your Name', id: 'WTN001', department: 'CSE' };
  return (
    <div className="card">
      <h2>Welcome, {student.name}</h2>
      <p>ID: {student.id}</p>
      <p>Department: {student.department}</p>
    </div>
  );
}
