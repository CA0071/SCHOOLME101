/**
 * POST /api/payment/yoco/charge
 * Accepts Yoco token from app, charges card via Yoco API, activates subscription.
 * Body: { token, userId, plan, amountInCents }
 * Returns: { success, subscriptionTier, expiresAt }
 */

const { activateSubscription } = require('../../../lib/helpers');

const PLAN_AMOUNTS = {
  bronze: 9900,   // R99.00 in cents
  gold: 15000,    // R150.00 in cents
  diamond: 25000, // R250.00 in cents
};

module.exports = async function handler(req, res) {
  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'Method not allowed' });
  }

  try {
    const { token, userId, plan } = req.body;

    if (!token || !userId || !plan || !PLAN_AMOUNTS[plan]) {
      return res.status(400).json({ error: 'token, userId, and valid plan required' });
    }

    const secretKey = process.env.YOCO_SECRET_KEY;
    const amountInCents = PLAN_AMOUNTS[plan];

    // Charge via Yoco API
    const chargeResponse = await fetch('https://online.yoco.com/v1/charges/', {
      method: 'POST',
      headers: {
        'X-Auth-Secret-Key': secretKey,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        token,
        amountInCents,
        currency: 'ZAR',
        metadata: {
          userId,
          plan,
          app: 'Grade Master Africa',
        },
      }),
    });

    const chargeData = await chargeResponse.json();

    if (chargeData.status === 'successful') {
      // Activate subscription in database
      const result = await activateSubscription(userId, plan, 'yoco', chargeData.id);
      return res.status(200).json({
        success: true,
        subscriptionTier: plan,
        expiresAt: result.expiresAt,
        chargeId: chargeData.id,
      });
    } else {
      return res.status(400).json({
        success: false,
        error: 'Payment failed',
        message: chargeData.errorMessage || 'Card charge was not successful',
      });
    }
  } catch (error) {
    console.error('Yoco charge error:', error);
    return res.status(500).json({ error: 'Internal server error' });
  }
};
