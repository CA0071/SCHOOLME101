/**
 * POST /api/webhooks/yoco
 * Handle Yoco payment events — renewals, cancellations, failures.
 */

module.exports = async function handler(req, res) {
  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'Method not allowed' });
  }

  try {
    const event = req.body;
    const eventType = event.type;

    console.log(`Yoco webhook received: ${eventType}`);

    const { Pool } = require('pg');
    const pool = new Pool({ connectionString: process.env.DATABASE_URL });

    try {
      switch (eventType) {
        case 'payment.succeeded': {
          console.log('Yoco payment succeeded:', event.payload?.id);
          // Subscription already activated during charge
          break;
        }

        case 'payment.failed': {
          const chargeId = event.payload?.id;
          if (chargeId) {
            await pool.query(
              `UPDATE subscriptions SET status = 'payment_failed' WHERE payment_ref = $1`,
              [chargeId]
            );
          }
          break;
        }

        case 'refund.succeeded': {
          const chargeId = event.payload?.chargeId;
          if (chargeId) {
            await pool.query(
              `UPDATE subscriptions SET status = 'refunded' WHERE payment_ref = $1`,
              [chargeId]
            );
          }
          break;
        }

        default:
          console.log(`Unhandled Yoco event: ${eventType}`);
      }
    } finally {
      await pool.end();
    }

    return res.status(200).json({ received: true });
  } catch (error) {
    console.error('Yoco webhook error:', error);
    return res.status(500).json({ error: 'Webhook processing failed' });
  }
};
