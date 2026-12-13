
import { useState, useEffect } from 'react'
import api from './services/api'
import './App.css'

function App() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')

  const [isLoggedIn, setIsLoggedIn] = useState(
    Boolean(localStorage.getItem('token'))
  )

  const [tasks, setTasks] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  // Kullanıcı girişi
  async function handleLogin(event) {
    event.preventDefault()

    setLoading(true)
    setError('')

    try {
      const response = await api.post('/auth/login', {
        email,
        password
      })

      localStorage.setItem('token', response.data.token)
      setIsLoggedIn(true)

      console.log('Giriş başarılı!')
    } catch (err) {
      setError('Giriş başarısız. Bilgilerini kontrol et.')
      console.error(err)
    } finally {
      setLoading(false)
    }
  }

  // Backend'den görevleri getir
  async function fetchTasks() {
    setLoading(true)
    setError('')

    try {
      const response = await api.get('/tasks')

      setTasks(response.data)
    } catch (err) {
      console.error(err)
      setError('Görevler yüklenemedi. Backend bağlantısını kontrol et.')
    } finally {
      setLoading(false)
    }
  }

  // Giriş yapıldığında görevleri getir
  useEffect(() => {
    if (isLoggedIn) {
      fetchTasks()
    }
  }, [isLoggedIn])

  // Çıkış
  function handleLogout() {
    localStorage.removeItem('token')
    setIsLoggedIn(false)
    setTasks([])
    setEmail('')
    setPassword('')
    setError('')
  }

  if (!isLoggedIn) {
    return (
      <div className="container">
        <h1>WorkTrack</h1>
        <p>Görev Yönetim Sistemi</p>

        <form onSubmit={handleLogin}>
          <h2>Kullanıcı Girişi</h2>

          <input
            type="email"
            placeholder="E-posta"
            value={email}
            onChange={event => setEmail(event.target.value)}
            required
          />

          <input
            type="password"
            placeholder="Şifre"
            value={password}
            onChange={event => setPassword(event.target.value)}
            required
          />

          <button type="submit" disabled={loading}>
            {loading ? 'Giriş yapılıyor...' : 'Giriş Yap'}
          </button>

          {error && <p className="error">{error}</p>}
        </form>
      </div>
    )
  }

  return (
    <div className="container">
      <h1>WorkTrack</h1>
      <p>Görev Yönetim Sistemi</p>

      <button onClick={handleLogout}>Çıkış Yap</button>

      <h2>Görevlerim ({tasks.length})</h2>

      <button onClick={fetchTasks} disabled={loading}>
        Görevleri Yenile
      </button>

      {loading && <p>Görevler yükleniyor...</p>}

      {error && <p className="error">{error}</p>}

      {!loading && !error && tasks.length === 0 && (
        <p>Henüz görev bulunmuyor.</p>
      )}

      <ul>
        {tasks.map(task => (
          <li key={task.id}>
            <strong>{task.title}</strong>
            <p>{task.description}</p>
            <span>{task.status}</span>
          </li>
        ))}
      </ul>
    </div>
  )
}

export default App
