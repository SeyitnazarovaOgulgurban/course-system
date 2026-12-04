export async function api(endpoint, options = {}) {
  const headers = new Headers(options.headers);
  headers.set('Accept', 'application/json');
  const response = await fetch(endpoint, {
    ...options, headers, credentials: 'same-origin', cache: 'no-store'
  });
  const body = await response.json();
  if (!body || typeof body.code !== 'string' || typeof body.message !== 'string' || !('data' in body)) {
    throw new Error('Unexpected response');
  }
  return { status: response.status, code: body.code, data: body.data };
}
