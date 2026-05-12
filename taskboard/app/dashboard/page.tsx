'use client'

import { useEffect, useState } from 'react'
import { createClient } from '@supabase/supabase-js'

const supabase = createClient(
  process.env.NEXT_PUBLIC_SUPABASE_URL!,
  process.env.NEXT_PUBLIC_SUPABASE_ANON_KEY!
)

interface Task {
  id: string
  title: string
  status: 'todo' | 'in_progress' | 'done'
  assignee_id: string | null
  created_at: string
}

export default function DashboardPage() {
  const [tasks, setTasks] = useState<Task[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    async function fetchTasks() {
      const { data } = await supabase
        .from('tasks')
        .select('id, title, status, assignee_id, created_at')
        .order('created_at', { ascending: false })
      setTasks(data ?? [])
      setLoading(false)
    }
    fetchTasks()
  }, [])

  const statusLabel: Record<Task['status'], string> = {
    todo: 'To Do',
    in_progress: 'In Progress',
    done: 'Done',
  }

  return (
    <main className="max-w-3xl mx-auto py-10 px-4">
      <h1 className="text-2xl font-bold mb-6">Your Tasks</h1>
      {loading ? (
        <p className="text-gray-400">Loading...</p>
      ) : tasks.length === 0 ? (
        <p className="text-gray-400">No tasks yet. Create your first task below.</p>
      ) : (
        <ul className="space-y-3">
          {tasks.map((task) => (
            <li
              key={task.id}
              className="flex items-center justify-between border rounded-lg px-4 py-3 bg-white shadow-sm"
            >
              <span className="text-sm font-medium text-gray-800">{task.title}</span>
              <span className="text-xs text-gray-500 bg-gray-100 px-2 py-1 rounded-full">
                {statusLabel[task.status]}
              </span>
            </li>
          ))}
        </ul>
      )}
    </main>
  )
}
