const BASE = '/api';

async function req(path, options = {}) {
  const res = await fetch(BASE + path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  if (res.status === 204) return null;
  if (!res.ok) throw new Error(`${res.status} ${await res.text()}`);
  return res.json();
}

export const api = {
  tasks: (status) => req(`/tasks${status ? `?status=${status}` : ''}`),
  createTask: (body) => req('/tasks', { method: 'POST', body: JSON.stringify(body) }),
  updateTask: (id, body) => req(`/tasks/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  setTaskStatus: (id, status) => req(`/tasks/${id}/status?status=${status}`, { method: 'PATCH' }),
  deleteTask: (id) => req(`/tasks/${id}`, { method: 'DELETE' }),

  sessions: () => req('/sessions'),
  logSession: (body) => req('/sessions', { method: 'POST', body: JSON.stringify(body) }),
  deleteSession: (id) => req(`/sessions/${id}`, { method: 'DELETE' }),

  goals: () => req('/goals'),
  createGoal: (body) => req('/goals', { method: 'POST', body: JSON.stringify(body) }),
  toggleGoal: (id) => req(`/goals/${id}/toggle`, { method: 'PATCH' }),
  deleteGoal: (id) => req(`/goals/${id}`, { method: 'DELETE' }),

  stats: () => req('/stats'),
};
