/**
 * POST /api/payment/paypal/capture-order
 * Captures the PayPal payment and activates subscription.
 * Body: { orderId, userId, plan }
 * Returns: { success, subscriptionTier, expiresAt }
 */

const { activateSubscription } = require('../../../lib/helpers');

module.exports = async function handler(req, res) {
  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'Method not allowed' });
  }

  try {
    const { orderId, userId, plan } = req.body;

    if (!orderId || !userId || !plan) {
      return res.status(400).json({ error: 'orderId, userId, and plan required' });
    }

    const clientId = process.env.PAYPAL_CLIENT_ID;
    const clientSecret = process.env.PAYPAL_CLIENT_SECRET;
    const mode = process.env.PAYPAL_MODE || 'sandbox';
    const baseUrl = mode === 'live'
      ? 'https://api-m.paypal.com'
      : 'https://api-m.sandbox.paypal.com';

    // Get access token
    const authResponse = await fetch(`${baseUrl}/v1/oauth2/token`, {
      method: 'POST',
      headers: {
        'Authorization': `Basic ${Buffer.from(`${clientId}:${clientSecret}`).toString('base64')}`,
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      body: 'grant_type=client_credentials',
    });

    const authData = await authResponse.json();
    const accessToken = authData.access_token;

    // Capture the order
    const captureResponse = await fetch(`${baseUrl}/v2/checkout/orders/${orderId}/capture`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${accessToken}`,
        'Content-Type': 'application/json',
      },
    });

    const captureData = await captureResponse.json();

    if (captureData.status === 'COMPLETED') {
      // Activate subscription in database
      const result = await activateSubscription(userId, plan, 'paypal', orderId);
      return res.status(200).json({
        success: true,
        subscriptionTier: plan,
        expiresAt: result.expiresAt,
        paypalOrderId: orderId,
      });
    } else {
      return res.status(400).json({
        success: false,
        error: 'Payment not completed',
        status: captureData.status,
      });
    }
  } catch (error) {
    console.error('PayPal capture-order error:', error);
    return res.status(500).json({ error: 'Internal server error' });
  }
};
