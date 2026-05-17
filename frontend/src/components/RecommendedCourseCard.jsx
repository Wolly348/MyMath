import { useEffect, useState } from 'react'
import { apiGet, apiPost } from '../api/api'
import TeacherAvatar from './TeacherAvatar'

function RecommendedCourseCard({ course, currentUser }) {
    const [averageRating, setAverageRating] = useState(0)
    const [subscriptionId, setSubscriptionId] = useState(null)
    const [subscriptionLoaded, setSubscriptionLoaded] = useState(false)
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState('')

    const subscribed = subscriptionId !== null

    useEffect(() => {
        loadRating()
        loadSubscriptionStatus()
    }, [course.id, currentUser?.id])

    const loadRating = async () => {
        try {
            const ratings = await apiGet(`/ratings/course/${course.id}`)

            if (!ratings || ratings.length === 0) {
                setAverageRating(0)
                return
            }

            const sum = ratings.reduce((acc, rating) => acc + rating.ratingValue, 0)
            setAverageRating(Math.round(sum / ratings.length))
        } catch {
            setAverageRating(0)
        }
    }

    const loadSubscriptionStatus = async () => {
        if (!currentUser?.id) {
            setSubscriptionLoaded(true)
            return
        }

        try {
            const subscriptions = await apiGet(`/subscriptions/user/${currentUser.id}`)

            const existingSubscription = subscriptions.find(subscription =>
                subscription.course?.id === course.id
            )

            setSubscriptionId(existingSubscription ? existingSubscription.id : null)
        } catch {
            setSubscriptionId(null)
        } finally {
            setSubscriptionLoaded(true)
        }
    }

    const subscribe = async () => {
        setError('')
        setLoading(true)

        try {
            const subscription = await apiPost('/subscriptions', {
                userId: currentUser.id,
                courseId: course.id
            })

            setSubscriptionId(subscription.id)
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    const renderStars = () => {
        const stars = []

        for (let i = 1; i <= 5; i++) {
            stars.push(
                <span key={i} className={i <= averageRating ? 'star active' : 'star'}>
                    ★
                </span>
            )
        }

        return stars
    }

    if (!subscriptionLoaded) {
        return null
    }

    if (subscribed) {
        return null
    }

    return (
        <div className="recommendation-card">
            <TeacherAvatar teacher={course.teacher} />

            <div className="recommendation-card-body">
                <h4>{course.topic?.name}</h4>

                <div className="course-difficulty">
                    Складність: {course.difficulty}
                </div>

                <div className="course-grade">
                    Клас: {course.topic?.gradeLevel}
                </div>

                <div className="stars-row">
                    {renderStars()}
                </div>

                {error && <div className="small text-danger mb-2">{error}</div>}

                <button
                    className="btn btn-primary recommendation-button"
                    onClick={subscribe}
                    disabled={loading}
                >
                    {loading ? 'Завантаження...' : 'Підписатися'}
                </button>
            </div>
        </div>
    )
}

export default RecommendedCourseCard