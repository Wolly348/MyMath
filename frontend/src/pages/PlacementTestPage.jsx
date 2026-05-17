import { useState } from 'react'
import { apiGet, apiPost } from '../api/api'
import RecommendedCourseCard from '../components/RecommendedCourseCard'

function PlacementTestPage({ currentUser }) {
    const [gradeLevel, setGradeLevel] = useState(7)
    const [difficulty, setDifficulty] = useState('LOW')

    const [questions, setQuestions] = useState([])
    const [answers, setAnswers] = useState({})

    const [loading, setLoading] = useState(false)
    const [testStarted, setTestStarted] = useState(false)
    const [result, setResult] = useState(null)
    const [error, setError] = useState('')

    const startTest = async () => {
        setLoading(true)
        setError('')
        setResult(null)
        setAnswers({})

        try {
            const loadedQuestions = await apiGet(
                `/placement-tests/questions?gradeLevel=${gradeLevel}&difficulty=${difficulty}`
            )

            setQuestions(loadedQuestions)
            setTestStarted(true)
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    const selectAnswer = (questionId, optionId) => {
        setAnswers({
            ...answers,
            [questionId]: optionId
        })
    }

    const submitTest = async () => {
        setError('')

        if (questions.length === 0) {
            setError('Немає питань для тестування')
            return
        }

        if (Object.keys(answers).length < questions.length) {
            setError('Дайте відповідь на всі питання')
            return
        }

        const payload = {
            userId: currentUser.id,
            gradeLevel: Number(gradeLevel),
            difficulty,
            answers: questions.map(question => ({
                placementQuestionId: question.id,
                selectedAnswerOptionId: answers[question.id]
            }))
        }

        try {
            const data = await apiPost('/placement-tests/submit', payload)
            setResult(data)
        } catch (err) {
            setError(err.message)
        }
    }

    const restartTest = () => {
        setTestStarted(false)
        setQuestions([])
        setAnswers({})
        setResult(null)
        setError('')
    }

    if (result) {
        return (
            <div className="recommendations-page">
                <div className="recommendations-header">
                    <h2>
                        {result.perfectResult
                            ? 'Результат тестування'
                            : 'Рекомендовані курси'}
                    </h2>

                    <p>
                        {result.perfectResult
                            ? 'Система проаналізувала результат вхідного тестування.'
                            : 'Система підібрала курси на основі результатів вхідного тестування.'}
                    </p>
                </div>

                {result.perfectResult ? (
                    <div className="recommendations-empty">
                        <h3>Відмінний результат!</h3>

                        <p>
                            {result.message || 'Ви пройшли вхідне тестування без помилок. Рекомендовані курси не потрібні.'}
                        </p>

                        <p>
                            Ваш результат: <strong>{result.score}%</strong>
                        </p>

                        <button
                            className="btn btn-dark mt-3"
                            type="button"
                            onClick={restartTest}
                        >
                            Пройти тест ще раз
                        </button>
                    </div>
                ) : (
                    <>
                        {result.recommendedTopic && (
                            <div className="recommendations-topic">
                                Рекомендована тема: <strong>{result.recommendedTopic.name}</strong>
                            </div>
                        )}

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
                    </>
                )}
            </div>
        )
    }

    return (
        <div className="page-shell">
            <div className="test-card">
                <h2 className="mb-4">Вхідне тестування</h2>

                {error && <div className="alert alert-danger">{error}</div>}

                {!testStarted && (
                    <>
                        <p className="text-muted mb-4">
                            Оберіть клас навчання та рівень складності. Система сформує тест із випадкових питань, що зберігаються в базі даних.
                        </p>

                        <div className="row">
                            <div className="col-md-6 mb-3">
                                <label className="form-label">Клас</label>
                                <select
                                    className="form-select"
                                    value={gradeLevel}
                                    onChange={(e) => setGradeLevel(Number(e.target.value))}
                                >
                                    <option value="7">7 клас</option>
                                    <option value="8">8 клас</option>
                                    <option value="9">9 клас</option>
                                </select>
                            </div>

                            <div className="col-md-6 mb-3">
                                <label className="form-label">Складність</label>
                                <select
                                    className="form-select"
                                    value={difficulty}
                                    onChange={(e) => setDifficulty(e.target.value)}
                                >
                                    <option value="LOW">Низька</option>
                                    <option value="MEDIUM">Середня</option>
                                    <option value="HIGH">Висока</option>
                                </select>
                            </div>
                        </div>

                        <button
                            className="btn btn-dark w-100 mt-2"
                            onClick={startTest}
                            disabled={loading}
                        >
                            {loading ? 'Завантаження...' : 'Почати тест'}
                        </button>
                    </>
                )}

                {testStarted && (
                    <>
                        <div className="test-meta mb-4">
                            <span><strong>Клас:</strong> {gradeLevel}</span>
                            <span><strong>Складність:</strong> {difficulty}</span>
                        </div>

                        {questions.length === 0 && (
                            <div className="alert alert-info">
                                Питання для вибраних параметрів відсутні.
                            </div>
                        )}

                        {questions.map((question, index) => (
                            <div className="question-box" key={question.id}>
                                <h5>
                                    {index + 1}. {question.questionText}
                                </h5>

                                <div className="mt-3">
                                    {(question.options || []).map(option => (
                                        <label className="answer-option" key={option.id}>
                                            <input
                                                type="radio"
                                                name={`question-${question.id}`}
                                                checked={answers[question.id] === option.id}
                                                onChange={() => selectAnswer(question.id, option.id)}
                                            />
                                            <span>{option.optionText}</span>
                                        </label>
                                    ))}
                                </div>
                            </div>
                        ))}

                        {questions.length > 0 && (
                            <button className="btn btn-dark w-100 mt-3" onClick={submitTest}>
                                Завершити тест
                            </button>
                        )}

                        <button className="btn btn-outline-secondary w-100 mt-2" onClick={restartTest}>
                            Змінити параметри
                        </button>
                    </>
                )}
            </div>
        </div>
    )
}

export default PlacementTestPage