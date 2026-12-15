#!/usr/bin/env node
const text = process.argv.slice(2).join(' ').trim();
if (!text) {
  console.error('用法: node say.mjs "要说的话"');
  process.exit(2);
}
if (text.length > 80) {
  console.error('解说不能超过 80 个字符');
  process.exit(2);
}
const controller = new AbortController();
const timer = setTimeout(() => controller.abort(), 5000);
try {
  const response = await fetch('http://127.0.0.1:4600/api/say', {
    method: 'POST',
    headers: { 'content-type': 'application/json' },
    body: JSON.stringify({ text }),
    signal: controller.signal,
  });
  const body = await response.text();
  if (!response.ok) {
    console.error(`simple-live HTTP ${response.status}: ${body.slice(0, 300)}`);
    process.exitCode = 1;
  } else {
    console.log('解说已提交给 simple-live');
  }
} catch (error) {
  console.error(`simple-live 不可用: ${error.name === 'AbortError' ? '请求超时' : error.message}`);
  process.exitCode = 1;
} finally {
  clearTimeout(timer);
}
