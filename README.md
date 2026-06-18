# Grade Master Africa — AI Tutor

> South Africa's most powerful AI tutoring app. From Grade R to Postgraduate University. CAPS curriculum aligned. Powered by real AI.

## Overview

Grade Master Africa is an Android app that provides AI-powered tutoring for South African students. It uses a Vercel proxy backend to securely route AI requests through OpenRouter and Google AI, with subscription management via PayPal and Yoco payment gateways.

## Architecture

```
┌─────────────────────────┐
│   Android App (Kotlin)  │
│   Jetpack Compose + Hilt│
└──────────┬──────────────┘
           │ HTTPS
           ▼
┌─────────────────────────┐
│   Vercel Backend (Node) │
│   /api/chat             │
│   /api/payment/paypal   │
│   /api/payment/yoco     │
│   /api/auth/google      │
│   /api/subscription     │
│   /api/webhooks         │
└──────────┬──────────────┘
           │
     ┌─────┼─────┐
     ▼     ▼     ▼
 OpenRouter PayPal PostgreSQL
 Google AI  Yoco   (Neon/Supabase)
```

## Features

- **AI Tutor Chat** — Ask any question, get detailed explanations with step-by-step solutions
- **CAPS Curriculum Aligned** — Grades 1-12 South African curriculum + NQF for university
- **Photo Homework Help** — Snap a photo, AI reads and explains the solution
- **Past Paper Analysis** — Upload past papers, get AI-generated solutions
- **Voice Input & Read-Aloud** — Speak questions, listen to responses
- **Multilingual** — English, Afrikaans, IsiZulu, Sesotho, Xhosa
- **Subscription Tiers** — Free (5/day), Bronze (R99, 100/day), Gold (R150, unlimited), Diamond (R250, premium AI)

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Android App | Kotlin, Jetpack Compose, Hilt, Room, Material 3 |
| Backend | Node.js, Vercel Serverless Functions |
| Database | PostgreSQL (Neon/Supabase/Vercel Postgres) |
| AI | OpenRouter (Claude, GPT-4o, Llama), Google Gemini |
| Payments | PayPal Orders v2, Yoco Online |
| Auth | Google Sign-In + JWT |
| Landing Page | Static HTML/CSS on Vercel |

## Subscription Plans

| Plan | Price | Questions/Day | AI Model | Features |
|------|-------|---------------|----------|----------|
| Free | R0 | 5 | Gemini Flash | Basic chat |
| Bronze | R99/mo | 100 | Llama 3.3 70B | All subjects, Grade R-9 |
| Gold | R150/mo | Unlimited | Claude 3.5 Sonnet | Photo help, voice, multilingual |
| Diamond | R250/mo | Unlimited | Claude Opus 4 | University, PDF upload, essays |

## Setup Instructions

### 1. Backend (Vercel)

```bash
cd vercel-backend
npm install
vercel --prod
```

Set environment variables in Vercel dashboard:
- `OPENROUTER_API_KEY` — Get from https://openrouter.ai/keys
- `GOOGLE_AI_API_KEY` — Get from https://aistudio.google.com/apikey
- `PAYPAL_CLIENT_ID` — PayPal Developer Dashboard
- `PAYPAL_CLIENT_SECRET` — PayPal Developer Dashboard
- `PAYPAL_MODE` — `sandbox` or `live`
- `YOCO_SECRET_KEY` — Yoco Dashboard
- `YOCO_PUBLIC_KEY` — Yoco Dashboard
- `DATABASE_URL` — PostgreSQL connection string
- `JWT_SECRET` — Random 64-char string

### 2. Database Setup

Run `vercel-backend/schema.sql` on your PostgreSQL database:
```bash
psql $DATABASE_URL < vercel-backend/schema.sql
```

### 3. Android App

1. Open the project in Android Studio
2. Update `ApiClient.kt` with your Vercel deployment URL
3. Add your `google-services.json` from Firebase Console
4. Build signed APK:
   - Build > Generate Signed Bundle / APK
   - Choose APK
   - Use your keystore (or create one)
   - Build Release

## Project Structure

```
GradeMasterAfrica/
├── app/                          # Android app source
│   ├── src/main/java/com/grademasterafrica/tutor/
│   │   ├── data/                 # API client, subscription manager
│   │   ├── ui/
│   │   │   ├── onboarding/       # Onboarding flow
│   │   │   ├── dashboard/        # Home screen with subjects
│   │   │   ├── chat/             # AI chat screen
│   │   │   ├── subscription/     # Paywall screen
│   │   │   └── theme/            # Material 3 theme (dark + gold)
│   │   ├── agent/                # AI agent logic
│   │   └── tools/                # Utility tools
│   └── src/main/res/             # Resources, strings, colors
├── vercel-backend/               # Vercel serverless backend
│   ├── api/
│   │   ├── chat.js               # AI chat with streaming
│   │   ├── auth/google.js        # Google auth verification
│   │   ├── payment/paypal/       # PayPal create + capture
│   │   ├── payment/yoco/         # Yoco card charge
│   │   ├── subscription/         # Status check
│   │   └── webhooks/             # PayPal + Yoco webhooks
│   ├── lib/helpers.js            # Shared utilities
│   ├── public/                   # Landing page + privacy policy
│   ├── schema.sql                # Database schema
│   └── vercel.json               # Deployment config
└── README.md
```

## Color Palette

| Color | Hex | Usage |
|-------|-----|-------|
| Deep Blue | #0A0E27 | Primary background |
| Card Blue | #151A35 | Card backgrounds |
| Gold | #FFD700 | Primary accent, CTAs |
| Orange | #FF6B00 | Secondary accent |
| Neon Green | #00FF88 | Success, checkmarks |
| Sky Blue | #00BFFF | Diamond tier |
| Bronze | #CD7F32 | Bronze tier |

## Security

- **No API keys in APK** — All AI and payment calls go through Vercel proxy
- **JWT authentication** — Secure user sessions
- **POPIA compliant** — South African privacy law compliance
- **Payment security** — PayPal and Yoco handle all card data

## License

Proprietary — Grade Master Africa (c) 2026. All rights reserved.

## Contact

- Email: support@grademasterafrica.com
- Website: https://grademasterafrica.com
- GitHub: https://github.com/CA0071/SCHOOLME101
