/**
 * POST /api/webhooks/paypal
 * Handle PayPal subscription renewals, cancellations, and payment failures.
 */

module.exports = async function handler(req, res) {
  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'Method not allowed' });
  }

  try {
    const event = req.body;
    const eventType = event.event_type;

    console.log(`PayPal webhook received: ${eventType}`);

    const { Pool } = require('pg');
    const pool = new Pool({ connectionString: process.env.DATABASE_URL });

    try {
      switch (eventType) {
        case 'PAYMENT.CAPTURE.COMPLETED': {
          // Payment successful — subscription already activated during capture
          console.log('Payment captured:', event.resource?.id);
          break;
        }

        case 'PAYMENT.CAPTURE.DENIED':
        case 'PAYMENT.CAPTURE.REFUNDED': {
          // Payment failed or refunded — deactivate subscription
          const paymentRef = event.resource?.id;
          if (paymentRef) {
            await pool.query(
              `UPDATE subscriptions SET status = 'cancelled' WHERE payment_ref = $1`,
              [paymentRef]
            );
          }
          break;
        }

        case 'BILLING.SUBSCRIPTION.CANCELLED':
        case 'BILLING.SUBSCRIPTION.EXPIRED': {
          const subscriptionId = event.resource?.id;
          if (subscriptionId) {
            await pool.query(
              `UPDATE subscriptions SET status = 'cancelled' WHERE payment_ref = $1`,
              [subscriptionId]
            );
          }
          break;
        }

        default:
          console.log(`Unhandled PayPal event: ${eventType}`);
      }
    } finally {
      await pool.end();
    }

    return res.status(200).json({ received: true });
  } catch (error) {
    console.error('PayPal webhook error:', error);
    return res.status(500).json({ error: 'Webhook processing failed' });
  }
};
