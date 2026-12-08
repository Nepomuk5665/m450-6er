// Stresstest: Benutzer ohne Pause, bis das Backend an die Grenze kommt.
// Ausführen (Backend muss laufen): k6 run stress-test.js
import http from 'k6/http';
import { check } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8081';

export const options = {
  stages: [
    { duration: '20s', target: 50 },
    { duration: '20s', target: 200 },
    { duration: '20s', target: 500 },
    { duration: '20s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.05'],
    http_req_duration: ['p(95)<2000'],
  },
};

export default function () {
  const res = http.get(`${BASE_URL}/students`);
  check(res, { 'Status 200': (r) => r.status === 200 });
}
