import { useEffect, useMemo, useState } from 'react'

const API = ''

async function api(path, { token, method = 'GET', body } = {}) {
  const res = await fetch(`${API}${path}`, {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {})
    },
    body: body ? JSON.stringify(body) : undefined
  })
  const text = await res.text()
  const data = text ? JSON.parse(text) : null
  if (!res.ok) throw new Error(data?.message || `Request failed (${res.status})`)
  return data
}

export default function App() {
  const [auth, setAuth] = useState(() => {
    const raw = localStorage.getItem('cop_auth')
    return raw ? JSON.parse(raw) : null
  })
  const [username, setUsername] = useState('admin')
  const [password, setPassword] = useState('admin123')
  const [error, setError] = useState('')
  const [customers, setCustomers] = useState([])
  const [tasks, setTasks] = useState([])
  const [summary, setSummary] = useState(null)
  const [form, setForm] = useState({ name: '', email: '', phone: '', status: 'ACTIVE' })
  const [taskForm, setTaskForm] = useState({ customerId: '', title: '', description: '', status: 'OPEN' })

  const token = auth?.token
  const isAdmin = auth?.role === 'ADMIN'

  const persist = (next) => {
    setAuth(next)
    if (next) localStorage.setItem('cop_auth', JSON.stringify(next))
    else localStorage.removeItem('cop_auth')
  }

  const refresh = async (tok = token) => {
    if (!tok) return
    const [c, t, s] = await Promise.all([
      api('/api/customers', { token: tok }),
      api('/api/tasks', { token: tok }),
      api('/api/ops/summary', { token: tok })
    ])
    setCustomers(c)
    setTasks(t)
    setSummary(s)
    if (c.length && !taskForm.customerId) {
      setTaskForm((f) => ({ ...f, customerId: String(c[0].id) }))
    }
  }

  useEffect(() => {
    if (token) refresh().catch((e) => setError(e.message))
  }, [token])

  const login = async (e) => {
    e.preventDefault()
    setError('')
    try {
      const data = await api('/api/auth/login', {
        method: 'POST',
        body: { username, password }
      })
      persist(data)
    } catch (err) {
      setError(err.message)
    }
  }

  const createCustomer = async (e) => {
    e.preventDefault()
    setError('')
    try {
      await api('/api/customers', { token, method: 'POST', body: form })
      setForm({ name: '', email: '', phone: '', status: 'ACTIVE' })
      await refresh()
    } catch (err) {
      setError(err.message)
    }
  }

  const createTask = async (e) => {
    e.preventDefault()
    setError('')
    try {
      await api('/api/tasks', {
        token,
        method: 'POST',
        body: {
          customerId: Number(taskForm.customerId),
          title: taskForm.title,
          description: taskForm.description,
          status: taskForm.status
        }
      })
      setTaskForm((f) => ({ ...f, title: '', description: '' }))
      await refresh()
    } catch (err) {
      setError(err.message)
    }
  }

  const removeCustomer = async (id) => {
    setError('')
    try {
      await api(`/api/customers/${id}`, { token, method: 'DELETE' })
      await refresh()
    } catch (err) {
      setError(err.message)
    }
  }

  const title = useMemo(
    () => (auth ? `Signed in as ${auth.username} (${auth.role})` : 'Customer Ops Platform'),
    [auth]
  )

  if (!auth) {
    return (
      <div className="wrap">
        <div className="card" style={{ maxWidth: 420, margin: '10vh auto' }}>
          <h1>Customer Ops</h1>
          <p className="muted">Java / Spring Boot + React operations console</p>
          <form className="stack" onSubmit={login}>
            <input value={username} onChange={(e) => setUsername(e.target.value)} placeholder="Username" />
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="Password" />
            <button type="submit">Sign in</button>
          </form>
          <p className="muted" style={{ marginTop: 12 }}>
            Seeded users: admin/admin123 (ADMIN), agent/agent123 (AGENT)
          </p>
          {error && <p className="error">{error}</p>}
        </div>
      </div>
    )
  }

  return (
    <div className="wrap stack">
      <div className="card banner row" style={{ justifyContent: 'space-between' }}>
        <div>
          <h1>{title}</h1>
          <p className="muted">JWT RBAC · Customers · Tasks · Ops summary</p>
        </div>
        <button className="secondary" onClick={() => persist(null)}>Sign out</button>
      </div>

      {summary && (
        <div className="grid">
          <div className="card"><div className="muted">Customers</div><div className="metric">{summary.customers}</div></div>
          <div className="card"><div className="muted">Open</div><div className="metric">{summary.openTasks}</div></div>
          <div className="card"><div className="muted">In Progress</div><div className="metric">{summary.inProgressTasks}</div></div>
          <div className="card"><div className="muted">Done</div><div className="metric">{summary.doneTasks}</div></div>
        </div>
      )}

      <div className="card">
        <h2>Create customer</h2>
        <form className="row" onSubmit={createCustomer}>
          <input required placeholder="Name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
          <input required placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          <input placeholder="Phone" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
          <button type="submit">Add customer</button>
        </form>
      </div>

      <div className="card">
        <h2>Customers</h2>
        <table>
          <thead>
            <tr><th>Name</th><th>Email</th><th>Status</th><th></th></tr>
          </thead>
          <tbody>
            {customers.map((c) => (
              <tr key={c.id}>
                <td>{c.name}</td>
                <td>{c.email}</td>
                <td>{c.status}</td>
                <td>
                  {isAdmin && (
                    <button className="danger" onClick={() => removeCustomer(c.id)}>Delete</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="card">
        <h2>Create task</h2>
        <form className="row" onSubmit={createTask}>
          <select value={taskForm.customerId} onChange={(e) => setTaskForm({ ...taskForm, customerId: e.target.value })}>
            {customers.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
          <input required placeholder="Title" value={taskForm.title} onChange={(e) => setTaskForm({ ...taskForm, title: e.target.value })} />
          <input placeholder="Description" value={taskForm.description} onChange={(e) => setTaskForm({ ...taskForm, description: e.target.value })} />
          <select value={taskForm.status} onChange={(e) => setTaskForm({ ...taskForm, status: e.target.value })}>
            <option value="OPEN">OPEN</option>
            <option value="IN_PROGRESS">IN_PROGRESS</option>
            <option value="DONE">DONE</option>
          </select>
          <button type="submit">Add task</button>
        </form>
      </div>

      <div className="card">
        <h2>Tasks</h2>
        <table>
          <thead>
            <tr><th>Title</th><th>Customer</th><th>Status</th><th>Created by</th></tr>
          </thead>
          <tbody>
            {tasks.map((t) => (
              <tr key={t.id}>
                <td>{t.title}</td>
                <td>{t.customerName}</td>
                <td>{t.status}</td>
                <td>{t.createdBy}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {error && <p className="error">{error}</p>}
    </div>
  )
}
