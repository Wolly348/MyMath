import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiGet, apiPost } from '../api/api'
import TeacherAvatar from '../components/TeacherAvatar'

function TeacherHomePage({ currentUser }) {
    const navigate = useNavigate()

    const [courses, setCourses] = useState([])
    const [topics, setTopics] = useState([])
    const [ratingsByCourse, setRatingsByCourse] = useState({})
    const [filterOpen, setFilterOpen] = useState(false)
    const [createOpen, setCreateOpen] = useState(false)

    const [statusFilter, setStatusFilter] = useState('ALL')
    const [topicFilter, setTopicFilter] = useState('ALL')

    const [form, setForm] = useState({
        topicId: '',
        difficulty: 'LOW'
    })

    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    useEffect(() => {
        loadData()
    }, [])

    const loadData = async () => {
        setError('')

        try {
            const coursesData = await apiGet(`/teacher/courses?teacherId=${currentUser.id}`)
            const topicsData = await apiGet('/topics')

            setCourses(coursesData)
            setTopics(topicsData)

            if (topicsData.length > 0 && !form.topicId) {
                setForm(prev => ({
                    ...prev,
                    topicId: topicsData[0].id
                }))
            }

            const ratingMap = {}

            await Promise.all(
                coursesData.map(async (course) => {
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
            setError(err.message)
        }
    }

    const filteredCourses = useMemo(() => {
        return courses.filter(course => {
            const matchesStatus =
                statusFilter === 'ALL' || course.status === statusFilter

            const matchesTopic =
                topicFilter === 'ALL' || String(course.topic?.id) === String(topicFilter)

            return matchesStatus && matchesTopic
        })
    }, [courses, statusFilter, topicFilter])

    const handleFormChange = (event) => {
        setForm({
            ...form,
            [event.target.name]: event.target.value
        })
    }

    const createCourse = async (event) => {
        event.preventDefault()
        setError('')
        setMessage('')

        try {
            await apiPost('/teacher/courses', {
                teacherId: currentUser.id,
                topicId: Number(form.topicId),
                difficulty: form.difficulty
            })

            setMessage('Курс успішно створено')
            setCreateOpen(false)
            await loadData()
        } catch (err) {
            setError(err.message)
        }
    }

    const openCourse = (courseId) => {
        navigate(`/teacher/courses/${courseId}`)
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

    return (
        <div className="admin-page">
            <div className="admin-page-header">
                <div>
                    <h2>Головна сторінка викладача</h2>
                    <p>
                        Вітаємо, {currentUser.name}. Тут відображено ваші навчальні курси.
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

                            <div>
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
                        </div>
                    )}
                </div>
            </div>

            <div className="admin-top-action">
                <button
                    className="admin-add-button"
                    onClick={() => setCreateOpen(!createOpen)}
                >
                    {createOpen ? 'Скасувати створення курсу' : 'Створити курс'}
                </button>
            </div>

            {createOpen && (
                <div className="admin-form-card">
                    <h4>Новий курс</h4>

                    <form onSubmit={createCourse}>
                        <div className="row">
                            <div className="col-md-6 mb-3">
                                <label className="form-label">Тема курсу</label>
                                <select
                                    name="topicId"
                                    className="form-select"
                                    value={form.topicId}
                                    onChange={handleFormChange}
                                    required
                                >
                                    {topics.map(topic => (
                                        <option key={topic.id} value={topic.id}>
                                            {topic.name} — {topic.gradeLevel} клас
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <div className="col-md-6 mb-3">
                                <label className="form-label">Складність</label>
                                <select
                                    name="difficulty"
                                    className="form-select"
                                    value={form.difficulty}
                                    onChange={handleFormChange}
                                >
                                    <option value="LOW">Низька</option>
                                    <option value="MEDIUM">Середня</option>
                                    <option value="HIGH">Висока</option>
                                </select>
                            </div>
                        </div>

                        <button className="btn btn-dark" type="submit">
                            Створити курс
                        </button>
                    </form>
                </div>
            )}

            {error && <div className="alert alert-danger admin-alert">{error}</div>}
            {message && <div className="alert alert-success admin-alert">{message}</div>}

            <div className="admin-courses-info">
                Знайдено курсів: <strong>{filteredCourses.length}</strong>
            </div>

            {filteredCourses.length > 0 ? (
                <div className="admin-courses-grid">
                    {filteredCourses.map(course => (
                        <div className="admin-course-card" key={course.id}>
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

                                <div className="stars-row">
                                    {renderStars(course.id)}
                                </div>

                                <button
                                    className="btn btn-dark w-100"
                                    onClick={() => openCourse(course.id)}
                                >
                                    Переглянути
                                </button>
                            </div>
                        </div>
                    ))}
                </div>
            ) : (
                <div className="recommendations-empty">
                    У вас поки немає створених курсів.
                </div>
            )}
        </div>
    )
}

export default TeacherHomePage