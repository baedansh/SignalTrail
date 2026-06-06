export type AppRole = 'ADMIN' | 'USER' | null;

function parseJwtPayload(token: string): Record<string, unknown> | null {
  try {
    const part = token.split('.')[1];
    if (!part) return null;
    const normalized = part.replace(/-/g, '+').replace(/_/g, '/');
    const padded = normalized + '='.repeat((4 - (normalized.length % 4)) % 4);
    return JSON.parse(atob(padded));
  } catch {
    return null;
  }
}

export function getTokenRole(): AppRole {
  const token = localStorage.getItem('token');
  if (!token) return null;
  const payload = parseJwtPayload(token);
  const role = payload?.role;
  if (role === 'ADMIN' || role === 'USER') return role;
  return null;
}
