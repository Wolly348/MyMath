import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { apiDelete, apiGet, apiPatch, apiPost } from '../api/api'

function TeacherCoursePage({ currentUser }) {
    const { courseId } = useParams()

    const [course, setCourse] = useState(null)
    const [blocks, setBlocks] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    const [draftTheoryBlock, setDraftTheoryBlock] = useState(null)
    const [draftTestBlock, setDraftTestBlock] = useState(null)

    const [editingTheoryBlockId, setEditingTheoryBlockId] = useState(null)
    const [editTheoryContent, setEditTheoryContent] = useState('')
    const [editTheoryImageData, setEditTheoryImageData] = useState(null)

    const [editingTestBlockId, setEditingTestBlockId] = useState(null)
    const [editTestBlock, setEditTestBlock] = useState(null)

    const createEmptyQuestion = () => ({
        questionText: '',
        options: [
            { optionText: '', correct: true },
            { optionText: '', correct: false },
            { optionText: '', correct: false },
            { optionText: '', correct: false }
        ]
    })

    const loadCourse = async () => {
        if (!currentUser?.id) {
            setError('Користувача не знайдено')
            setLoading(false)
            return
        }

        try {
            setLoading(true)
            setError('')

            const courseData = await apiGet(`/teacher/courses/${courseId}?teacherId=${currentUser.id}`)
            const blocksData = await apiGet(`/teacher/courses/${courseId}/blocks?teacherId=${currentUser.id}`)

            setCourse(courseData)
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

    const finishCourse = async () => {
        const confirmed = window.confirm('Ви дійсно хочете завершити курс?')

        if (!confirmed) return

        try {
            setError('')
            setMessage('')

            await apiPatch(`/teacher/courses/${courseId}/finish?teacherId=${currentUser.id}`)
            setMessage('Курс успішно завершено')
            await loadCourse()
        } catch (err) {
            setError(err.message || 'Не вдалося завершити курс')
        }
    }

    const handleImageUpload = (event, callback) => {
        const file = event.target.files?.[0]

        if (!file) return

        const reader = new FileReader()

        reader.onload = () => {
            callback(reader.result)
        }

        reader.readAsDataURL(file)
    }

    const addTheoryDraft = () => {
        setError('')
        setMessage('')
        setDraftTestBlock(null)

        setDraftTheoryBlock({
            content: '',
            imageData: null
        })
    }

    const saveTheoryDraft = async () => {
        if (!draftTheoryBlock?.content?.trim() && !draftTheoryBlock?.imageData) {
            setError('Додайте текст або зображення до теоретичного блоку')
            return
        }

        try {
            setError('')
            setMessage('')

            await apiPost(`/teacher/course-blocks?teacherId=${currentUser.id}`, {
                courseId: Number(courseId),
                title: 'Теоретичний блок',
                blockType: 'THEORY',
                content: draftTheoryBlock.content,
                imageData: draftTheoryBlock.imageData
            })

            setDraftTheoryBlock(null)
            setMessage('Теоретичний блок збережено')
            await loadCourse()
        } catch (err) {
            setError(err.message || 'Не вдалося зберегти теоретичний блок')
        }
    }

    const startEditTheoryBlock = (block) => {
        setEditingTheoryBlockId(block.id)
        setEditTheoryContent(block.content || '')
        setEditTheoryImageData(block.imageData || null)
    }

    const cancelEditTheoryBlock = () => {
        setEditingTheoryBlockId(null)
        setEditTheoryContent('')
        setEditTheoryImageData(null)
    }

    const saveTheoryEdit = async (blockId) => {
        try {
            setError('')
            setMessage('')

            await apiPatch(`/teacher/course-blocks/${blockId}?teacherId=${currentUser.id}`, {
                content: editTheoryContent,
                imageData: editTheoryImageData
            })

            cancelEditTheoryBlock()
            setMessage('Теоретичний блок оновлено')
            await loadCourse()
        } catch (err) {
            setError(err.message || 'Не вдалося оновити теоретичний блок')
        }
    }

    const addTestDraft = () => {
        setError('')
        setMessage('')
        setDraftTheoryBlock(null)

        setDraftTestBlock({
            title: 'Тестовий блок',
            questions: [createEmptyQuestion()]
        })
    }

    const updateDraftQuestionText = (questionIndex, value) => {
        setDraftTestBlock(prev => ({
            ...prev,
            questions: prev.questions.map((question, index) =>
                index === questionIndex
                    ? { ...question, questionText: value }
                    : question
            )
        }))
    }

    const updateDraftOptionText = (questionIndex, optionIndex, value) => {
        setDraftTestBlock(prev => ({
            ...prev,
            questions: prev.questions.map((question, qIndex) => {
                if (qIndex !== questionIndex) return question

                return {
                    ...question,
                    options: question.options.map((option, oIndex) =>
                        oIndex === optionIndex
                            ? { ...option, optionText: value }
                            : option
                    )
                }
            })
        }))
    }

    const setDraftCorrectOption = (questionIndex, optionIndex) => {
        setDraftTestBlock(prev => ({
            ...prev,
            questions: prev.questions.map((question, qIndex) => {
                if (qIndex !== questionIndex) return question

                return {
                    ...question,
                    options: question.options.map((option, oIndex) => ({
                        ...option,
                        correct: oIndex === optionIndex
                    }))
                }
            })
        }))
    }

    const addDraftQuestion = () => {
        setDraftTestBlock(prev => ({
            ...prev,
            questions: [...prev.questions, createEmptyQuestion()]
        }))
    }

    const removeDraftQuestion = (questionIndex) => {
        setDraftTestBlock(prev => ({
            ...prev,
            questions: prev.questions.filter((_, index) => index !== questionIndex)
        }))
    }

    const validateTestBlock = (testBlock) => {
        if (!testBlock?.questions || testBlock.questions.length === 0) {
            setError('Додайте хоча б одне питання')
            return false
        }

        for (let i = 0; i < testBlock.questions.length; i++) {
            const question = testBlock.questions[i]

            if (!question.questionText.trim()) {
                setError(`Заповніть текст питання №${i + 1}`)
                return false
            }

            if (!question.options || question.options.length < 2) {
                setError(`Питання №${i + 1} повинно мати щонайменше два варіанти відповіді`)
                return false
            }

            for (let j = 0; j < question.options.length; j++) {
                if (!question.options[j].optionText.trim()) {
                    setError(`Заповніть варіант відповіді ${j + 1} у питанні №${i + 1}`)
                    return false
                }
            }

            const correctCount = question.options.filter(option => option.correct).length

            if (correctCount !== 1) {
                setError(`У питанні №${i + 1} має бути рівно одна правильна відповідь`)
                return false
            }
        }

        return true
    }

    const saveTestDraft = async () => {
        setError('')

        if (!validateTestBlock(draftTestBlock)) return

        try {
            setMessage('')

            await apiPost(`/teacher/course-test-blocks?teacherId=${currentUser.id}`, {
                courseId: Number(courseId),
                title: draftTestBlock.title || 'Тестовий блок',
                questions: draftTestBlock.questions
            })

            setDraftTestBlock(null)
            setMessage('Тестовий блок збережено')
            await loadCourse()
        } catch (err) {
            setError(err.message || 'Не вдалося зберегти тестовий блок')
        }
    }

    const startEditTestBlock = (block) => {
        setEditingTestBlockId(block.id)

        setEditTestBlock({
            title: block.title || 'Тестовий блок',
            questions: (block.questions || []).map(question => ({
                questionText: question.questionText || '',
                options: (question.options || []).map(option => ({
                    optionText: option.optionText || '',
                    correct: Boolean(option.correct)
                }))
            }))
        })
    }

    const cancelEditTestBlock = () => {
        setEditingTestBlockId(null)
        setEditTestBlock(null)
    }

    const updateEditQuestionText = (questionIndex, value) => {
        setEditTestBlock(prev => ({
            ...prev,
            questions: prev.questions.map((question, index) =>
                index === questionIndex
                    ? { ...question, questionText: value }
                    : question
            )
        }))
    }

    const updateEditOptionText = (questionIndex, optionIndex, value) => {
        setEditTestBlock(prev => ({
            ...prev,
            questions: prev.questions.map((question, qIndex) => {
                if (qIndex !== questionIndex) return question

                return {
                    ...question,
                    options: question.options.map((option, oIndex) =>
                        oIndex === optionIndex
                            ? { ...option, optionText: value }
                            : option
                    )
                }
            })
        }))
    }

    const setEditCorrectOption = (questionIndex, optionIndex) => {
        setEditTestBlock(prev => ({
            ...prev,
            questions: prev.questions.map((question, qIndex) => {
                if (qIndex !== questionIndex) return question

                return {
                    ...question,
                    options: question.options.map((option, oIndex) => ({
                        ...option,
                        correct: oIndex === optionIndex
                    }))
                }
            })
        }))
    }

    const addEditQuestion = () => {
        setEditTestBlock(prev => ({
            ...prev,
            questions: [...prev.questions, createEmptyQuestion()]
        }))
    }

    const removeEditQuestion = (questionIndex) => {
        setEditTestBlock(prev => ({
            ...prev,
            questions: prev.questions.filter((_, index) => index !== questionIndex)
        }))
    }

    const saveTestEdit = async (blockId) => {
        setError('')

        if (!validateTestBlock(editTestBlock)) return

        try {
            setMessage('')

            await apiPatch(`/teacher/course-test-blocks/${blockId}?teacherId=${currentUser.id}`, {
                title: editTestBlock.title || 'Тестовий блок',
                questions: editTestBlock.questions
            })

            cancelEditTestBlock()
            setMessage('Тестовий блок оновлено')
            await loadCourse()
        } catch (err) {
            setError(err.message || 'Не вдалося оновити тестовий блок')
        }
    }

    const deleteBlock = async (blockId) => {
        const confirmed = window.confirm('Видалити цей блок?')

        if (!confirmed) return

        try {
            setError('')
            setMessage('')

            await apiDelete(`/teacher/course-blocks/${blockId}?teacherId=${currentUser.id}`)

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

    const renderTestForm = ({
                                testBlock,
                                updateQuestionText,
                                updateOptionText,
                                setCorrectOption,
                                addQuestion,
                                removeQuestion,
                                save,
                                cancel,
                                saveLabel
                            }) => (
        <div className="teacher-test-editor">
            <input
                className="teacher-test-title-input"
                value={testBlock.title}
                onChange={(e) => {
                    if (testBlock === draftTestBlock) {
                        setDraftTestBlock(prev => ({ ...prev, title: e.target.value }))
                    } else {
                        setEditTestBlock(prev => ({ ...prev, title: e.target.value }))
                    }
                }}
                placeholder="Назва тестового блоку"
            />

            {testBlock.questions.map((question, questionIndex) => (
                <div className="teacher-test-question-editor" key={questionIndex}>
                    <div className="teacher-test-question-header">
                        <strong>Питання {questionIndex + 1}</strong>

                        {testBlock.questions.length > 1 && (
                            <button
                                type="button"
                                className="teacher-small-danger-btn"
                                onClick={() => removeQuestion(questionIndex)}
                            >
                                Видалити питання
                            </button>
                        )}
                    </div>

                    <textarea
                        className="teacher-test-question-input"
                        value={question.questionText}
                        onChange={(e) => updateQuestionText(questionIndex, e.target.value)}
                        placeholder="Введіть текст питання..."
                    />

                    <div className="teacher-test-options-editor">
                        {question.options.map((option, optionIndex) => (
                            <div className="teacher-test-option-editor" key={optionIndex}>
                                <input
                                    type="radio"
                                    name={`correct-${questionIndex}-${saveLabel}`}
                                    checked={option.correct}
                                    onChange={() => setCorrectOption(questionIndex, optionIndex)}
                                />

                                <input
                                    className="teacher-test-option-input"
                                    value={option.optionText}
                                    onChange={(e) =>
                                        updateOptionText(questionIndex, optionIndex, e.target.value)
                                    }
                                    placeholder={`Варіант ${optionIndex + 1}`}
                                />
                            </div>
                        ))}
                    </div>
                </div>
            ))}

            <div className="teacher-block-actions">
                <button
                    type="button"
                    className="teacher-course-secondary-btn"
                    onClick={addQuestion}
                >
                    + Додати питання
                </button>

                <button
                    type="button"
                    className="teacher-course-secondary-btn"
                    onClick={save}
                >
                    {saveLabel}
                </button>

                <button
                    type="button"
                    className="teacher-course-secondary-btn"
                    onClick={cancel}
                >
                    Скасувати
                </button>
            </div>
        </div>
    )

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

    const getLastVisibleBlockType = () => {
        if (blocks.length > 0) {
            return blocks[blocks.length - 1].blockType
        }

        return null
    }

    if (loading) {
        return (
            <div className="teacher-course-page">
                <p>Завантаження...</p>
            </div>
        )
    }

    if (error && !course) {
        return (
            <div className="teacher-course-page">
                <div className="alert alert-danger">{error}</div>
            </div>
        )
    }

    if (!course) {
        return (
            <div className="teacher-course-page">
                <div className="alert alert-warning">Курс не знайдено</div>
            </div>
        )
    }

    const isFinished = course.status === 'FINISHED'
    const lastBlockType = getLastVisibleBlockType()

    return (
        <div className="teacher-course-page">
            {message && <div className="alert alert-success teacher-course-alert">{message}</div>}
            {error && <div className="alert alert-danger teacher-course-alert">{error}</div>}

            <div className="teacher-course-page-card">
                <div className="teacher-course-header">
                    <div className="teacher-course-teacher">
                        {course.teacherAvatar ? (
                            <img
                                src={course.teacherAvatar}
                                alt="Аватар викладача"
                                className="teacher-course-avatar"
                            />
                        ) : (
                            <div className="teacher-course-avatar-placeholder">
                                {course.teacherName?.charAt(0) || 'T'}
                            </div>
                        )}

                        <div className="teacher-course-teacher-name">
                            {course.teacherName}
                        </div>
                    </div>

                    <div className="teacher-course-main-info">
                        <h1>{course.topicName}</h1>

                        <div className="teacher-course-meta">
                            <span>Клас: {course.gradeLevel}</span>
                            <span>Складність: {course.difficulty}</span>
                            <span>Статус: {course.status}</span>
                        </div>

                        {renderStars(course.averageRating)}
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

                {blocks.map((block, index) => (
                    <div className="teacher-course-blocks" key={block.id}>
                        {shouldShowBlockHeader(block, index) && (
                            <h2>{getBlockHeader(block)}</h2>
                        )}

                        {block.blockType === 'THEORY' && (
                            <div className="teacher-theory-block">
                                {editingTheoryBlockId === block.id ? (
                                    <>
                                        <textarea
                                            className="teacher-theory-textarea"
                                            value={editTheoryContent}
                                            onChange={(e) => setEditTheoryContent(e.target.value)}
                                            placeholder="Введіть теоретичний матеріал..."
                                        />

                                        {editTheoryImageData && (
                                            <img
                                                src={editTheoryImageData}
                                                alt="Зображення блоку"
                                                className="teacher-theory-image"
                                            />
                                        )}

                                        <div className="teacher-block-file-row">
                                            <input
                                                type="file"
                                                accept="image/*"
                                                onChange={(event) =>
                                                    handleImageUpload(event, setEditTheoryImageData)
                                                }
                                            />

                                            {editTheoryImageData && (
                                                <button
                                                    type="button"
                                                    className="teacher-course-secondary-btn"
                                                    onClick={() => setEditTheoryImageData(null)}
                                                >
                                                    Прибрати зображення
                                                </button>
                                            )}
                                        </div>

                                        <div className="teacher-block-actions">
                                            <button
                                                className="teacher-course-secondary-btn"
                                                onClick={() => saveTheoryEdit(block.id)}
                                            >
                                                Зберегти
                                            </button>

                                            <button
                                                className="teacher-course-secondary-btn"
                                                onClick={cancelEditTheoryBlock}
                                            >
                                                Скасувати
                                            </button>
                                        </div>
                                    </>
                                ) : (
                                    <>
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

                                        {!isFinished && (
                                            <div className="teacher-block-actions">
                                                <button
                                                    className="teacher-course-secondary-btn"
                                                    onClick={() => startEditTheoryBlock(block)}
                                                >
                                                    Змінити
                                                </button>

                                                <button
                                                    className="teacher-course-secondary-btn danger"
                                                    onClick={() => deleteBlock(block.id)}
                                                >
                                                    Видалити
                                                </button>
                                            </div>
                                        )}
                                    </>
                                )}
                            </div>
                        )}

                        {block.blockType === 'TEST' && (
                            <div className="teacher-test-block">
                                {editingTestBlockId === block.id && editTestBlock ? (
                                    renderTestForm({
                                        testBlock: editTestBlock,
                                        updateQuestionText: updateEditQuestionText,
                                        updateOptionText: updateEditOptionText,
                                        setCorrectOption: setEditCorrectOption,
                                        addQuestion: addEditQuestion,
                                        removeQuestion: removeEditQuestion,
                                        save: () => saveTestEdit(block.id),
                                        cancel: cancelEditTestBlock,
                                        saveLabel: 'Зберегти'
                                    })
                                ) : (
                                    <>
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

                                        {!isFinished && (
                                            <div className="teacher-block-actions">
                                                <button
                                                    className="teacher-course-secondary-btn"
                                                    onClick={() => startEditTestBlock(block)}
                                                >
                                                    Змінити
                                                </button>

                                                <button
                                                    className="teacher-course-secondary-btn danger"
                                                    onClick={() => deleteBlock(block.id)}
                                                >
                                                    Видалити
                                                </button>
                                            </div>
                                        )}
                                    </>
                                )}
                            </div>
                        )}
                    </div>
                ))}

                {draftTheoryBlock && !isFinished && (
                    <div className="teacher-course-blocks">
                        {lastBlockType !== 'THEORY' && <h2>Теоретичний блок</h2>}

                        <div className="teacher-theory-block draft">
                            <textarea
                                className="teacher-theory-textarea"
                                value={draftTheoryBlock.content}
                                onChange={(e) =>
                                    setDraftTheoryBlock(prev => ({
                                        ...prev,
                                        content: e.target.value
                                    }))
                                }
                                placeholder="Введіть теоретичний матеріал..."
                            />

                            {draftTheoryBlock.imageData && (
                                <img
                                    src={draftTheoryBlock.imageData}
                                    alt="Зображення блоку"
                                    className="teacher-theory-image"
                                />
                            )}

                            <div className="teacher-block-file-row">
                                <input
                                    type="file"
                                    accept="image/*"
                                    onChange={(event) =>
                                        handleImageUpload(event, (imageData) =>
                                            setDraftTheoryBlock(prev => ({
                                                ...prev,
                                                imageData
                                            }))
                                        )
                                    }
                                />

                                {draftTheoryBlock.imageData && (
                                    <button
                                        type="button"
                                        className="teacher-course-secondary-btn"
                                        onClick={() =>
                                            setDraftTheoryBlock(prev => ({
                                                ...prev,
                                                imageData: null
                                            }))
                                        }
                                    >
                                        Прибрати зображення
                                    </button>
                                )}
                            </div>

                            <div className="teacher-block-actions">
                                <button
                                    className="teacher-course-secondary-btn"
                                    onClick={saveTheoryDraft}
                                >
                                    Зберегти
                                </button>

                                <button
                                    className="teacher-course-secondary-btn"
                                    onClick={() => setDraftTheoryBlock(null)}
                                >
                                    Скасувати
                                </button>
                            </div>
                        </div>
                    </div>
                )}

                {draftTestBlock && !isFinished && (
                    <div className="teacher-course-blocks">
                        <h2>{draftTestBlock.title || 'Тестовий блок'}</h2>

                        <div className="teacher-test-block draft">
                            {renderTestForm({
                                testBlock: draftTestBlock,
                                updateQuestionText: updateDraftQuestionText,
                                updateOptionText: updateDraftOptionText,
                                setCorrectOption: setDraftCorrectOption,
                                addQuestion: addDraftQuestion,
                                removeQuestion: removeDraftQuestion,
                                save: saveTestDraft,
                                cancel: () => setDraftTestBlock(null),
                                saveLabel: 'Зберегти тестовий блок'
                            })}
                        </div>
                    </div>
                )}

                <div className="teacher-course-divider dashed"></div>

                {!isFinished && (
                    <div className="teacher-course-add-buttons">
                        <button
                            className="teacher-course-secondary-btn"
                            onClick={addTheoryDraft}
                        >
                            + Теоретичний блок
                        </button>

                        <button
                            className="teacher-course-secondary-btn"
                            onClick={addTestDraft}
                        >
                            + Тестовий блок
                        </button>
                    </div>
                )}
            </div>
        </div>
    )
}

export default TeacherCoursePage