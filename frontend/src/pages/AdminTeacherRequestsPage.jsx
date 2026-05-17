import { useEffect, useMemo, useState } from 'react'
import { apiGet, apiPut } from '../api/api'

function AdminTeacherRequestsPage({ currentUser }) {
    const [requests, setRequests] = useState([])
    const [filterOpen, setFilterOpen] = useState(false)
    const [searchEmail, setSearchEmail] = useState('')
    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    useEffect(() => {
        loadRequests()
    }, [])

    const loadRequests = async () => {
        setError('')

        try {
            const data = await apiGet('/admin/teacher-requests/pending')
            setRequests(data)
        } catch (err) {
            setError(err.message)
        }
    }

    const approveRequest = async (requestId) => {
        setError('')
        setMessage('')

        try {
            await apiPut(`/admin/teacher-requests/${requestId}/approve?adminId=${currentUser.id}`)
            setMessage('Заявку викладача прийнято')
            await loadRequests()
        } catch (err) {
            setError(err.message)
        }
    }

    const rejectRequest = async (requestId) => {
        setError('')
        setMessage('')

        try {
            await apiPut(`/admin/teacher-requests/${requestId}/reject?adminId=${currentUser.id}`)
            setMessage('Заявку викладача відхилено')
            await loadRequests()
        } catch (err) {
            setError(err.message)
        }
    }

    const filteredRequests = useMemo(() => {
        const email = searchEmail.trim().toLowerCase()

        if (email === '') {
            return requests
        }

        return requests.filter(request =>
            request.user?.email?.toLowerCase().includes(email)
        )
    }, [requests, searchEmail])

    return (
        <div className="admin-page">
            <div className="admin-page-header">
                <div>
                    <h2>Заявки викладачів</h2>
                    <p>
                        Перегляд заявок користувачів, які хочуть отримати доступ до функцій викладача.
                    </p>
                </div>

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
                                    placeholder="Email викладача"
                                    value={searchEmail}
                                    onChange={(e) => setSearchEmail(e.target.value)}
                                />
                            </div>
                        </div>
                    )}
                </div>
            </div>

            {error && <div className="alert alert-danger admin-alert">{error}</div>}
            {message && <div className="alert alert-success admin-alert">{message}</div>}

            <div className="admin-courses-info">
                Знайдено заявок: <strong>{filteredRequests.length}</strong>
            </div>

            {filteredRequests.length > 0 ? (
                <div className="teacher-requests-grid">
                    {filteredRequests.map(request => (
                        <div className="teacher-request-card" key={request.id}>
                            <div className="teacher-avatar">
                                <div className="avatar-circle">
                                    {request.user?.name?.charAt(0) || 'В'}
                                </div>

                                <div className="teacher-name">
                                    Кандидат
                                </div>
                            </div>

                            <div className="teacher-request-body">
                                <h4>{request.user?.name || 'Без імені'}</h4>

                                <div className="course-meta">
                                    Email: {request.user?.email}
                                </div>

                                <div className="course-meta">
                                    Дата створення: {request.createdAt ? new Date(request.createdAt).toLocaleString() : '—'}
                                </div>

                                <div className="teacher-request-actions">
                                    <button
                                        className="btn btn-success"
                                        onClick={() => approveRequest(request.id)}
                                    >
                                        Прийняти
                                    </button>

                                    <button
                                        className="btn btn-outline-danger"
                                        onClick={() => rejectRequest(request.id)}
                                    >
                                        Відхилити
                                    </button>
                                </div>
                            </div>
                        </div>
                    ))}
                </div>
            ) : (
                <div className="recommendations-empty">
                    Активні заявки викладачів відсутні.
                </div>
            )}
        </div>
    )
}

export default AdminTeacherRequestsPage