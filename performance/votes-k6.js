import http from 'k6/http';
import { check } from 'k6';

export const options = {
  scenarios: {
    votes: {
      executor: 'constant-arrival-rate',
      rate: 500,
      timeUnit: '1s',
      duration: '30s',
      preAllocatedVUs: 100,
      maxVUs: 500,
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<500'],
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const AGENDA_ID = __ENV.AGENDA_ID || '1';

export default function () {
  const associateId = `${__VU}-${__ITER}-${Date.now()}`;
  const payload = JSON.stringify({ associateId, vote: Math.random() < 0.5 ? 'SIM' : 'NAO' });
  const res = http.post(`${BASE_URL}/api/v1/agendas/${AGENDA_ID}/votes`, payload, {
    headers: { 'Content-Type': 'application/json' },
  });
  check(res, { 'vote created': (r) => r.status === 201 });
}
