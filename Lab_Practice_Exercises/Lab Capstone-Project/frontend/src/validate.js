export function validate(fields, values) {
  const errors = {};
  for (const f of fields) {
    const v = String(values[f.name] ?? '').trim();
    if (!v) errors[f.name] = 'Required';
    else if (f.type === 'email' && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v)) errors[f.name] = 'Invalid email';
    else if (f.name === 'score' && (Number(v) < 0 || Number(v) > 100)) errors[f.name] = 'Must be 0 to 100';
  }
  return errors;
}
