/**
 * GET /api/subscription/status
 * Query: ?userId=xxx
 * Returns: { tier, expiresAt, questionsRemaining }
 */

const { getSubscription } = require('../../lib/helpers');

const DAILY_LIMITS = {
  free: 5,
  bronze: 100,
  gold: -1,
  diamond: -1,
};

module.exports = async function handler(req, res) {
  if (req.method !== 'GET') {
    return res.status(405).json({ error: 'Method not allowed' });
  }

  try {
    const userId = req.query.userId;

    if (!userId) {
      return res.status(400).json({ error: 'userId query parameter required' });
    }

    const subscription = await getSubscription(userId);
    const tier = subscription.tier || 'free';
    const dailyLimit = DAILY_LIMITS[tier];

    // Get today's usage
    const { Pool } = require('pg');
    const pool = new Pool({ connectionString: process.env.DATABASE_URL });
    const today = new Date().toISOString().split('T')[0];

    let questionsUsed = 0;
    try {
      const result = await pool.query(
        'SELECT questions_count FROM usage WHERE user_id = $1 AND date = $2',
        [userId, today]
      );
      questionsUsed = result.rows[0]?.questions_count || 0;
    } catch (e) {
      // Database might not be set up yet
    } finally {
      await pool.end();
    }

    const questionsRemaining = dailyLimit === -1 ? -1 : Math.max(0, dailyLimit - questionsUsed);

    return res.status(200).json({
      tier,
      expiresAt: subscription.end_date || null,
      questionsRemaining,
      questionsUsed,
      dailyLimit,
    });
  } catch (error) {
    console.error('Subscription status error:', error);
    return res.status(500).json({ error: 'Internal server error' });
  }
};
