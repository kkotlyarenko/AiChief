const BASE = import.meta.env.VITE_API_BASE_URL;

async function request(path, options = {}) {
  const response = await fetch(`${BASE}${path}`, options);
  if (response.status === 401) {
    const error = new Error('Unauthorized');
    error.code = 401;
    throw error;
  }
  if (!response.ok) {
    throw new Error(`HTTP ${response.status}`);
  }

  if (response.status === 204) {
    return null;
  }

  const contentType = response.headers.get('content-type') || '';
  if (contentType.includes('application/json')) {
    return response.json();
  }
  return null;
}

export async function authUser({ initData }) {
  return request('/user/auth', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ initData }),
  });
}

export async function getMe(token) {
  return request('/user/me', {
    headers: { Authorization: `Bearer ${token}` },
  });
}

export async function getChatList(token) {
  return request('/chat/list?page=0&size=50', {
    headers: { Authorization: `Bearer ${token}` },
  });
}

export async function getChatById(token, chatId) {
  return request(`/chat/${chatId}?page=0&size=50`, {
    headers: { Authorization: `Bearer ${token}` },
  });
}

export async function createChat(token) {
  return request('/chat/create', {
    method: 'POST',
    headers: { Authorization: `Bearer ${token}` },
  });
}

export async function deleteChat(token, chatId) {
  return request(`/chat/${chatId}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${token}` },
  });
}


export async function sendMessage({ token, chatId, text, imageFile }) {
  let url = `/chat/message?chatId=${encodeURIComponent(chatId)}`;

  if (text) {
    url += `&text=${encodeURIComponent(text)}`;
  }

  const formData = new FormData();

  if (imageFile) {
    const fallbackName = imageFile.type?.startsWith('image/') ? `upload.${imageFile.type.split('/')[1] || 'jpg'}` : 'upload.jpg';
    formData.append('image', imageFile, imageFile.name || fallbackName);
  } else {
    formData.append('image', null);
  }

  return request(url, {
    method: 'POST',
    headers: {
      Authorization: `Bearer ${token}`,
    },
    body: formData,
  });
}
