jest.mock('nodemailer', () => ({
  createTransport: jest.fn(() => ({
    sendMail: jest.fn()
  }))
}));

const request = require('supertest');
const nodemailer = require('nodemailer');
const app = require('../index');

const sendMail =
  nodemailer.createTransport.mock.results[0].value.sendMail;

describe('Notification Business Logic', () => {

  beforeEach(() => {
    sendMail.mockReset();
    sendMail.mockResolvedValue({
      messageId: 'test-message-001'
    });
  });

  test('Successfully sends an email notification', async () => {
    const res = await request(app)
      .post('/api/notifications/send')
      .send({
        type: 'EMAIL',
        recipient: 'test@example.com',
        subject: 'Test notification',
        message: 'Test message'
      });

    expect(res.statusCode).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.messageId).toBe('test-message-001');
    expect(sendMail).toHaveBeenCalledTimes(1);
  });

  test('Processes simulated SMS notification', async () => {
    const res = await request(app)
      .post('/api/notifications/send')
      .send({
        type: 'SMS',
        recipient: 'test-recipient',
        message: 'Test SMS'
      });

    expect(res.statusCode).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.messageId).toMatch(/^log-/);
    expect(sendMail).not.toHaveBeenCalled();
  });

  test('Rejects email without subject', async () => {
    const res = await request(app)
      .post('/api/notifications/send')
      .send({
        type: 'EMAIL',
        recipient: 'test@example.com',
        message: 'Test message'
      });

    expect(res.statusCode).toBe(400);
    expect(sendMail).not.toHaveBeenCalled();
  });

  test('Handles email delivery failure', async () => {
    sendMail.mockRejectedValueOnce(
      new Error('SMTP unavailable')
    );

    const res = await request(app)
      .post('/api/notifications/send')
      .send({
        type: 'EMAIL',
        recipient: 'test@example.com',
        subject: 'Test',
        message: 'Test message'
      });

    expect(res.statusCode).toBe(500);
    expect(res.body.error).toBe(
      'Failed to send notification'
    );
  });

  test('Successfully processes QC alert', async () => {
    const res = await request(app)
      .post('/api/notifications/qc-alert')
      .send({
        batchNumber: 'BATCH-001',
        result: 'PASSED',
        testedBy: 'Test User'
      });

    expect(res.statusCode).toBe(200);
    expect(res.body.success).toBe(true);

    expect(sendMail).toHaveBeenCalledWith(
      expect.objectContaining({
        subject: 'QC Alert: Batch BATCH-001'
      })
    );
  });

  test('Handles QC alert failure', async () => {
    sendMail.mockRejectedValueOnce(
      new Error('SMTP unavailable')
    );

    const res = await request(app)
      .post('/api/notifications/qc-alert')
      .send({
        batchNumber: 'BATCH-001',
        result: 'FAILED',
        testedBy: 'Test User'
      });

    expect(res.statusCode).toBe(500);
  });

  test('Successfully processes order alert', async () => {
    const res = await request(app)
      .post('/api/notifications/order-alert')
      .send({
        orderNumber: 'ORDER-001',
        supplier: 'Test Supplier',
        status: 'APPROVED'
      });

    expect(res.statusCode).toBe(200);
    expect(res.body.success).toBe(true);

    expect(sendMail).toHaveBeenCalledWith(
      expect.objectContaining({
        subject: 'Purchase Order Update: ORDER-001'
      })
    );
  });

  test('Handles order alert failure', async () => {
    sendMail.mockRejectedValueOnce(
      new Error('SMTP unavailable')
    );

    const res = await request(app)
      .post('/api/notifications/order-alert')
      .send({
        orderNumber: 'ORDER-001',
        supplier: 'Test Supplier',
        status: 'FAILED'
      });

    expect(res.statusCode).toBe(500);
  });

  test('Notification route health returns UP', async () => {
    const res = await request(app)
      .get('/api/notifications/health');

    expect(res.statusCode).toBe(200);
    expect(res.body.status).toBe('UP');
  });

});
