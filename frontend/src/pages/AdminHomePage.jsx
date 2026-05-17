import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiGet } from '../api/api'
import TeacherAvatar from '../components/TeacherAvatar'

function AdminHomePage({ currentUser }) {
    const navigate = useNavigate()

    const [courses, setCourses] = useState([])
    const [topics, setTopics] = useState([])
    const [ratingsByCourse, setRatingsByCourse] = useState({})
    const [filterOpen, setFilterOpen] = useState(false)

    const [statusFilter, setStatusFilter] = useState('ALL')
    const [topicFilter, setTopicFilter] = useState('ALL')
    const [search, setSearch] = useState('')

    const [error, setError] = useState('')

    useEffect(() => {
        loadData()
    }, [])

    const loadData = async () => {
        setError('')

        try {
            const coursesData = await apiGet('/admin/courses')
            const topicsData = await apiGet('/topics')

            setCourses(coursesData)
            setTopics(topicsData)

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

            const searchText = search.trim().toLowerCase()

            const matchesSearch =
                searchText === '' ||
                course.teacher?.email?.toLowerCase().includes(searchText)

            return matchesStatus && matchesTopic && matchesSearch
        })
    }, [courses, statusFilter, topicFilter, search])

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
                    <h2>Головна сторінка адміністратора</h2>
                    <p>Вітаємо, {currentUser.name}. Тут відображено всі курси платформи.</p>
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
                                <label className="form-label">Пошук за email</label>
                                <input
                                    className="form-control"
                                    placeholder="Email викладача"
                                    value={search}
                                    onChange={(e) => setSearch(e.target.value)}
                                />
                            </div>
                        </div>
                    )}
                </div>
            </div>

            {error && <div className="alert alert-danger">{error}</div>}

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

                                <div className="course-meta">
                                    Email викладача: {course.teacher?.email}
                                </div>

                                <div className="stars-row">
                                    {renderStars(course.id)}
                                </div>

                                <button
                                    className="btn btn-dark w-100"
                                    onClick={() => navigate(`/admin/courses/${course.id}`)}
                                >
                                    Переглянути
                                </button>
                            </div>
                        </div>
                    ))}
                </div>
            ) : (
                <div className="recommendations-empty">
                    Курси за вибраними параметрами не знайдено.
                </div>
            )}
        </div>
    )
}

export default AdminHomePage