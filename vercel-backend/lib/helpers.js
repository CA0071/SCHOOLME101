/**
 * Shared helper functions for Grade Master Africa backend
 */

const jwt = require('jsonwebtoken');

const JWT_SECRET = process.env.JWT_SECRET || 'grade-master-africa-secret-key';

/**
 * Verify JWT token from Authorization header
 */
function verifyToken(req) {
  const authHeader = req.headers.authorization;
  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return null;
  }
  try {
    const token = authHeader.split(' ')[1];
    return jwt.verify(token, JWT_SECRET);
  } catch (e) {
    return null;
  }
}

/**
 * Generate JWT token for user
 */
function generateToken(userId, email) {
  return jwt.sign({ userId, email }, JWT_SECRET, { expiresIn: '30d' });
}

/**
 * Get user subscription from database
 */
async function getSubscription(userId) {
  const { Pool } = require('pg');
  const pool = new Pool({ connectionString: process.env.DATABASE_URL });

  try {
    const result = await pool.query(
      `SELECT tier, end_date, status FROM subscriptions 
       WHERE user_id = $1 AND status = 'active' AND end_date > NOW()
       ORDER BY end_date DESC LIMIT 1`,
      [userId]
    );
    if (result.rows.length > 0) {
      return result.rows[0];
    }
    return { tier: 'free', end_date: null, status: 'free' };
  } catch (e) {
    console.error('getSubscription error:', e);
    return { tier: 'free', end_date: null, status: 'free' };
  } finally {
    await pool.end();
  }
}

/**
 * Increment daily usage counter
 */
async function incrementUsage(userId) {
  const { Pool } = require('pg');
  const pool = new Pool({ connectionString: process.env.DATABASE_URL });
  const today = new Date().toISOString().split('T')[0];

  try {
    await pool.query(
      `INSERT INTO usage (user_id, date, questions_count)
       VALUES ($1, $2, 1)
       ON CONFLICT (user_id, date)
       DO UPDATE SET questions_count = usage.questions_count + 1`,
      [userId, today]
    );
  } catch (e) {
    console.error('incrementUsage error:', e);
  } finally {
    await pool.end();
  }
}

/**
 * Activate subscription in database
 */
async function activateSubscription(userId, tier, paymentMethod, paymentRef) {
  const { Pool } = require('pg');
  const pool = new Pool({ connectionString: process.env.DATABASE_URL });

  const startDate = new Date();
  const endDate = new Date();
  endDate.setMonth(endDate.getMonth() + 1);

  try {
    await pool.query(
      `INSERT INTO subscriptions (user_id, tier, start_date, end_date, payment_method, payment_ref, status)
       VALUES ($1, $2, $3, $4, $5, $6, 'active')
       ON CONFLICT (user_id)
       DO UPDATE SET tier = $2, start_date = $3, end_date = $4, payment_method = $5, payment_ref = $6, status = 'active'`,
      [userId, tier, startDate, endDate, paymentMethod, paymentRef]
    );
    return { success: true, tier, expiresAt: endDate.toISOString() };
  } catch (e) {
    console.error('activateSubscription error:', e);
    return { success: false, error: e.message };
  } finally {
    await pool.end();
  }
}

module.exports = {
  verifyToken,
  generateToken,
  getSubscription,
  incrementUsage,
  activateSubscription,
};
