const API_BASE = '';
const DEMO_MODE = import.meta.env.VITE_DEMO_MODE === 'true';
const DEMO_DATA_KEY = 'academic-erp-demo-offers';

const demoLookups = {
  organisations: [
    { id: 1, label: 'Google' },
    { id: 2, label: 'Microsoft' },
    { id: 3, label: 'Infosys' },
    { id: 4, label: 'Tata Consultancy Services' }
  ],
  domains: [
    { id: 1, label: 'MTech CSE' },
    { id: 2, label: 'iMTech ECE' },
  ],
  specialisations: [
    { id: 1, label: 'Theory & Systems' },
    { id: 2, label: 'Data Science' },
  ]
};

const initialDemoOffers = [
  {
    id: 101, organisationId: 1, organisation: 'Google', profile: 'Software Engineer',
    description: 'Backend engineering, distributed systems and scalable applications.', intake: 5, minimumGrade: 8,
    domains: [{ id: 1, label: 'MTech CSE' }], specialisations: [{ id: 1, label: 'Theory & Systems' }]
  },
  {
    id: 102, organisationId: 2, organisation: 'Microsoft', profile: 'Software Development Engineer',
    description: 'Build cloud products and developer tools with cross-functional teams.', intake: 8, minimumGrade: 7.5,
    domains: [{ id: 1, label: 'MTech CSE' }, { id: 2, label: 'iMTech ECE' }], specialisations: []
  },
  {
    id: 103, organisationId: 3, organisation: 'Infosys', profile: 'Data Science Engineer',
    description: 'Work on data engineering, analytics and applied machine learning solutions.', intake: 3, minimumGrade: null,
    domains: [], specialisations: [{ id: 2, label: 'Data Science' }]
  },
  {
    id: 104, organisationId: 4, organisation: 'Tata Consultancy Services', profile: 'Systems Engineer',
    description: 'Contribute to enterprise software development and systems integration projects.', intake: 4, minimumGrade: 7,
    domains: [{ id: 1, label: 'MTech CSE' }, { id: 2, label: 'iMTech ECE' }], specialisations: [{ id: 2, label: 'Data Science' }]
  }
];

function readDemoOffers() {
  try {
    const saved = localStorage.getItem(DEMO_DATA_KEY);
    if (saved) {
      const parsed = JSON.parse(saved);
      if (Array.isArray(parsed)) {
        // Keep older browser previews aligned with the assigned Use Case 8.4 options.
        const cleaned = parsed.map(offer => ({
          ...offer,
          organisation: demoLookups.organisations.find(x => x.id === Number(offer.organisationId))?.label || offer.organisation,
          domains: (offer.domains || []).map(item => {
            const exact = demoLookups.domains.find(option =>
              String(item.label || '').trim().toLowerCase() === option.label.toLowerCase()
            );
            // Old demo values with unrelated labels are discarded instead of being relabelled by ID.
            if (item.label && !exact) return null;
            return exact || demoLookups.domains.find(option => option.id === Number(item.id)) || null;
          }).filter(Boolean),
          specialisations: (offer.specialisations || []).map(item => {
            const exact = demoLookups.specialisations.find(option =>
              String(item.label || '').trim().toLowerCase() === option.label.toLowerCase()
            );
            if (item.label && !exact) return null;
            return exact || demoLookups.specialisations.find(option => option.id === Number(item.id)) || null;
          }).filter(Boolean)
        }));
        localStorage.setItem(DEMO_DATA_KEY, JSON.stringify(cleaned));
        return cleaned;
      }
    }
  } catch { /* Restore the preview seed data below. */ }
  const fresh = initialDemoOffers.map(x => ({ ...x }));
  localStorage.setItem(DEMO_DATA_KEY, JSON.stringify(fresh));
  return fresh;
}
function saveDemoOffers(offers) {
  localStorage.setItem(DEMO_DATA_KEY, JSON.stringify(offers));
}
function validateDemoOffer(payload, offers, currentId = null) {
  const errors = {};
  if (!payload.organisationId || !demoLookups.organisations.some(x => x.id === Number(payload.organisationId))) {
    errors.organisationId = 'Choose a valid organisation.';
  }
  if (!String(payload.profile || '').trim()) errors.profile = 'Profile is required.';
  if (String(payload.profile || '').length > 160) errors.profile = 'Profile must be at most 160 characters.';
  if (String(payload.description || '').length > 2000) errors.description = 'Description must be at most 2000 characters.';
  if (!Number.isInteger(Number(payload.intake)) || Number(payload.intake) < 1 || Number(payload.intake) > 1000) {
    errors.intake = 'Maximum intake must be a whole number from 1 to 1000.';
  }
  if (payload.minimumGrade != null && payload.minimumGrade !== '') {
    const grade = Number(payload.minimumGrade);
    if (!Number.isFinite(grade) || grade < 0 || grade > 10 || !/^\d+(\.\d{1,2})?$/.test(String(payload.minimumGrade))) {
      errors.minimumGrade = 'Minimum grade must be between 0 and 10 with at most 2 decimal places.';
    }
  }
  const organisationId = Number(payload.organisationId);
  const profile = String(payload.profile || '').trim().toLowerCase();
  const duplicate = offers.some(offer => offer.id !== currentId &&
    Number(offer.organisationId) === organisationId && String(offer.profile).trim().toLowerCase() === profile);
  if (duplicate) errors.profile = 'This profile is already listed for the selected organisation.';
  const allowedDomainIds = new Set(demoLookups.domains.map(x => x.id));
  const allowedSpecialisationIds = new Set(demoLookups.specialisations.map(x => x.id));
  if ((payload.domainIds || []).some(id => !allowedDomainIds.has(Number(id)))) errors.domainIds = 'Select only the specified programme domains.';
  if ((payload.specialisationIds || []).some(id => !allowedSpecialisationIds.has(Number(id)))) errors.specialisationIds = 'Select only the specified specialisations.';
  if (Object.keys(errors).length) {
    const error = new Error('Please correct the highlighted offer details.');
    error.status = 400;
    error.fieldErrors = errors;
    throw error;
  }
}

function demoOfferPayload(payload, id, existing = {}) {
  const organisation = demoLookups.organisations.find(x => x.id === Number(payload.organisationId));
  return {
    ...existing,
    id,
    organisationId: Number(payload.organisationId),
    organisation: organisation?.label || 'Organisation',
    profile: payload.profile,
    description: payload.description || '',
    intake: Number(payload.intake),
    minimumGrade: payload.minimumGrade == null || payload.minimumGrade === '' ? null : Number(payload.minimumGrade),
    domains: demoLookups.domains.filter(x => (payload.domainIds || []).includes(x.id)),
    specialisations: demoLookups.specialisations.filter(x => (payload.specialisationIds || []).includes(x.id))
  };
}

function csrfToken() {
  const item = document.cookie.split('; ').find(row => row.startsWith('XSRF-TOKEN='));
  return item ? decodeURIComponent(item.substring('XSRF-TOKEN='.length)) : '';
}

export async function api(path, options = {}) {
  if (DEMO_MODE) {
    const method = (options.method || 'GET').toUpperCase();
    const body = options.body ? JSON.parse(options.body) : {};
    if (!['GET', 'HEAD', 'OPTIONS'].includes(method) && path !== '/api/auth/logout') {
      let previewUser = null;
      try { previewUser = JSON.parse(localStorage.getItem('academic-erp-demo-user') || 'null'); } catch { previewUser = null; }
      if (previewUser?.role !== 'ROLE_ADMIN') {
        const denied = new Error('Only Outreach employees can create, update or delete placement offers.');
        denied.status = 403;
        throw denied;
      }
    }
    if (path === '/api/auth/me') return null;
    if (path === '/api/auth/logout') return null;
    if (path === '/api/organisations') return demoLookups.organisations;
    if (path === '/api/domains') return demoLookups.domains;
    if (path === '/api/specialisations') return demoLookups.specialisations;
    if (path === '/api/offers' && method === 'GET') return readDemoOffers();
    if (path === '/api/offers' && method === 'POST') {
      const offers = readDemoOffers();
      validateDemoOffer(body, offers);
      const created = demoOfferPayload(body, Math.max(100, ...offers.map(x => x.id)) + 1);
      saveDemoOffers([created, ...offers]);
      return created;
    }
    const match = path.match(/^\/api\/offers\/(\d+)$/);
    if (match) {
      const id = Number(match[1]);
      const offers = readDemoOffers();
      const found = offers.find(x => x.id === id);
      if (method === 'GET') {
        if (!found) throw new Error(`Offer with id ${id} not found`);
        return found;
      }
      if (method === 'PUT') {
        if (!found) throw new Error(`Offer with id ${id} not found`);
        validateDemoOffer(body, offers, id);
        const updated = demoOfferPayload(body, id, found);
        saveDemoOffers(offers.map(x => x.id === id ? updated : x));
        return updated;
      }
      if (method === 'DELETE') {
        if (!found) throw new Error(`Offer with id ${id} not found`);
        saveDemoOffers(offers.filter(x => x.id !== id));
        return null;
      }
    }
    throw new Error(`Preview mode does not implement ${method} ${path}`);
  }

  const method = (options.method || 'GET').toUpperCase();
  const headers = { ...(options.headers || {}) };
  if (options.body && !headers['Content-Type']) headers['Content-Type'] = 'application/json';
  if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) {
    const token = csrfToken();
    if (token) headers['X-XSRF-TOKEN'] = token;
  }
  let response;
  try {
    response = await fetch(`${API_BASE}${path}`, { ...options, method, headers, credentials: 'include' });
  } catch {
    throw new Error('Cannot reach the server. Check that the backend is running on port 8080.');
  }
  if (response.status === 204) return null;
  const contentType = response.headers.get('content-type') || '';
  const data = contentType.includes('application/json') ? await response.json() : await response.text();
  if (!response.ok) {
    if (response.status === 401) throw new Error('Your session has expired. Please sign in again.');
    if (response.status === 403) throw new Error('You do not have permission to perform this action.');
    const error = new Error(data?.message || data || `Request failed (${response.status})`);
    error.status = response.status;
    error.fieldErrors = data?.fieldErrors || {};
    throw error;
  }
  return data;
}

export const getMe = () => api('/api/auth/me');
export const logout = () => api('/api/auth/logout', { method: 'POST' });
export const getOffers = () => api('/api/offers');
export const getOffer = id => api(`/api/offers/${id}`);
export const createOffer = payload => api('/api/offers', { method: 'POST', body: JSON.stringify(payload) });
export const updateOffer = (id, payload) => api(`/api/offers/${id}`, { method: 'PUT', body: JSON.stringify(payload) });
export const deleteOffer = id => api(`/api/offers/${id}`, { method: 'DELETE' });
export const getLookups = async () => {
  const [organisations, domains, specialisations] = await Promise.all([
    api('/api/organisations'), api('/api/domains'), api('/api/specialisations')
  ]);
  return { organisations, domains, specialisations };
};
