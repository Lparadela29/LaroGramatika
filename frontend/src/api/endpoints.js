import api from './client.js';

const data = (p) => p.then((r) => r.data);

export const authApi = {
  checkNickname: (nickname) => data(api.get(`/auth/nicknames/${encodeURIComponent(nickname)}/availability`)),
  register: (body) => data(api.post('/auth/register', body)),
  login: (body) => data(api.post('/auth/login', body)),
  logout: () => api.post('/auth/logout').catch(() => {}),
  requestReset: (nickname) => data(api.post('/auth/password-reset/request', { nickname })),
  confirmReset: (body) => data(api.post('/auth/password-reset/confirm', body)),
};

export const accountApi = {
  get: () => data(api.get('/account')),
  setEmail: (email) => data(api.put('/account/email', { email })),
  resend: () => api.post('/account/email/resend'),
  removeEmail: () => api.delete('/account/email'),
  verifyEmail: (token) => api.post('/account/email/verify', { token }),
  changePassword: (body) => api.put('/account/password', body),
  changeAvatar: (avatarCode) => data(api.put('/account/avatar', { avatarCode })),
};

export const mapApi = {
  getMap: () => data(api.get('/map')),
  getIslandLevels: (islandId) => data(api.get(`/islands/${islandId}/levels`)),
};

export const levelApi = {
  intro: (levelId) => data(api.get(`/levels/${levelId}/intro`)),
  startSession: (levelId) => data(api.post(`/levels/${levelId}/sessions`)),
  submitAttempt: (sessionId, body) => data(api.post(`/sessions/${sessionId}/attempts`, body)),
  logEvent: (sessionId, body) => data(api.post(`/sessions/${sessionId}/events`, body)),
  hint: (sessionId, itemId) => data(api.post(`/sessions/${sessionId}/items/${itemId}/hints`)),
  results: (sessionId) => data(api.get(`/sessions/${sessionId}/results`)),
};

export const rewardApi = {
  avatar: () => data(api.get('/avatar')),
  toggleItem: (itemId) => data(api.put(`/avatar/items/${itemId}`)),
  badges: () => data(api.get('/badges')),
};
