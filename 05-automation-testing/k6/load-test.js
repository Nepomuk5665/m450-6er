// Lasttest für das Backend: normaler bis hoher Traffic.
// Ausführen (Backend muss laufen): k6 run load-test.js
import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8081';

export const options = {
  stages: [
    { duration: '30s', target: 20 },  // Hochfahren auf 20 virtuelle Benutzer
    { duration: '1m', target: 50 },   // Hochfahren auf 50
    { duration: '1m', target: 50 },   // 1 Minute 50 Benutzer halten
    { duration: '30s', target: 0 },   // Runterfahren
  ],
  thresholds: {
    http_req_failed: ['rate<0.01'],                  // weniger als 1% Fehler
    http_req_duration: ['p(95)<500'],                // 95% der Requests unter 500ms
    'http_req_duration{name:GET /students}': ['p(95)<500'],
    'http_req_duration{name:POST /students}': ['p(95)<300'],
    checks: ['rate>0.99'],
  },
};

export default function () {
  // 80% der Benutzer schauen nur die Liste an, 20% erstellen einen Studenten
  if (Math.random() < 0.8) {
    const res = http.get(`${BASE_URL}/students`, { tags: { name: 'GET /students' } });
    check(res, {
      'GET Status 200': (r) => r.status === 200,
      'GET gibt eine Liste': (r) => Array.isArray(r.json()),
    });
  } else {
    const student = { name: `k6-${__VU}-${__ITER}`, email: `k6-${__VU}@tbz.ch` };
    const res = http.post(`${BASE_URL}/students`, JSON.stringify(student), {
      headers: { 'Content-Type': 'application/json' },
      tags: { name: 'POST /students' },
    });
    check(res, { 'POST Status 200': (r) => r.status === 200 });
  }
  sleep(1); // Denkzeit eines Benutzers
}
