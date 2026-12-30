import { useRef, useState } from 'react';

export default function EventsAndRefs() {
  const [text, setText] = useState('');
  const [message, setMessage] = useState('');
  const inputRef = useRef(null);
  const boxRef = useRef(null);

  return (
    <form onSubmit={(e) => { e.preventDefault(); setMessage(`Submitted: ${inputRef.current.value}`); }}>
      <input ref={inputRef} value={text} onChange={(e) => setText(e.target.value)} placeholder="Type" />
      <button type="button" onClick={() => inputRef.current.focus()}>Focus input</button>
      <button type="button" onClick={() => { boxRef.current.style.background = '#ffe58f'; }}>Highlight box</button>
      <button type="submit">Submit</button>
      <div ref={boxRef} className="card">{message || 'DOM element accessed with useRef'}</div>
    </form>
  );
}
