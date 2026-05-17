import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { apiDelete, apiGet, apiPut } from '../api/api'

function AdminCoursePage() {
    const { courseId } = useParams()

    const [courseData, setCourseData] = useState(null)
    const [blocks, setBlocks] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    const loadCourse = async () => {
        try {
            setLoading(true)
            setError('')

            const data = await apiGet(`/admin/courses/${courseId}`)
            const blocksData = await apiGet(`/admin/courses/${courseId}/blocks`)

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
    }, [courseId])

    const finishCourse = async () => {
        const confirmed = window.confirm('Ви дійсно хочете завершити курс?')

        if (!confirmed) {
            return
        }

        try {
            setError('')
            setMessage('')

            await apiPut(`/admin/courses/${courseId}/finish`)
            setMessage('Курс успішно завершено')
            await loadCourse()
        } catch (err) {
            setError(err.message || 'Не вдалося завершити курс')
        }
    }

    const deleteBlock = async (blockId) => {
        const confirmed = window.confirm('Видалити цей блок?')

        if (!confirmed) {
            return
        }

        try {
            setError('')
            setMessage('')

            await apiDelete(`/admin/course-blocks/${blockId}`)
            setMessage('Блок видалено')
            await loadCourse()
        } catch (err) {
            setError(err.message || 'Не вдалося видалити блок')
        }
    }

    const renderStars = (rating) => {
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
    const isFinished = course.status === 'FINISHED'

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
                            <span>Email: {course.teacher?.email}</span>
                        </div>

                        {renderStars(courseData.averageRating)}
                    </div>

                    <div className="teacher-course-actions">
                        <button
                            className="teacher-course-finish-btn"
                            onClick={finishCourse}
                            disabled={isFinished}
                        >
                            {isFinished ? 'Курс завершено' : 'Завершити курс'}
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

                                <div className="teacher-block-actions">
                                    <button
                                        className="teacher-course-secondary-btn danger"
                                        onClick={() => deleteBlock(block.id)}
                                    >
                                        Видалити
                                    </button>
                                </div>
                            </div>
                        )}

                        {block.blockType === 'TEST' && (
                            <div className="teacher-test-block">
                                {(block.questions || []).map((question, questionIndex) => (
                                    <div className="teacher-test-question-view" key={question.id || questionIndex}>
                                        <h4>{questionIndex + 1}. {question.questionText}</h4>

                                        <div className="teacher-test-options-view">
                                            {(question.options || []).map((option, optionIndex) => (
                                                <div
                                                    key={option.id || optionIndex}
                                                    className={option.correct
                                                        ? 'teacher-test-option-view correct'
                                                        : 'teacher-test-option-view'}
                                                >
                                                    {option.optionText}
                                                </div>
                                            ))}
                                        </div>
                                    </div>
                                ))}

                                <div className="teacher-block-actions">
                                    <button
                                        className="teacher-course-secondary-btn danger"
                                        onClick={() => deleteBlock(block.id)}
                                    >
                                        Видалити
                                    </button>
                                </div>
                            </div>
                        )}
                    </div>
                ))}
            </div>
        </div>
    )
}

export default AdminCoursePage