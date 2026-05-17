import { Link } from 'react-router-dom'
import { useState } from 'react'
import { apiGet } from '../api/api'
import RecommendedCourseCard from '../components/RecommendedCourseCard'

function StudentHomePage({ currentUser }) {
    const [result, setResult] = useState(null)
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState('')

    const useLatestResults = async () => {
        setLoading(true)
        setError('')
        setResult(null)

        if (!currentUser?.id) {
            setError('Користувача не знайдено')
            setLoading(false)
            return
        }

        try {
            const data = await apiGet(`/placement-tests/latest-recommendations/user/${currentUser.id}`)
            setResult(data)
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    if (result) {
        return (
            <div className="recommendations-page">
                <div className="recommendations-header">
                    <h2>Рекомендовані курси</h2>
                    <p>
                        Система підібрала курси на основі останнього результату вхідного тестування.
                    </p>

                    {result.recommendedTopic && (
                        <p className="recommended-topic">
                            Рекомендована тема: <strong>{result.recommendedTopic.name}</strong>
                        </p>
                    )}
                </div>

                {result.recommendedCourses?.length > 0 ? (
                    <div className="recommendations-grid">
                        {result.recommendedCourses.map(course => (
                            <RecommendedCourseCard
                                key={course.id}
                                course={course}
                                currentUser={currentUser}
                            />
                        ))}
                    </div>
                ) : (
                    <div className="recommendations-empty">
                        Для рекомендованої теми поки немає активних курсів.
                    </div>
                )}
            </div>
        )
    }

    return (
        <div className="student-home-page">
            <div className="student-minimal-center">
                <Link to="/placement-test" className="student-main-link">
                    Пройти вхідне тестування
                </Link>

                <div className="student-divider">
                    <span></span>
                    <p>або</p>
                    <span></span>
                </div>

                {error && (
                    <div className="alert alert-danger mt-3">
                        {error}
                    </div>
                )}

                <button
                    type="button"
                    className="student-secondary-link student-secondary-button"
                    onClick={useLatestResults}
                    disabled={loading}
                >
                    {loading
                        ? 'Завантаження...'
                        : 'використати останні результати тестування'}
                </button>
            </div>
        </div>
    )
}

export default StudentHomePage