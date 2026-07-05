import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter, Trend } from 'k6/metrics';

const creditDuration = new Trend('credit_processing_duration');
const errorCount = new Counter('error_count');

export const options = {
  stages: [
    { duration: '30s', target: 10 },
    { duration: '60s', target: 50 },
    { duration: '30s', target: 0 },
  ],
  thresholds: {
    http_req_duration: ['p(95)<2000'],
    http_req_failed: ['rate<0.05'],
  },
};

const BASE_URL = 'http://localhost:8080';

export default function () {
  const correlationId = `k6-${__VU}-${__ITER}`;
  const healthRes = http.get(`${BASE_URL}/actuator/health`);
  check(healthRes, { 'health UP': (r) => r.status === 200 });

  const creditPayload = JSON.stringify({
    userId: Math.floor(Math.random() * 3) + 1,
    motorId: Math.floor(Math.random() * 5) + 1,
    tenor: 24, dpAmount: 2000000,
    correlationId: correlationId,
  });

  const creditRes = http.post(`${BASE_URL}/api/demo/kredit/process`, creditPayload, {
    headers: { 'Content-Type': 'application/json', 'X-Correlation-ID': correlationId },
  });

  creditDuration.add(creditRes.timings.duration);
  if (creditRes.status >= 500) errorCount.add(1);
  sleep(1);
}
