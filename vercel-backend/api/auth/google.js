/**
 * POST /api/auth/google
 * Verify Google ID token, create or return user record.
 * Body: { idToken }
 * Returns: { userId, token, email, name }
 */

const { generateToken } = require('../../lib/helpers');

module.exports = async function handler(req, res) {
  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'Method not allowed' });
  }

  try {
    const { idToken } = req.body;

    if (!idToken) {
      return res.status(400).json({ error: 'idToken required' });
    }

    // Verify Google ID token
    const googleResponse = await fetch(
      `https://oauth2.googleapis.com/tokeninfo?id_token=${idToken}`
    );

    if (!googleResponse.ok) {
      return res.status(401).json({ error: 'Invalid Google ID token' });
    }

    const googleData = await googleResponse.json();
    const { sub: googleId, email, name, picture } = googleData;

    // Create or get user from database
    const { Pool } = require('pg');
    const pool = new Pool({ connectionString: process.env.DATABASE_URL });

    try {
      // Upsert user
      const result = await pool.query(
        `INSERT INTO users (email, name, google_id, avatar_url, created_at)
         VALUES ($1, $2, $3, $4, NOW())
         ON CONFLICT (google_id)
         DO UPDATE SET name = $2, avatar_url = $4
         RETURNING id, email, name`,
        [email, name, googleId, picture]
      );

      const user = result.rows[0];
      const token = generateToken(user.id, user.email);

      return res.status(200).json({
        userId: user.id,
        token,
        email: user.email,
        name: user.name,
      });
    } finally {
      await pool.end();
    }
  } catch (error) {
    console.error('Google auth error:', error);
    return res.status(500).json({ error: 'Internal server error' });
  }
};
