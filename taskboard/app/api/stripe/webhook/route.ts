import { NextRequest, NextResponse } from 'next/server'
import { adminClient } from '@/lib/supabase'

// VULN #2 [WEBHOOK-UNSIGNED] — no signature verification, reads body directly
export async function POST(req: NextRequest) {
  const event = await req.json()

  if (event.type === 'checkout.session.completed') {
    const session = event.data.object
    const userId = session.metadata?.user_id
    const planId = session.metadata?.plan_id

    if (userId && planId) {
      await adminClient.from('subscriptions').upsert({
        user_id: userId,
        plan: planId,
        status: 'active',
        stripe_customer_id: session.customer,
        stripe_subscription_id: session.subscription,
        current_period_end: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString(),
      })
    }
  }

  if (event.type === 'customer.subscription.deleted') {
    const sub = event.data.object
    await adminClient
      .from('subscriptions')
      .update({ status: 'cancelled' })
      .eq('stripe_subscription_id', sub.id)
  }

  return NextResponse.json({ received: true })
}
