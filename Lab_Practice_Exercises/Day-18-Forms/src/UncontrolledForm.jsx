import { useRef, useState } from 'react';

export default function UncontrolledForm() {
  const nameRef = useRef(null);
  const [saved, setSaved] = useState('');
  return (
    <form onSubmit={(e) => { e.preventDefault(); setSaved(nameRef.current.value); }}>
      <h2>Uncontrolled form</h2>
      <input ref={nameRef} placeholder="Student name" required />
      <button>Save</button>
      {saved && <p>Saved: {saved}</p>}
    </form>
  );
}
