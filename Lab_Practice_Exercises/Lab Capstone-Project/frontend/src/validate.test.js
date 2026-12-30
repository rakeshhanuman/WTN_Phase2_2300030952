import { test, expect } from 'vitest';
import { validate } from './validate.js';

test('requires a value', () => {
  expect(validate([{ name: 'title' }], {})).toEqual({ title: 'Required' });
});
test('rejects a bad email', () => {
  expect(validate([{ name: 'email', type: 'email' }], { email: 'x' }).email).toBe('Invalid email');
});
test('limits score', () => {
  expect(validate([{ name: 'score' }], { score: 101 }).score).toBe('Must be 0 to 100');
});
