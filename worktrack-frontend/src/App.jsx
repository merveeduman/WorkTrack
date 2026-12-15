
import { useEffect, useMemo, useState } from 'react'
import {
  FiActivity, FiCheckCircle, FiClock, FiPlus, FiSearch,
  FiEdit2, FiTrash2, FiLogOut, FiGrid, FiList,
  FiCalendar, FiX, FiRefreshCw, FiAlertCircle
} from 'react-icons/fi'
import api from './services/api'
import './App.css'

const statusLabels = {
  PENDING: 'Bekliyor',
  IN_PROGRESS: 'Devam ediyor',
  COMPLETED: 'Tamamlandı',
  CANCELLED: 'İptal edildi',
}

const statusClasses = {
  PENDING: 'pending',
  IN_PROGRESS: 'progress',
  COMPLETED: 'completed',
  CANCELLED: 'cancelled',
}

const emptyForm = {
  title: '',
  description: '',
  status: 'PENDING',
}

function App() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [loggedIn, setLoggedIn] = useState(
    Boolean(localStorage.getItem('token'))
  )

  const [tasks, setTasks] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [search, setSearch] = useState('')
  const [filter, setFilter] = useState('ALL')
  const [showForm, setShowForm] = useState(false)
  const [editingId, setEditingId] = useState(null)
  const [form, setForm] = useState(emptyForm)

  async function login(event) {
    event.preventDefault()
    setLoading(true)
    setError('')

    try {
      const response = await api.post('/auth/login', { email, password })
      localStorage.setItem('token', response.data.token)
      setLoggedIn(true)
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Giriş başarısız. E-posta ve şifreni kontrol et.'
      )
    } finally {
      setLoading(false)
    }
  }

  async function loadTasks() {
    setLoading(true)
    setError('')

    try {
      const response = await api.get('/tasks')
      setTasks(response.data)
    } catch (err) {
      if (err.response?.status === 401) {
        logout()
      } else {
        setError('Görevler yüklenemedi. Backend bağlantısını kontrol et.')
      }
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (loggedIn) loadTasks()
  }, [loggedIn])

  function logout() {
    localStorage.removeItem('token')
    setLoggedIn(false)
    setTasks([])
    setPassword('')
  }

  function openNewTask() {
    setEditingId(null)
    setForm(emptyForm)
    setShowForm(true)
    setError('')
    setSuccess('')
  }

  function openEditTask(task) {
    setEditingId(task.id)
    setForm({
      title: task.title || '',
      description: task.description || '',
      status: task.status || 'PENDING',
    })
    setShowForm(true)
    setError('')
    setSuccess('')
  }

  async function saveTask(event) {
    event.preventDefault()
    setError('')
    setSuccess('')

    try {
      if (editingId) {
        await api.put(`/tasks/${editingId}`, form)
        setSuccess('Görev başarıyla güncellendi.')
      } else {
        await api.post('/tasks', form)
        setSuccess('Yeni görev başarıyla oluşturuldu.')
      }

      setShowForm(false)
      setForm(emptyForm)
      setEditingId(null)
      await loadTasks()
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'İşlem başarısız oldu. Görev bilgilerini ve backend yanıtını kontrol et.'
      )
    }
  }

  async function deleteTask(id) {
    if (!window.confirm('Bu görevi silmek istediğine emin misin?')) return

    try {
      await api.delete(`/tasks/${id}`)
      setTasks(current => current.filter(task => task.id !== id))
      setSuccess('Görev silindi.')
      setError('')
    } catch (err) {
      setError('Görev silinemedi.')
    }
  }

  async function changeStatus(task) {
    const nextStatus = task.status === 'COMPLETED'
      ? 'PENDING'
      : 'COMPLETED'

    try {
      await api.put(`/tasks/${task.id}`, {
        title: task.title,
        description: task.description,
        status: nextStatus,
      })

      setTasks(current =>
        current.map(item =>
          item.id === task.id ? { ...item, status: nextStatus } : item
        )
      )
      setSuccess('Görev durumu güncellendi.')
      setError('')
    } catch (err) {
      setError('Görev durumu güncellenemedi.')
    }
  }

  const stats = useMemo(() => ({
    total: tasks.length,
    pending: tasks.filter(t => t.status === 'PENDING').length,
    inProgress: tasks.filter(t => t.status === 'IN_PROGRESS').length,
    completed: tasks.filter(t => t.status === 'COMPLETED').length,
  }), [tasks])

  const filteredTasks = useMemo(() => {
    return tasks.filter(task => {
      const matchesFilter = filter === 'ALL' || task.status === filter
      const text = `${task.title} ${task.description || ''}`.toLowerCase()
      return matchesFilter && text.includes(search.toLowerCase())
    })
  }, [tasks, filter, search])

  if (!loggedIn) {
    return (
      <main className="login-page">
        <section className="login-card">
          <div className="brand-mark"><FiActivity /></div>
          <p className="eyebrow">WORKTRACK WORKSPACE</p>
          <h1>Tekrar hoş geldin.</h1>
          <p className="muted">Görevlerini yönetmek için hesabına giriş yap.</p>

          {error && <div className="alert alert-danger">{error}</div>}

          <form onSubmit={login}>
            <label className="form-label">E-posta adresi</label>
            <input
              className="form-control form-control-lg mb-3"
              type="email"
              value={email}
              onChange={e => setEmail(e.target.value)}
              placeholder="ornek@mail.com"
              required
            />

            <label className="form-label">Şifre</label>
            <input
              className="form-control form-control-lg mb-4"
              type="password"
              value={password}
              onChange={e => setPassword(e.target.value)}
              placeholder="Şifren"
              required
            />

            <button className="btn btn-primary btn-lg w-100" disabled={loading}>
              {loading ? 'Giriş yapılıyor...' : 'Giriş yap'}
            </button>
          </form>
          <p className="login-footnote">WorkTrack · Task management workspace</p>
        </section>
      </main>
    )
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <div className="brand-mark"><FiActivity /></div>
          <span>worktrack</span>
        </div>

        <p className="sidebar-caption">ÇALIŞMA ALANI</p>
        <div className="sidebar-link active"><FiGrid /> Genel Bakış</div>
        <div className="sidebar-link"><FiList /> Görevlerim</div>
        <div className="sidebar-link"><FiCalendar /> Takvim</div>

        <div className="sidebar-bottom">
          <div className="profile-avatar">{email.charAt(0).toUpperCase() || 'U'}</div>
          <div className="profile-info">
            <strong>{email || 'Kullanıcı'}</strong>
            <span>WorkTrack hesabı</span>
          </div>
          <button className="icon-button logout-button" onClick={logout} title="Çıkış yap">
            <FiLogOut />
          </button>
        </div>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <div>
            <span className="eyebrow">WORKSPACE / OVERVIEW</span>
            <h2>Genel Bakış</h2>
          </div>
          <button className="btn btn-primary add-button" onClick={openNewTask}>
            <FiPlus /> Yeni görev
          </button>
        </header>

        <section className="welcome-banner">
          <div>
            <span className="banner-tag">GÜNÜNÜ PLANLA</span>
            <h1>Merhaba! İşlerini kontrol altına al.</h1>
            <p>Görevlerini takip et, önceliklerini belirle ve ilerlemeni gör.</p>
          </div>
          <div className="banner-icon"><FiActivity /></div>
        </section>

        {error && (
          <div className="alert alert-danger mt-3">
            <FiAlertCircle className="me-2" />{error}
          </div>
        )}
        {success && (
          <div className="alert alert-success mt-3">
            <FiCheckCircle className="me-2" />{success}
          </div>
        )}

        <section className="stats-grid">
          <StatCard icon={<FiList />} label="Toplam görev" value={stats.total} tone="blue" />
          <StatCard icon={<FiClock />} label="Bekleyen" value={stats.pending} tone="orange" />
          <StatCard icon={<FiActivity />} label="Devam eden" value={stats.inProgress} tone="purple" />
          <StatCard icon={<FiCheckCircle />} label="Tamamlanan" value={stats.completed} tone="green" />
        </section>

        <section className="tasks-panel">
          <div className="panel-heading">
            <div>
              <span className="eyebrow">GÖREV TAKİBİ</span>
              <h3>Görevlerin</h3>
            </div>
            <button className="icon-button refresh-button" onClick={loadTasks} title="Yenile">
              <FiRefreshCw />
            </button>
          </div>

          <div className="task-toolbar">
            <div className="search-box">
              <FiSearch />
              <input
                value={search}
                onChange={e => setSearch(e.target.value)}
                placeholder="Görevlerde ara..."
              />
            </div>

            <select
              className="form-select filter-select"
              value={filter}
              onChange={e => setFilter(e.target.value)}
            >
              <option value="ALL">Tüm görevler</option>
              <option value="PENDING">Bekleyen</option>
              <option value="IN_PROGRESS">Devam eden</option>
              <option value="COMPLETED">Tamamlanan</option>
              <option value="CANCELLED">İptal edilen</option>
            </select>
          </div>

          {loading ? (
            <div className="empty-state">Görevler yükleniyor...</div>
          ) : filteredTasks.length === 0 ? (
            <div className="empty-state">
              <div className="empty-icon"><FiList /></div>
              <h4>Burada henüz görev yok</h4>
              <p>İlk görevini oluşturarak WorkTrack'i kullanmaya başla.</p>
              <button className="btn btn-primary" onClick={openNewTask}>
                <FiPlus /> Görev oluştur
              </button>
            </div>
          ) : (
            <div className="task-list">
              {filteredTasks.map(task => (
                <article className="task-row" key={task.id}>
                  <button
                    className={`task-check ${task.status === 'COMPLETED' ? 'checked' : ''}`}
                    onClick={() => changeStatus(task)}
                    title="Tamamlandı olarak işaretle"
                  >
                    {task.status === 'COMPLETED' && <FiCheckCircle />}
                  </button>

                  <div className="task-main">
                    <h4 className={task.status === 'COMPLETED' ? 'task-done' : ''}>
                      {task.title}
                    </h4>
                    <p>{task.description || 'Açıklama eklenmemiş.'}</p>
                  </div>

                  <span className={`status-pill ${statusClasses[task.status] || 'pending'}`}>
                    {statusLabels[task.status] || task.status}
                  </span>

                  <div className="task-actions">
                    <button className="icon-button" onClick={() => openEditTask(task)} title="Düzenle">
                      <FiEdit2 />
                    </button>
                    <button className="icon-button delete-action" onClick={() => deleteTask(task.id)} title="Sil">
                      <FiTrash2 />
                    </button>
                  </div>
                </article>
              ))}
            </div>
          )}
          <div className="panel-footer">
            {filteredTasks.length} görev listeleniyor
          </div>
        </section>

        {showForm && (
          <div className="modal-backdrop-custom" onMouseDown={e => {
            if (e.target === e.currentTarget) setShowForm(false)
          }}>
            <section className="task-modal">
              <div className="modal-heading">
                <div>
                  <span className="eyebrow">TASK MANAGEMENT</span>
                  <h3>{editingId ? 'Görevi düzenle' : 'Yeni görev oluştur'}</h3>
                </div>
                <button className="icon-button" onClick={() => setShowForm(false)}>
                  <FiX />
                </button>
              </div>

              <form onSubmit={saveTask}>
                <label className="form-label">Görev başlığı</label>
                <input
                  className="form-control mb-3"
                  value={form.title}
                  onChange={e => setForm({ ...form, title: e.target.value })}
                  placeholder="Örn. API entegrasyonunu tamamla"
                  required
                  maxLength={120}
                />

                <label className="form-label">Açıklama</label>
                <textarea
                  className="form-control mb-3"
                  rows="4"
                  value={form.description}
                  onChange={e => setForm({ ...form, description: e.target.value })}
                  placeholder="Görev hakkında kısa bir açıklama yaz..."
                />

                <label className="form-label">Durum</label>
                <select
                  className="form-select mb-4"
                  value={form.status}
                  onChange={e => setForm({ ...form, status: e.target.value })}
                >
                  <option value="PENDING">Bekliyor</option>
                  <option value="IN_PROGRESS">Devam ediyor</option>
                  <option value="COMPLETED">Tamamlandı</option>
                  <option value="CANCELLED">İptal edildi</option>
                </select>

                <div className="modal-actions">
                  <button type="button" className="btn btn-light" onClick={() => setShowForm(false)}>
                    Vazgeç
                  </button>
                  <button type="submit" className="btn btn-primary">
                    {editingId ? 'Değişiklikleri kaydet' : 'Görevi oluştur'}
                  </button>
                </div>
              </form>
            </section>
          </div>
        )}
      </main>
    </div>
  )
}

function StatCard({ icon, label, value, tone }) {
  return (
    <div className="stat-card">
      <div className={`stat-icon ${tone}`}>{icon}</div>
      <div>
        <p>{label}</p>
        <strong>{value}</strong>
      </div>
    </div>
  )
}

export default App
