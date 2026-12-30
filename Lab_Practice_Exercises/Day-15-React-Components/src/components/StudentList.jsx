import StudentCard from './StudentCard.jsx';

export default function StudentList({ students, onSelect }) {
  return students.map((s) => <StudentCard key={s.id} {...s} onSelect={() => onSelect(s)} />);
}
