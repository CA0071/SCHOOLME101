/**
 * POST /api/chat
 * Main AI chat endpoint with subscription gating and SSE streaming.
 * Body: { messages, model, subject, grade, userId, subscriptionTier }
 * Returns: SSE streaming response
 */

const { verifyToken, getSubscription, incrementUsage } = require('../lib/helpers');

// AI System Prompt for Grade Master Africa
const SYSTEM_PROMPT = `You are Grade Master Africa, an expert AI tutor specialised in the South African education system (CAPS curriculum for Grades 1-12, NQF framework for university). You explain concepts clearly, use local South African examples, and adapt your teaching style to the student's grade level. Always be encouraging and motivating. Reply in the student's preferred language when requested. When solving maths or science problems, always show step-by-step working. Use markdown formatting for clarity.`;

// Model routing by subscription tier
const MODEL_ROUTING = {
  free: 'google/gemini-2.5-flash-lite',
  bronze: 'meta-llama/llama-3.3-70b-instruct',
  gold: 'anthropic/claude-sonnet-4.5',
  diamond: 'anthropic/claude-opus-4.8',
};

// Daily question limits by tier
const DAILY_LIMITS = {
  free: 5,
  bronze: 100,
  gold: -1, // unlimited
  diamond: -1, // unlimited
};

module.exports = async function handler(req, res) {
  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'Method not allowed' });
  }

  try {
    const { messages, subject, grade, userId, subscriptionTier } = req.body;

    if (!messages || !Array.isArray(messages)) {
      return res.status(400).json({ error: 'Messages array required' });
    }

    // Determine tier (default to free)
    const tier = subscriptionTier || 'free';
    const model = MODEL_ROUTING[tier] || MODEL_ROUTING.free;
    const dailyLimit = DAILY_LIMITS[tier];

    // Check usage limits
    if (dailyLimit > 0 && userId) {
      const usage = await getUsageCount(userId);
      if (usage >= dailyLimit) {
        return res.status(429).json({
          error: 'daily_limit_reached',
          message: `You've used your ${dailyLimit} questions for today. Upgrade your plan to continue learning!`,
          limit: dailyLimit,
          used: usage,
        });
      }
    }

    // Build messages with system prompt
    const contextPrompt = subject && grade
      ? `${SYSTEM_PROMPT}\n\nThe student is studying ${subject} at ${grade} level.`
      : SYSTEM_PROMPT;

    const fullMessages = [
      { role: 'system', content: contextPrompt },
      ...messages,
    ];

    // Set up SSE headers
    res.setHeader('Content-Type', 'text/event-stream');
    res.setHeader('Cache-Control', 'no-cache');
    res.setHeader('Connection', 'keep-alive');
    res.setHeader('X-Accel-Buffering', 'no');

    // Call OpenRouter API with streaming
    const response = await fetch('https://openrouter.ai/api/v1/chat/completions', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${process.env.OPENROUTER_API_KEY}`,
        'Content-Type': 'application/json',
        'HTTP-Referer': 'https://grademasterafrica.com',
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
      // Fallback to Google AI if OpenRouter fails
      const googleResponse = await callGoogleAI(fullMessages);
      res.write(`data: ${JSON.stringify({ content: googleResponse })}\n\n`);
      res.write('data: [DONE]\n\n');
      res.end();
      return;
    }

    // Stream the response
    const reader = response.body.getReader();
    const decoder = new TextDecoder();

    while (true) {
      const { done, value } = await reader.read();
      if (done) break;

      const chunk = decoder.decode(value, { stream: true });
      res.write(chunk);
    }

    // Increment usage counter
    if (userId) {
      await incrementUsage(userId);
    }

    res.end();
  } catch (error) {
    console.error('Chat API error:', error);
    if (!res.headersSent) {
      res.status(500).json({ error: 'Internal server error' });
    } else {
      res.write(`data: ${JSON.stringify({ error: 'Stream interrupted' })}\n\n`);
      res.end();
    }
  }
};

async function callGoogleAI(messages) {
  const apiKey = process.env.GOOGLE_AI_API_KEY;
  if (!apiKey) return 'AI service temporarily unavailable. Please try again later.';

  const response = await fetch(
    `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=${apiKey}`,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        contents: messages.map(m => ({
          role: m.role === 'assistant' ? 'model' : 'user',
          parts: [{ text: m.content }],
        })),
      }),
    }
  );

  const data = await response.json();
  return data.candidates?.[0]?.content?.parts?.[0]?.text || 'Unable to generate response.';
}

async function getUsageCount(userId) {
  // Database query to get today's usage count
  const { Pool } = require('pg');
  const pool = new Pool({ connectionString: process.env.DATABASE_URL });
  const today = new Date().toISOString().split('T')[0];

  try {
    const result = await pool.query(
      'SELECT questions_count FROM usage WHERE user_id = $1 AND date = $2',
      [userId, today]
    );
    return result.rows[0]?.questions_count || 0;
  } catch (e) {
    return 0;
  } finally {
    await pool.end();
  }
}
