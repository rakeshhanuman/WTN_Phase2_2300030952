import { useState } from 'react';

export default function MarksCalculator() {
  const [marks, setMarks] = useState(['', '', '']);
  const complete = marks.every((m) => m !== '' && m >= 0 && m <= 100);
  const total = marks.reduce((sum, m) => sum + Number(m), 0);
  const average = total / marks.length;
  const passed = marks.every((m) => Number(m) >= 40);

  return (
    <section>
      <h2>Marks calculator</h2>
      {marks.map((m, i) => (
        <input key={i} type="number" min="0" max="100" placeholder={`Subject ${i + 1}`} value={m}
          onChange={(e) => setMarks(marks.map((x, j) => (j === i ? e.target.value : x)))} />
      ))}
      {complete
        ? <p>Total: {total} | Average: {average.toFixed(2)} | {passed ? 'Pass' : 'Fail'}</p>
        : <p>Enter all marks (0 to 100).</p>}
    </section>
  );
}
