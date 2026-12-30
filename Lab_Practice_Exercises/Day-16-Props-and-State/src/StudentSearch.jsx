import { useState } from 'react';
import StudentCard from './StudentCard.jsx';
import { students } from './data.js';

export default function StudentSearch() {
  const [query, setQuery] = useState('');
  const found = students.filter((s) => s.name.toLowerCase().includes(query.toLowerCase()));
  return (
    <section>
      <h2>Search students</h2>
      <input placeholder="Name" value={query} onChange={(e) => setQuery(e.target.value)} />
      {found.map((s) => <StudentCard key={s.id} {...s} />)}
      {found.length === 0 && <p>No student found.</p>}
    </section>
  );
}
