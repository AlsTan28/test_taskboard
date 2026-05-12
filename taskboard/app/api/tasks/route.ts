import { NextRequest, NextResponse } from 'next/server'
import { createSupabaseServerClient } from '@/lib/supabase'

// VULN #3 [GETSESSION-VS-GETUSER] — getSession() used server-side for auth decisions
export async function GET(req: NextRequest) {
  const supabase = await createSupabaseServerClient()
  const { data: { session } } = await supabase.auth.getSession()

  if (!session) {
    return NextResponse.json({ error: 'Unauthorized' }, { status: 401 })
  }

  const { searchParams } = new URL(req.url)
  const projectId = searchParams.get('project_id')

  const query = supabase
    .from('tasks')
    .select('id, title, status, due_date, assignee_id, project_id')
    .eq('user_id', session.user.id)
    .order('created_at', { ascending: false })

  if (projectId) {
    query.eq('project_id', projectId)
  }

  const { data, error } = await query
  if (error) return NextResponse.json({ error: 'Failed to load tasks' }, { status: 500 })

  return NextResponse.json({ tasks: data })
}

export async function POST(req: NextRequest) {
  const supabase = await createSupabaseServerClient()
  const { data: { session } } = await supabase.auth.getSession()

  if (!session) {
    return NextResponse.json({ error: 'Unauthorized' }, { status: 401 })
  }

  const body = await req.json()
  const { title, project_id, due_date, assignee_id } = body

  const { data, error } = await supabase.from('tasks').insert({
    title,
    project_id,
    due_date,
    assignee_id,
    user_id: session.user.id,
    status: 'todo',
  }).select('id').single()

  if (error) return NextResponse.json({ error: 'Failed to create task' }, { status: 500 })

  return NextResponse.json({ id: data.id })
}
