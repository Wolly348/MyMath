import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { apiDelete, apiGet, apiPost } from '../api/api'

function StudentCoursePage({ currentUser }) {
    const { courseId } = useParams()
    const navigate = useNavigate()

    const [courseData, setCourseData] = useState(null)
    const [blocks, setBlocks] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    const [activeTests, setActiveTests] = useState({})
    const [selectedAnswers, setSelectedAnswers] = useState({})
    const [testResults, setTestResults] = useState({})
    const [ratingLoading, setRatingLoading] = useState(false)

    const loadCourse = async () => {
        if (!currentUser?.id) {
            setError('Користувача не знайдено')
            setLoading(false)
            return
        }

        try {
            setLoading(true)
            setError('')

            const data = await apiGet(`/student-courses/${courseId}?studentId=${currentUser.id}`)
            const blocksData = await apiGet(`/student-courses/${courseId}/blocks?studentId=${currentUser.id}`)

            setCourseData(data)
            setBlocks(blocksData || [])
        } catch (err) {
            setError(err.message || 'Не вдалося завантажити курс')
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        loadCourse()
    }, [courseId, currentUser?.id])

    const unsubscribe = async () => {
        const confirmed = window.confirm('Ви дійсно хочете відписатися від цього курсу?')

        if (!confirmed) {
            return
        }

        try {
            setError('')
            setMessage('')

            await apiDelete(`/subscriptions/${courseData.subscriptionId}`)
            navigate('/student/my-courses')
        } catch (err) {
            setError(err.message || 'Не вдалося скасувати підписку')
        }
    }

    const rateCourse = async (ratingValue) => {
        try {
            setRatingLoading(true)
            setError('')
            setMessage('')

            await apiPost('/ratings', {
                userId: currentUser.id,
                courseId: Number(courseId),
                ratingValue
            })

            setMessage('Оцінку збережено')
            await loadCourse()
        } catch (err) {
            setError(err.message || 'Не вдалося зберегти оцінку')
        } finally {
            setRatingLoading(false)
        }
    }

    const startTest = (blockId) => {
        setActiveTests(prev => ({
            ...prev,
            [blockId]: true
        }))

        setSelectedAnswers(prev => ({
            ...prev,
            [blockId]: {}
        }))

        setTestResults(prev => ({
            ...prev,
            [blockId]: null
        }))
    }

    const selectAnswer = (blockId, questionId, answerOptionId) => {
        setSelectedAnswers(prev => ({
            ...prev,
            [blockId]: {
                ...(prev[blockId] || {}),
                [questionId]: answerOptionId
            }
        }))
    }

    const checkTest = async (block) => {
        const answersByQuestion = selectedAnswers[block.id] || {}

        const answers = (block.questions || []).map(question => ({
            questionId: question.id,
            selectedAnswerOptionId: answersByQuestion[question.id]
        }))

        const unanswered = answers.some(answer => !answer.selectedAnswerOptionId)

        if (unanswered) {
            setError('Дайте відповідь на всі питання тесту')
            return
        }

        try {
            setError('')
            setMessage('')

            const result = await apiPost('/course-tests/submit', {
                userId: currentUser.id,
                courseBlockId: block.id,
                answers
            })

            setTestResults(prev => ({
                ...prev,
                [block.id]: result
            }))
        } catch (err) {
            setError(err.message || 'Не вдалося перевірити тест')
        }
    }

    const renderAverageStars = (rating) => {
        const rounded = Math.round(rating || 0)

        return (
            <div className="teacher-course-stars">
                {[1, 2, 3, 4, 5].map(star => (
                    <span
                        key={star}
                        className={star <= rounded ? 'teacher-course-star filled' : 'teacher-course-star'}
                    >
                        ★
                    </span>
                ))}
            </div>
        )
    }

    const renderRatingStars = () => {
        const userRating = courseData?.userRating || 0

        return (
            <div className="student-rate-stars">
                {[1, 2, 3, 4, 5].map(star => (
                    <button
                        key={star}
                        type="button"
                        className={star <= userRating ? 'student-rate-star active' : 'student-rate-star'}
                        onClick={() => rateCourse(star)}
                        disabled={ratingLoading}
                        title={`${star} з 5`}
                    >
                        ★
                    </button>
                ))}
            </div>
        )
    }

    const shouldShowBlockHeader = (block, index) => {
        if (block.blockType === 'TEST') {
            return true
        }

        if (index === 0) {
            return true
        }

        return blocks[index - 1]?.blockType !== 'THEORY'
    }

    const getBlockHeader = (block) => {
        if (block.blockType === 'THEORY') {
            return 'Теоретичний блок'
        }

        return block.title || 'Тестовий блок'
    }

    if (loading) {
        return (
            <div className="teacher-course-page">
                <p>Завантаження...</p>
            </div>
        )
    }

    if (error && !courseData) {
        return (
            <div className="teacher-course-page">
                <div className="alert alert-danger">{error}</div>
            </div>
        )
    }

    if (!courseData?.course) {
        return (
            <div className="teacher-course-page">
                <div className="alert alert-warning">Курс не знайдено</div>
            </div>
        )
    }

    const course = courseData.course

    return (
        <div className="teacher-course-page">
            {message && <div className="alert alert-success teacher-course-alert">{message}</div>}
            {error && <div className="alert alert-danger teacher-course-alert">{error}</div>}

            <div className="teacher-course-page-card">
                <div className="teacher-course-header">
                    <div className="teacher-course-teacher">
                        {course.teacher?.avatarData ? (
                            <img
                                src={course.teacher.avatarData}
                                alt="Аватар викладача"
                                className="teacher-course-avatar"
                            />
                        ) : (
                            <div className="teacher-course-avatar-placeholder">
                                {course.teacher?.name?.charAt(0) || 'T'}
                            </div>
                        )}

                        <div className="teacher-course-teacher-name">
                            {course.teacher?.name}
                        </div>
                    </div>

                    <div className="teacher-course-main-info">
                        <h1>{course.topic?.name}</h1>

                        <div className="teacher-course-meta">
                            <span>Клас: {course.topic?.gradeLevel}</span>
                            <span>Складність: {course.difficulty}</span>
                            <span>Статус: {course.status}</span>
                        </div>

                        {renderAverageStars(courseData.averageRating)}

                        <div className="student-rating-box">
                            <span>Ваша оцінка:</span>
                            {renderRatingStars()}
                        </div>
                    </div>

                    <div className="teacher-course-actions">
                        <button
                            className="teacher-course-finish-btn student-unsubscribe-btn"
                            onClick={unsubscribe}
                        >
                            Відписатися
                        </button>
                    </div>
                </div>

                {blocks.length === 0 && (
                    <div className="teacher-course-blocks">
                        <div className="recommendations-empty">
                            У курсі поки немає навчальних блоків.
                        </div>
                    </div>
                )}

                {blocks.map((block, index) => (
                    <div className="teacher-course-blocks" key={block.id}>
                        {shouldShowBlockHeader(block, index) && (
                            <h2>{getBlockHeader(block)}</h2>
                        )}

                        {block.blockType === 'THEORY' && (
                            <div className="teacher-theory-block">
                                {block.content && (
                                    <div className="teacher-theory-content">
                                        {block.content}
                                    </div>
                                )}

                                {block.imageData && (
                                    <img
                                        src={block.imageData}
                                        alt="Зображення блоку"
                                        className="teacher-theory-image"
                                    />
                                )}
                            </div>
                        )}

                        {block.blockType === 'TEST' && (
                            <div className="teacher-test-block">
                                {!activeTests[block.id] && !testResults[block.id] && (
                                    <button
                                        className="teacher-course-secondary-btn"
                                        type="button"
                                        onClick={() => startTest(block.id)}
                                    >
                                        Почати тест
                                    </button>
                                )}

                                {activeTests[block.id] && (
                                    <>
                                        {(block.questions || []).map((question, questionIndex) => (
                                            <div className="student-test-question" key={question.id}>
                                                <h4>{questionIndex + 1}. {question.questionText}</h4>

                                                <div className="student-test-options">
                                                    {(question.options || []).map(option => {
                                                        const selected =
                                                            selectedAnswers[block.id]?.[question.id] === option.id

                                                        const checked = Boolean(testResults[block.id])
                                                        const correct = option.correct

                                                        let className = 'student-test-option'

                                                        if (checked && correct) {
                                                            className += ' correct'
                                                        }

                                                        if (checked && selected && !correct) {
                                                            className += ' wrong'
                                                        }

                                                        return (
                                                            <label
                                                                className={className}
                                                                key={option.id}
                                                            >
                                                                <input
                                                                    type="radio"
                                                                    name={`question-${question.id}`}
                                                                    checked={selected}
                                                                    disabled={Boolean(testResults[block.id])}
                                                                    onChange={() =>
                                                                        selectAnswer(block.id, question.id, option.id)
                                                                    }
                                                                />

                                                                <span>{option.optionText}</span>
                                                            </label>
                                                        )
                                                    })}
                                                </div>
                                            </div>
                                        ))}

                                        {!testResults[block.id] && (
                                            <button
                                                className="teacher-course-secondary-btn"
                                                type="button"
                                                onClick={() => checkTest(block)}
                                            >
                                                Перевірити
                                            </button>
                                        )}

                                        {testResults[block.id] && (
                                            <div className="student-test-result">
                                                Результат: <strong>{testResults[block.id].score}%</strong>
                                                <br />
                                                Правильних відповідей: {testResults[block.id].correctAnswers} з {testResults[block.id].totalQuestions}
                                            </div>
                                        )}
                                    </>
                                )}
                            </div>
                        )}
                    </div>
                ))}
            </div>
        </div>
    )
}

export default StudentCoursePage