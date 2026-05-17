import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { apiPost } from '../api/api'

function LoginPage({ setCurrentUser }) {
    const navigate = useNavigate()

    const [form, setForm] = useState({
        email: '',
        password: ''
    })

    const [error, setError] = useState('')

    const handleChange = (event) => {
        setForm({
            ...form,
            [event.target.name]: event.target.value
        })
    }

    const handleSubmit = async (event) => {
        event.preventDefault()
        setError('')

        try {
            const user = await apiPost('/auth/login', form)

            localStorage.setItem('currentUser', JSON.stringify(user))
            setCurrentUser(user)

            if (user.role === 'ADMIN') {
                navigate('/admin')
            } else if (user.role === 'TEACHER') {
                navigate('/teacher')
            } else {
                navigate('/student')
            }
        } catch (err) {
            if (err.reason === 'TEACHER_PENDING') {
                navigate(`/teacher-waiting?email=${encodeURIComponent(err.email)}&reason=pending`)
                return
            }

            if (err.reason === 'TEACHER_REJECTED') {
                navigate(`/teacher-waiting?email=${encodeURIComponent(err.email)}&reason=rejected`)
                return
            }

            setError(err.message)
        }
    }

    return (
        <div className="auth-screen">
            <div className="auth-box">
                <img
                    src="/images/books-icon.png"
                    alt="MyMath logo"
                    className="auth-logo-img"
                />

                <h2 className="mb-4">MyMath</h2>

                <form className="auth-form" onSubmit={handleSubmit}>
                    {error && <div className="alert alert-danger py-2">{error}</div>}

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

                    <button className="btn btn-outline-dark auth-button" type="submit">
                        Увійти
                    </button>

                    <div className="auth-link">
                        Немає акаунта? <Link to="/register">Зареєструватися</Link>
                    </div>
                </form>
            </div>
        </div>
    )
}

export default LoginPage