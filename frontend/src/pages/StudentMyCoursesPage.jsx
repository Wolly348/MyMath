import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiDelete, apiGet } from '../api/api'
import TeacherAvatar from '../components/TeacherAvatar'

function StudentMyCoursesPage({ currentUser }) {
    const navigate = useNavigate()

    const [subscriptions, setSubscriptions] = useState([])
    const [ratingsByCourse, setRatingsByCourse] = useState({})
    const [filterOpen, setFilterOpen] = useState(false)

    const [statusFilter, setStatusFilter] = useState('ALL')
    const [topicFilter, setTopicFilter] = useState('ALL')
    const [teacherEmailSearch, setTeacherEmailSearch] = useState('')

    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    useEffect(() => {
        loadData()
    }, [currentUser?.id])

    const loadData = async () => {
        if (!currentUser?.id) {
            setError('Користувача не знайдено')
            setLoading(false)
            return
        }

        try {
            setLoading(true)
            setError('')

            const subscriptionsData = await apiGet(`/subscriptions/user/${currentUser.id}`)
            setSubscriptions(subscriptionsData || [])

            const ratingMap = {}

            await Promise.all(
                (subscriptionsData || []).map(async (subscription) => {
                    const course = subscription.course

                    if (!course?.id) {
                        return
                    }

                    try {
                        const ratings = await apiGet(`/ratings/course/${course.id}`)

                        if (!ratings || ratings.length === 0) {
                            ratingMap[course.id] = 0
                            return
                        }

                        const sum = ratings.reduce((acc, rating) => acc + rating.ratingValue, 0)
                        ratingMap[course.id] = Math.round(sum / ratings.length)
                    } catch {
                        ratingMap[course.id] = 0
                    }
                })
            )

            setRatingsByCourse(ratingMap)
        } catch (err) {
            setError(err.message || 'Не вдалося завантажити підписки')
        } finally {
            setLoading(false)
        }
    }

    const topics = useMemo(() => {
        const topicMap = new Map()

        subscriptions.forEach(subscription => {
            const topic = subscription.course?.topic

            if (topic?.id) {
                topicMap.set(topic.id, topic)
            }
        })

        return Array.from(topicMap.values())
    }, [subscriptions])

    const filteredSubscriptions = useMemo(() => {
        return subscriptions.filter(subscription => {
            const course = subscription.course

            if (!course) {
                return false
            }

            const matchesStatus =
                statusFilter === 'ALL' || course.status === statusFilter

            const matchesTopic =
                topicFilter === 'ALL' || String(course.topic?.id) === String(topicFilter)

            const teacherEmail = course.teacher?.email || ''

            const matchesTeacherEmail =
                teacherEmailSearch.trim() === ''
                || teacherEmail.toLowerCase().includes(teacherEmailSearch.trim().toLowerCase())

            return matchesStatus && matchesTopic && matchesTeacherEmail
        })
    }, [subscriptions, statusFilter, topicFilter, teacherEmailSearch])

    const unsubscribe = async (subscriptionId) => {
        const confirmed = window.confirm('Ви дійсно хочете відписатися від цього курсу?')

        if (!confirmed) {
            return
        }

        try {
            setError('')
            setMessage('')

            await apiDelete(`/subscriptions/${subscriptionId}`)

            setMessage('Підписку скасовано')
            await loadData()
        } catch (err) {
            setError(err.message || 'Не вдалося скасувати підписку')
        }
    }

    const renderStars = (courseId) => {
        const average = ratingsByCourse[courseId] || 0
        const stars = []

        for (let i = 1; i <= 5; i++) {
            stars.push(
                <span key={i} className={i <= average ? 'star active' : 'star'}>
                    ★
                </span>
            )
        }

        return stars
    }

    if (loading) {
        return (
            <div className="admin-page">
                <p>Завантаження...</p>
            </div>
        )
    }

    return (
        <div className="admin-page">
            <div className="admin-page-header">
                <div>
                    <h2>Мої курси</h2>
                    <p>
                        Тут відображено курси, на які ви підписалися.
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
                            <div className="mb-3">
                                <label className="form-label">Статус курсу</label>
                                <select
                                    className="form-select"
                                    value={statusFilter}
                                    onChange={(e) => setStatusFilter(e.target.value)}
                                >
                                    <option value="ALL">Усі курси</option>
                                    <option value="ACTIVE">Активні</option>
                                    <option value="FINISHED">Завершені</option>
                                </select>
                            </div>

                            <div className="mb-3">
                                <label className="form-label">Тема курсу</label>
                                <select
                                    className="form-select"
                                    value={topicFilter}
                                    onChange={(e) => setTopicFilter(e.target.value)}
                                >
                                    <option value="ALL">Усі теми</option>
                                    {topics.map(topic => (
                                        <option key={topic.id} value={topic.id}>
                                            {topic.name} — {topic.gradeLevel} клас
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <div>
                                <label className="form-label">Пошта викладача</label>
                                <input
                                    type="text"
                                    className="form-control"
                                    value={teacherEmailSearch}
                                    onChange={(e) => setTeacherEmailSearch(e.target.value)}
                                    placeholder="Наприклад: teacher@mymath.com"
                                />
                            </div>
                        </div>
                    )}
                </div>
            </div>

            {error && <div className="alert alert-danger admin-alert">{error}</div>}
            {message && <div className="alert alert-success admin-alert">{message}</div>}

            <div className="admin-courses-info">
                Знайдено курсів: <strong>{filteredSubscriptions.length}</strong>
            </div>

            {filteredSubscriptions.length > 0 ? (
                <div className="admin-courses-grid">
                    {filteredSubscriptions.map(subscription => {
                        const course = subscription.course

                        return (
                            <div className="admin-course-card" key={subscription.id}>
                                <TeacherAvatar teacher={course.teacher} />

                                <div className="admin-course-body">
                                    <h4>{course.topic?.name}</h4>

                                    <div className="course-meta">
                                        Клас: {course.topic?.gradeLevel}
                                    </div>

                                    <div className="course-meta">
                                        Складність: {course.difficulty}
                                    </div>

                                    <div className="course-meta">
                                        Статус: <strong>{course.status}</strong>
                                    </div>

                                    <div className="course-meta">
                                        Email: {course.teacher?.email}
                                    </div>

                                    <div className="stars-row">
                                        {renderStars(course.id)}
                                    </div>

                                    <button
                                        className="btn btn-dark w-100 mb-2"
                                        type="button"
                                        onClick={() => navigate(`/student/courses/${course.id}`)}
                                    >
                                        Переглянути
                                    </button>

                                    <button
                                        className="btn btn-outline-danger w-100"
                                        type="button"
                                        onClick={() => unsubscribe(subscription.id)}
                                    >
                                        Відписатися
                                    </button>
                                </div>
                            </div>
                        )
                    })}
                </div>
            ) : (
                <div className="recommendations-empty">
                    У вас поки немає підписок на курси.
                </div>
            )}
        </div>
    )
}

export default StudentMyCoursesPage