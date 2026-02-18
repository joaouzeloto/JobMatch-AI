import axios from 'axios';

const API_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Profile endpoints
export const profileService = {
  getAll:  ()           => api.get('/profile'),
  getById: (id)         => api.get(`/profile/${id}`),
  create:  (data)       => api.post('/profile', data),
  update:  (id, data)   => api.put(`/profile/${id}`, data),
  patch:   (id, data)   => api.patch(`/profile/${id}`, data),
  delete:  (id)         => api.delete(`/profile/${id}`),
};

// Job endpoints
export const jobService = {
  getAll:        ()           => api.get('/job'),
  getById:       (id)         => api.get(`/job/${id}`),
  create:        (data)       => api.post('/job', data),
  update:        (id, data)   => api.put(`/job/${id}`, data),
  patch:         (id, data)   => api.patch(`/job/${id}`, data),
  delete:        (id)         => api.delete(`/job/${id}`),
  importFromUrl: (url)        => api.post('/job/import-url', { url }),
};

// Analysis endpoints
export const analysisService = {
  analyze:        (profileId, jobId) => api.post('/analysis/analyze', { profileId, jobId }),
  getHistory:     (profileId)        => api.get(`/analysis/history/${profileId}`),
  getResult:      (id)               => api.get(`/analysis/result/${id}`),
  generateResume: (matchResultId)    => api.get(`/analysis/resume/generate/${matchResultId}`, {
    responseType: 'blob',
  }),
};

// Resume Parser endpoint
export const resumeService = {
  parse:    (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post('/resume/parse', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  getUsage: () => api.get('/resume/usage'),
};

export default api;