import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiDelete, apiPut } from '../api/api'

function SettingsPage({ currentUser, setCurrentUser }) {
    const navigate = useNavigate()

    const [form, setForm] = useState({
        name: currentUser.name || '',
        email: currentUser.email || '',
        oldPassword: '',
        newPassword: ''
    })

    const [avatarPreview, setAvatarPreview] = useState(currentUser.avatarData || '')
    const [avatarData, setAvatarData] = useState(currentUser.avatarData || '')

    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    const handleChange = (event) => {
        setForm({
            ...form,
            [event.target.name]: event.target.value
        })
    }

    const handleAvatarChange = (event) => {
        const file = event.target.files[0]

        if (!file) {
            return
        }

        if (!file.type.startsWith('image/')) {
            setError('Оберіть файл зображення')
            return
        }

        if (file.size > 1024 * 1024) {
            setError('Розмір аватарки не повинен перевищувати 1 МБ')
            return
        }

        const reader = new FileReader()

        reader.onload = () => {
            setAvatarData(reader.result)
            setAvatarPreview(reader.result)
            setError('')
        }

        reader.readAsDataURL(file)
    }

    const removeAvatar = () => {
        setAvatarData('')
        setAvatarPreview('')
    }

    const saveSettings = async (event) => {
        event.preventDefault()
        setError('')
        setMessage('')

        try {
            const updatedUser = await apiPut('/users/settings', {
                userId: currentUser.id,
                name: form.name,
                email: form.email,
                oldPassword: form.oldPassword,
                newPassword: form.newPassword,
                avatarData
            })

            localStorage.setItem('currentUser', JSON.stringify(updatedUser))
            setCurrentUser(updatedUser)

            setForm({
                ...form,
                oldPassword: '',
                newPassword: ''
            })

            setMessage('Налаштування успішно збережено')
        } catch (err) {
            setError(err.message)
        }
    }

    const deleteAccount = async () => {
        const confirmed = window.confirm('Ви дійсно хочете видалити акаунт? Цю дію неможливо скасувати.')

        if (!confirmed) {
            return
        }

        setError('')
        setMessage('')

        try {
            await apiDelete(`/users/${currentUser.id}`)

            localStorage.removeItem('currentUser')
            setCurrentUser(null)
            navigate('/login')
        } catch (err) {
            setError(err.message)
        }
    }

    return (
        <div className="settings-page">
            <div className="settings-card">
                <h2>Налаштування профілю</h2>

                <p className="settings-subtitle">
                    Змініть електронну пошту, пароль або аватарку облікового запису.
                </p>

                {error && <div className="alert alert-danger">{error}</div>}
                {message && <div className="alert alert-success">{message}</div>}

                <form onSubmit={saveSettings}>
                    <div className="settings-avatar-section">
                        <div className="settings-avatar-preview">
                            {avatarPreview ? (
                                <img src={avatarPreview} alt="Avatar" />
                            ) : (
                                <span>{currentUser.name?.charAt(0) || 'К'}</span>
                            )}
                        </div>

                        <div>
                            <label className="form-label">Аватарка</label>

                            <input
                                type="file"
                                className="form-control"
                                accept="image/*"
                                onChange={handleAvatarChange}
                            />

                            {avatarPreview && (
                                <button
                                    type="button"
                                    className="btn btn-outline-secondary btn-sm mt-2"
                                    onClick={removeAvatar}
                                >
                                    Прибрати аватарку
                                </button>
                            )}
                        </div>
                    </div>

                    <div className="mb-3">
                        <label className="form-label">Ім'я</label>
                        <input
                            name="name"
                            type="text"
                            className="form-control"
                            value={form.name}
                            onChange={handleChange}
                            required
                        />
                    </div>

                    <div className="mb-3">
                        <label className="form-label">Електронна пошта</label>
                        <input
                            name="email"
                            type="email"
                            className="form-control"
                            value={form.email}
                            onChange={handleChange}
                            required
                        />
                    </div>

                    <hr />

                    <div className="mb-3">
                        <label className="form-label">Поточний пароль</label>
                        <input
                            name="oldPassword"
                            type="password"
                            className="form-control"
                            value={form.oldPassword}
                            onChange={handleChange}
                            placeholder="Потрібен лише для зміни пароля"
                        />
                    </div>

                    <div className="mb-3">
                        <label className="form-label">Новий пароль</label>
                        <input
                            name="newPassword"
                            type="password"
                            className="form-control"
                            value={form.newPassword}
                            onChange={handleChange}
                            placeholder="Залиште порожнім, якщо не змінюєте пароль"
                        />
                    </div>

                    <button className="btn btn-dark w-100" type="submit">
                        Зберегти зміни
                    </button>
                </form>

                <button
                    className="btn btn-outline-danger w-100 mt-3"
                    onClick={deleteAccount}
                >
                    Видалити акаунт
                </button>
            </div>
        </div>
    )
}

export default SettingsPage