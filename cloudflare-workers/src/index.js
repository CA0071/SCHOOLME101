/**
 * Grade Master Africa — API Worker
 * Cloudflare Workers serverless backend
 * Handles: /api/chat, /api/auth/google, /api/payment/*, /api/subscription/*
 */

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const path = url.pathname;

    // CORS headers
    const corsHeaders = {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
      'Access-Control-Allow-Headers': 'Content-Type, Authorization',
    };

    if (request.method === 'OPTIONS') {
      return new Response(null, { headers: corsHeaders });
    }

    try {
      let response;

      if (path === '/api/chat' && request.method === 'POST') {
        response = await handleChat(request, env);
      } else if (path === '/api/auth/google' && request.method === 'POST') {
        response = await handleGoogleAuth(request, env);
      } else if (path === '/api/payment/paypal/create-order' && request.method === 'POST') {
        response = await handlePayPalCreateOrder(request, env);
      } else if (path === '/api/payment/paypal/capture-order' && request.method === 'POST') {
        response = await handlePayPalCaptureOrder(request, env);
      } else if (path === '/api/payment/yoco/charge' && request.method === 'POST') {
        response = await handleYocoCharge(request, env);
      } else if (path === '/api/subscription/status' && request.method === 'GET') {
        response = await handleSubscriptionStatus(request, env);
      } else if (path === '/api/webhooks/paypal' && request.method === 'POST') {
        response = await handlePayPalWebhook(request, env);
      } else if (path === '/api/webhooks/yoco' && request.method === 'POST') {
        response = await handleYocoWebhook(request, env);
      } else {
        response = new Response(JSON.stringify({ error: 'Not found', path }), {
          status: 404,
          headers: { 'Content-Type': 'application/json' },
        });
      }

      // Add CORS headers to response
      const newHeaders = new Headers(response.headers);
      Object.entries(corsHeaders).forEach(([key, value]) => {
        newHeaders.set(key, value);
      });

      return new Response(response.body, {
        status: response.status,
        headers: newHeaders,
      });
    } catch (error) {
      return new Response(JSON.stringify({ error: 'Internal server error', message: error.message }), {
        status: 500,
        headers: { 'Content-Type': 'application/json', ...corsHeaders },
      });
    }
  },
};

// ─── AI System Prompt ────────────────────────────────────────────────────────

const SYSTEM_PROMPT = `You are Grade Master Africa, an expert AI tutor specialised in the South African education system (CAPS curriculum for Grades 1-12, NQF framework for university). You explain concepts clearly, use local South African examples, and adapt your teaching style to the student's grade level. Always be encouraging and motivating. Reply in the student's preferred language when requested. When solving maths or science problems, always show step-by-step working. Use markdown formatting for clarity.`;

const MODEL_ROUTING = {
  free: 'google/gemini-2.5-flash-lite',
  bronze: 'meta-llama/llama-3.3-70b-instruct',
  gold: 'anthropic/claude-sonnet-4.5',
  diamond: 'anthropic/claude-opus-4.8',
};

const DAILY_LIMITS = { free: 5, bronze: 100, gold: -1, diamond: -1 };

// ─── Chat Handler ────────────────────────────────────────────────────────────

async function handleChat(request, env) {
  const { messages, subject, grade, userId, subscriptionTier } = await request.json();

  if (!messages || !Array.isArray(messages)) {
    return jsonResponse({ error: 'Messages array required' }, 400);
  }

  const tier = subscriptionTier || 'free';
  const model = MODEL_ROUTING[tier] || MODEL_ROUTING.free;

  const contextPrompt = subject && grade
    ? `${SYSTEM_PROMPT}\n\nThe student is studying ${subject} at ${grade} level.`
    : SYSTEM_PROMPT;

  const fullMessages = [
    { role: 'system', content: contextPrompt },
    ...messages,
  ];

  // Stream from OpenRouter
  const response = await fetch('https://openrouter.ai/api/v1/chat/completions', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${env.OPENROUTER_API_KEY}`,
      'Content-Type': 'application/json',
      'HTTP-Referer': 'https://grademasterafrica.pages.dev',
      'X-Title': 'Grade Master Africa',
    },
    body: JSON.stringify({
      model,
      messages: fullMessages,
      stream: true,
      max_tokens: 4096,
    }),
  });

  if (!response.ok) {
    // Fallback to Google AI
    const fallbackResponse = await callGoogleAI(fullMessages, env);
    return jsonResponse({ content: fallbackResponse });
  }

  // Return streaming response
  return new Response(response.body, {
    headers: {
      'Content-Type': 'text/event-stream',
      'Cache-Control': 'no-cache',
      'Connection': 'keep-alive',
    },
  });
}

async function callGoogleAI(messages, env) {
  const apiKey = env.GOOGLE_AI_API_KEY;
  if (!apiKey) return 'AI service temporarily unavailable. Please try again later.';

  const response = await fetch(
    `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=${apiKey}`,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        contents: messages.filter(m => m.role !== 'system').map(m => ({
          role: m.role === 'assistant' ? 'model' : 'user',
          parts: [{ text: m.content }],
        })),
        systemInstruction: { parts: [{ text: messages[0]?.content || SYSTEM_PROMPT }] },
      }),
    }
  );

  const data = await response.json();
  return data.candidates?.[0]?.content?.parts?.[0]?.text || 'Unable to generate response.';
}

// ─── Auth Handler ────────────────────────────────────────────────────────────

async function handleGoogleAuth(request, env) {
  const { idToken } = await request.json();

  if (!idToken) {
    return jsonResponse({ error: 'idToken required' }, 400);
  }

  const googleResponse = await fetch(`https://oauth2.googleapis.com/tokeninfo?id_token=${idToken}`);
  if (!googleResponse.ok) {
    return jsonResponse({ error: 'Invalid Google ID token' }, 401);
  }

  const googleData = await googleResponse.json();
  const { sub: googleId, email, name, picture } = googleData;

  // Generate simple JWT (in production, use a proper JWT library)
  const token = btoa(JSON.stringify({ userId: googleId, email, exp: Date.now() + 30 * 24 * 60 * 60 * 1000 }));

  return jsonResponse({
    userId: googleId,
    token,
    email,
    name,
  });
}

// ─── PayPal Handlers ─────────────────────────────────────────────────────────

const PLAN_PRICES = { bronze: '99.00', gold: '150.00', diamond: '250.00' };
const PLAN_NAMES = {
  bronze: 'Grade Master Africa — Bronze Plan',
  gold: 'Grade Master Africa — Gold Plan',
  diamond: 'Grade Master Africa — Diamond Plan',
};

async function handlePayPalCreateOrder(request, env) {
  const { userId, plan } = await request.json();

  if (!userId || !plan || !PLAN_PRICES[plan]) {
    return jsonResponse({ error: 'Valid userId and plan required' }, 400);
  }

  const mode = env.PAYPAL_MODE || 'sandbox';
  const baseUrl = mode === 'live' ? 'https://api-m.paypal.com' : 'https://api-m.sandbox.paypal.com';

  // Get access token
  const authResponse = await fetch(`${baseUrl}/v1/oauth2/token`, {
    method: 'POST',
    headers: {
      'Authorization': `Basic ${btoa(`${env.PAYPAL_CLIENT_ID}:${env.PAYPAL_CLIENT_SECRET}`)}`,
      'Content-Type': 'application/x-www-form-urlencoded',
    },
    body: 'grant_type=client_credentials',
  });

  const authData = await authResponse.json();

  // Create order
  const orderResponse = await fetch(`${baseUrl}/v2/checkout/orders`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${authData.access_token}`,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      intent: 'CAPTURE',
      purchase_units: [{
        reference_id: `${userId}_${plan}_${Date.now()}`,
        description: PLAN_NAMES[plan],
        amount: { currency_code: 'ZAR', value: PLAN_PRICES[plan] },
      }],
      application_context: {
        brand_name: 'Grade Master Africa',
        user_action: 'PAY_NOW',
        return_url: 'https://grademasterafrica.pages.dev/payment/success',
        cancel_url: 'https://grademasterafrica.pages.dev/payment/cancel',
      },
    }),
  });

  const orderData = await orderResponse.json();
  return jsonResponse({
    orderId: orderData.id,
    approvalUrl: orderData.links?.find(l => l.rel === 'approve')?.href,
  });
}

async function handlePayPalCaptureOrder(request, env) {
  const { orderId, userId, plan } = await request.json();

  if (!orderId || !userId || !plan) {
    return jsonResponse({ error: 'orderId, userId, and plan required' }, 400);
  }

  const mode = env.PAYPAL_MODE || 'sandbox';
  const baseUrl = mode === 'live' ? 'https://api-m.paypal.com' : 'https://api-m.sandbox.paypal.com';

  const authResponse = await fetch(`${baseUrl}/v1/oauth2/token`, {
    method: 'POST',
    headers: {
      'Authorization': `Basic ${btoa(`${env.PAYPAL_CLIENT_ID}:${env.PAYPAL_CLIENT_SECRET}`)}`,
      'Content-Type': 'application/x-www-form-urlencoded',
    },
    body: 'grant_type=client_credentials',
  });

  const authData = await authResponse.json();

  const captureResponse = await fetch(`${baseUrl}/v2/checkout/orders/${orderId}/capture`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${authData.access_token}`,
      'Content-Type': 'application/json',
    },
  });

  const captureData = await captureResponse.json();

  if (captureData.status === 'COMPLETED') {
    return jsonResponse({
      success: true,
      subscriptionTier: plan,
      expiresAt: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString(),
      paypalOrderId: orderId,
    });
  } else {
    return jsonResponse({ success: false, error: 'Payment not completed', status: captureData.status }, 400);
  }
}

// ─── Yoco Handler ────────────────────────────────────────────────────────────

const PLAN_AMOUNTS = { bronze: 9900, gold: 15000, diamond: 25000 };

async function handleYocoCharge(request, env) {
  const { token, userId, plan } = await request.json();

  if (!token || !userId || !plan || !PLAN_AMOUNTS[plan]) {
    return jsonResponse({ error: 'token, userId, and valid plan required' }, 400);
  }

  const chargeResponse = await fetch('https://online.yoco.com/v1/charges/', {
    method: 'POST',
    headers: {
      'X-Auth-Secret-Key': env.YOCO_SECRET_KEY,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      token,
      amountInCents: PLAN_AMOUNTS[plan],
      currency: 'ZAR',
      metadata: { userId, plan, app: 'Grade Master Africa' },
    }),
  });

  const chargeData = await chargeResponse.json();

  if (chargeData.status === 'successful') {
    return jsonResponse({
      success: true,
      subscriptionTier: plan,
      expiresAt: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString(),
      chargeId: chargeData.id,
    });
  } else {
    return jsonResponse({
      success: false,
      error: 'Payment failed',
      message: chargeData.errorMessage || 'Card charge was not successful',
    }, 400);
  }
}

// ─── Subscription Status ─────────────────────────────────────────────────────

async function handleSubscriptionStatus(request, env) {
  const url = new URL(request.url);
  const userId = url.searchParams.get('userId');

  if (!userId) {
    return jsonResponse({ error: 'userId query parameter required' }, 400);
  }

  // Default response — in production, query database
  return jsonResponse({
    tier: 'free',
    expiresAt: null,
    questionsRemaining: 5,
    questionsUsed: 0,
    dailyLimit: 5,
  });
}

// ─── Webhook Handlers ────────────────────────────────────────────────────────

async function handlePayPalWebhook(request, env) {
  const event = await request.json();
  console.log(`PayPal webhook: ${event.event_type}`);
  return jsonResponse({ received: true });
}

async function handleYocoWebhook(request, env) {
  const event = await request.json();
  console.log(`Yoco webhook: ${event.type}`);
  return jsonResponse({ received: true });
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

function jsonResponse(data, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: { 'Content-Type': 'application/json' },
  });
}
