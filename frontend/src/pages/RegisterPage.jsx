import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { apiPost } from '../api/api'

function RegisterPage() {
    const navigate = useNavigate()

    const [form, setForm] = useState({
        name: '',
        email: '',
        password: '',
        passwordConfirmation: '',
        role: 'STUDENT'
    })

    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    const handleChange = (event) => {
        setForm({
            ...form,
            [event.target.name]: event.target.value
        })
    }

    const handleSubmit = async (event) => {
        event.preventDefault()
        setError('')
        setMessage('')

        if (form.password !== form.passwordConfirmation) {
            setError('Паролі не збігаються')
            return
        }

        try {
            await apiPost('/auth/register', {
                name: form.name,
                email: form.email,
                password: form.password,
                role: form.role
            })

            if (form.role === 'TEACHER') {
                navigate(`/teacher-waiting?email=${encodeURIComponent(form.email)}&reason=pending`)
            } else {
                setMessage('Реєстрація успішна. Тепер можна увійти.')
                setTimeout(() => navigate('/login'), 1500)
            }
        } catch (err) {
            setError(err.message)
        }
    }

    return (
        <div className="auth-screen">
            <div className="auth-box auth-box-register">
                <img
                    src="/images/books-icon.png"
                    alt="MyMath logo"
                    className="auth-logo-img"
                />

                <h2 className="auth-title">Реєстрація</h2>

                <form className="auth-form" onSubmit={handleSubmit}>
                    {error && <div className="alert alert-danger py-2">{error}</div>}
                    {message && <div className="alert alert-success py-2">{message}</div>}

                    <input
                        name="name"
                        className="form-control auth-input"
                        placeholder="ім'я"
                        value={form.name}
                        onChange={handleChange}
                        required
                    />

                    <input
                        name="email"
                        type="email"
                        className="form-control auth-input"
                        placeholder="електронна пошта"
                        value={form.email}
                        onChange={handleChange}
                        required
                    />

                    <input
                        name="password"
                        type="password"
                        className="form-control auth-input"
                        placeholder="пароль"
                        value={form.password}
                        onChange={handleChange}
                        required
                    />

                    <input
                        name="passwordConfirmation"
                        type="password"
                        className="form-control auth-input"
                        placeholder="підтвердження пароля"
                        value={form.passwordConfirmation}
                        onChange={handleChange}
                        required
                    />

                    <select
                        name="role"
                        className="form-select auth-input"
                        value={form.role}
                        onChange={handleChange}
                    >
                        <option value="STUDENT">Учень</option>
                        <option value="TEACHER">Викладач</option>
                    </select>

                    <button className="auth-button" type="submit">
                        Зареєструватися
                    </button>

                    <div className="auth-link">
                        Вже маєте акаунт? <Link to="/login">Увійти</Link>
                    </div>
                </form>
            </div>
        </div>
    )
}

export default RegisterPage