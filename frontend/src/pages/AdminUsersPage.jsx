import { useEffect, useMemo, useState } from 'react'
import { apiDelete, apiGet, apiPost } from '../api/api'

function AdminUsersPage({ currentUser }) {
    const [users, setUsers] = useState([])
    const [filterOpen, setFilterOpen] = useState(false)
    const [adminFormOpen, setAdminFormOpen] = useState(false)
    const [searchEmail, setSearchEmail] = useState('')
    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    const [adminForm, setAdminForm] = useState({
        name: '',
        email: '',
        password: ''
    })

    useEffect(() => {
        loadUsers()
    }, [])

    const loadUsers = async () => {
        setError('')

        try {
            const data = await apiGet('/admin/users')
            setUsers(data)
        } catch (err) {
            setError(err.message)
        }
    }

    const filteredUsers = useMemo(() => {
        const email = searchEmail.trim().toLowerCase()

        if (email === '') {
            return users
        }

        return users.filter(user =>
            user.email?.toLowerCase().includes(email)
        )
    }, [users, searchEmail])

    const handleAdminFormChange = (event) => {
        setAdminForm({
            ...adminForm,
            [event.target.name]: event.target.value
        })
    }

    const createAdmin = async (event) => {
        event.preventDefault()
        setError('')
        setMessage('')

        try {
            await apiPost('/admin/users/admin', adminForm)

            setMessage('Адміністратора успішно створено')
            setAdminForm({
                name: '',
                email: '',
                password: ''
            })
            setAdminFormOpen(false)

            await loadUsers()
        } catch (err) {
            setError(err.message)
        }
    }

    const deleteUser = async (user) => {
        if (user.role === 'ADMIN') {
            setError('Адміністратора не можна видалити')
            return
        }

        const confirmed = window.confirm(`Видалити користувача ${user.email}?`)

        if (!confirmed) {
            return
        }

        setError('')
        setMessage('')

        try {
            await apiDelete(`/admin/users/${user.id}`)
            setMessage('Користувача видалено')
            await loadUsers()
        } catch (err) {
            setError(err.message)
        }
    }

    const getRoleText = (role) => {
        if (role === 'STUDENT') return 'Учень'
        if (role === 'TEACHER') return 'Викладач'
        if (role === 'ADMIN') return 'Адміністратор'
        return role
    }

    const getAccessText = (user) => {
        if (user.role === 'TEACHER' && !user.approved) {
            return 'Очікує підтвердження'
        }

        return 'Активний'
    }

    return (
        <div className="admin-page">
            <div className="admin-page-header">
                <div>
                    <h2>Користувачі</h2>
                    <p>
                        Перегляд зареєстрованих користувачів платформи, створення адміністраторів та видалення облікових записів.
                    </p>
                </div>

                <div className="admin-users-actions">
                    <button
                        className="admin-filter-button"
                        onClick={() => setAdminFormOpen(!adminFormOpen)}
                    >
                        Додати адміністратора
                    </button>

                    <div className="admin-filter-wrapper">
                        <button
                            className="admin-filter-button"
                            onClick={() => setFilterOpen(!filterOpen)}
                        >
                            Фільтри
                        </button>

                        {filterOpen && (
                            <div className="admin-filter-panel">
                                <div>
                                    <label className="form-label">Пошук за email</label>
                                    <input
                                        className="form-control"
                                        placeholder="Email користувача"
                                        value={searchEmail}
                                        onChange={(e) => setSearchEmail(e.target.value)}
                                    />
                                </div>
                            </div>
                        )}
                    </div>
                </div>
            </div>

            {adminFormOpen && (
                <div className="admin-form-card">
                    <h4>Новий адміністратор</h4>

                    <form onSubmit={createAdmin}>
                        <div className="row">
                            <div className="col-md-4 mb-3">
                                <label className="form-label">Ім'я</label>
                                <input
                                    name="name"
                                    className="form-control"
                                    value={adminForm.name}
                                    onChange={handleAdminFormChange}
                                    required
                                />
                            </div>

                            <div className="col-md-4 mb-3">
                                <label className="form-label">Email</label>
                                <input
                                    name="email"
                                    type="email"
                                    className="form-control"
                                    value={adminForm.email}
                                    onChange={handleAdminFormChange}
                                    required
                                />
                            </div>

                            <div className="col-md-4 mb-3">
                                <label className="form-label">Пароль</label>
                                <input
                                    name="password"
                                    type="password"
                                    className="form-control"
                                    value={adminForm.password}
                                    onChange={handleAdminFormChange}
                                    required
                                />
                            </div>
                        </div>

                        <button className="btn btn-dark" type="submit">
                            Створити адміністратора
                        </button>
                    </form>
                </div>
            )}

            {error && <div className="alert alert-danger admin-alert">{error}</div>}
            {message && <div className="alert alert-success admin-alert">{message}</div>}

            <div className="admin-courses-info">
                Знайдено користувачів: <strong>{filteredUsers.length}</strong>
            </div>

            {filteredUsers.length > 0 ? (
                <div className="admin-users-grid">
                    {filteredUsers.map(user => (
                        <div className="admin-user-card" key={user.id}>
                            <div className="teacher-avatar">
                                <div className="avatar-circle">
                                    {user.name?.charAt(0) || 'К'}
                                </div>

                                <div className="teacher-name">
                                    {getRoleText(user.role)}
                                </div>
                            </div>

                            <div className="admin-user-body">
                                <h4>{user.name || 'Без імені'}</h4>

                                <div className="course-meta">
                                    Email: {user.email}
                                </div>

                                <div className="course-meta">
                                    Роль: <strong>{getRoleText(user.role)}</strong>
                                </div>

                                <div className="course-meta">
                                    Стан доступу: <strong>{getAccessText(user)}</strong>
                                </div>

                                <div className="course-meta">
                                    Дата реєстрації: {user.createdAt ? new Date(user.createdAt).toLocaleString() : '—'}
                                </div>

                                {user.id === currentUser.id && (
                                    <div className="current-user-badge">
                                        Поточний адміністратор
                                    </div>
                                )}

                                {user.role !== 'ADMIN' ? (
                                    <button
                                        className="btn btn-outline-danger w-100 mt-3"
                                        onClick={() => deleteUser(user)}
                                    >
                                        Видалити користувача
                                    </button>
                                ) : (
                                    <button className="btn btn-outline-secondary w-100 mt-3" disabled>
                                        Адміністратора не можна видалити
                                    </button>
                                )}
                            </div>
                        </div>
                    ))}
                </div>
            ) : (
                <div className="recommendations-empty">
                    Користувачів за вибраними параметрами не знайдено.
                </div>
            )}
        </div>
    )
}

export default AdminUsersPage