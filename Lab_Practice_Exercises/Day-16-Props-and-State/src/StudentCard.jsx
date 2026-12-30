export default function StudentCard({ id, name, department, marks, onSelect }) {
  return (
    <div className="card" onClick={onSelect}>
      <h3>{name}</h3>
      <p>ID: {id} | {department} | Marks: {marks}</p>
    </div>
  );
}
