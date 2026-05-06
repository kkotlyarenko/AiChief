const JWT_KEY = 'jwt';

export function getToken() {
  return localStorage.getItem(JWT_KEY);
}

export function setToken(token) {
  localStorage.setItem(JWT_KEY, token);
}

export function clearToken() {
  localStorage.removeItem(JWT_KEY);
}
