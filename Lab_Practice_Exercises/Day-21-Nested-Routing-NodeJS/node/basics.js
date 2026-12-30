// modules, buffers, streams, file system
import { writeFile, readFile } from 'node:fs/promises';
import { createReadStream } from 'node:fs';

const buffer = Buffer.from('Wipro student data');
console.log(buffer, buffer.toString('base64'));

const file = new URL('./demo.txt', import.meta.url);
await writeFile(file, buffer);
console.log(await readFile(file, 'utf8'));

createReadStream(file, { encoding: 'utf8' })
  .on('data', (chunk) => console.log('stream chunk:', chunk))
  .on('end', () => console.log('stream finished'));
