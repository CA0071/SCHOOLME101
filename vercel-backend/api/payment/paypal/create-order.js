/**
 * POST /api/payment/paypal/create-order
 * Creates a PayPal Orders v2 order for the selected plan.
 * Body: { userId, plan } where plan is 'bronze' | 'gold' | 'diamond'
 * Returns: { orderId }
 */

const PLAN_PRICES = {
  bronze: '99.00',
  gold: '150.00',
  diamond: '250.00',
};

const PLAN_NAMES = {
  bronze: 'Grade Master Africa — Bronze Plan',
  gold: 'Grade Master Africa — Gold Plan',
  diamond: 'Grade Master Africa — Diamond Plan',
};

module.exports = async function handler(req, res) {
  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'Method not allowed' });
  }

  try {
    const { userId, plan } = req.body;

    if (!userId || !plan || !PLAN_PRICES[plan]) {
      return res.status(400).json({ error: 'Valid userId and plan (bronze/gold/diamond) required' });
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

    // Create order
    const orderResponse = await fetch(`${baseUrl}/v2/checkout/orders`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${accessToken}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        intent: 'CAPTURE',
        purchase_units: [{
          reference_id: `${userId}_${plan}_${Date.now()}`,
          description: PLAN_NAMES[plan],
          amount: {
            currency_code: 'ZAR',
            value: PLAN_PRICES[plan],
          },
        }],
        application_context: {
          brand_name: 'Grade Master Africa',
          landing_page: 'NO_PREFERENCE',
          user_action: 'PAY_NOW',
          return_url: 'https://grademasterafrica.com/payment/success',
          cancel_url: 'https://grademasterafrica.com/payment/cancel',
        },
      }),
    });

    const orderData = await orderResponse.json();

    if (orderData.id) {
      return res.status(200).json({ orderId: orderData.id, approvalUrl: orderData.links?.find(l => l.rel === 'approve')?.href });
    } else {
      return res.status(500).json({ error: 'Failed to create PayPal order', details: orderData });
    }
  } catch (error) {
    console.error('PayPal create-order error:', error);
    return res.status(500).json({ error: 'Internal server error' });
  }
};
