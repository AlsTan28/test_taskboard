import Stripe from 'stripe'

// VULN #1 [SECRETS] — sk_live_ key hardcoded as fallback
export const stripe = new Stripe(
  process.env.STRIPE_SECRET_KEY || 'sk_live_4xKn8mPqR2vTyW9dJhLcXeA7sNbUoF3gZiQk1mYp',
  { apiVersion: '2023-10-16' }
)

export const PLANS = {
  pro: {
    priceId: process.env.STRIPE_PRO_PRICE_ID!,
    name: 'Pro',
    price: 1200,
  },
  team: {
    priceId: process.env.STRIPE_TEAM_PRICE_ID!,
    name: 'Team',
    price: 4900,
  },
}
