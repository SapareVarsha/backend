const request = require('supertest');
const app = require('../index');

describe('Notification Service', () => {
  test('GET /actuator/health returns UP', async () => {
    const res = await request(app).get('/actuator/health');
    expect(res.statusCode).toBe(200);
    expect(res.body.status).toBe('UP');
  });

  test('POST /api/notifications/send validates input', async () => {
    const res = await request(app)
      .post('/api/notifications/send')
      .send({ type: 'INVALID' });
    expect(res.statusCode).toBe(400);
  });
});

describe('Notification Service Operational Endpoints', () => {
  test('GET /actuator/health/readiness returns UP', async () => {
    const res = await request(app)
      .get('/actuator/health/readiness');

    expect(res.statusCode).toBe(200);
    expect(res.body.status).toBe('UP');
    expect(res.body.timestamp).toBeDefined();
  });

  test('GET /actuator/health/liveness returns UP', async () => {
    const res = await request(app)
      .get('/actuator/health/liveness');

    expect(res.statusCode).toBe(200);
    expect(res.body.status).toBe('UP');
    expect(typeof res.body.uptime).toBe('number');
  });

  test('GET /metrics exposes Prometheus metrics', async () => {
    const res = await request(app).get('/metrics');

    expect(res.statusCode).toBe(200);
    expect(res.text).toContain('notification_service_');
  });

  test('Unknown endpoint returns 404', async () => {
    const res = await request(app).get('/unknown-endpoint');

    expect(res.statusCode).toBe(404);
  });
});
