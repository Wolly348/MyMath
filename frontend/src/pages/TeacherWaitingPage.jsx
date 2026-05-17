import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { useState } from 'react'
import { apiDelete, apiPost } from '../api/api'

function TeacherWaitingPage() {
    const [searchParams] = useSearchParams()
    const navigate = useNavigate()

    const email = searchParams.get('email') || ''
    const reason = searchParams.get('reason') || 'pending'

    const [message, setMessage] = useState('')
    const [error, setError] = useState('')

    const rejected = reason === 'rejected'

    const reapply = async () => {
        setMessage('')
        setError('')

        try {
            const response = await apiPost('/auth/teacher-request/reapply', { email })
            setMessage(response.message || 'Заявку повторно подано')
        } catch (err) {
            setError(err.message)
        }
    }

    const deleteProfile = async () => {
        const confirmed = window.confirm('Ви дійсно хочете видалити профіль? Цю дію неможливо скасувати.')

        if (!confirmed) {
            return
        }

        setMessage('')
        setError('')

        try {
            await apiDelete(`/auth/teacher-account?email=${encodeURIComponent(email)}`)
            navigate('/login')
        } catch (err) {
            setError(err.message)
        }
    }

    return (
        <div className="teacher-waiting-page">
            <div className="teacher-waiting-card">
                <img
                    src="/images/books-icon.png"
                    alt="MyMath logo"
                    className="auth-logo-img"
                />

                <h2>
                    {rejected ? 'Заявку відхилено' : 'Заявка очікує розгляду'}
                </h2>

                {!rejected ? (
                    <>
                        <p>
                            Ви зареєструвалися як викладач. Для отримання доступу до кабінету викладача
                            необхідно підтвердити вашу професійну діяльність.
                        </p>

                        <p>
                            Напишіть адміністратору на електронну пошту або в Telegram та надішліть
                            інформацію, яка підтверджує, що ви є викладачем. Після перевірки адміністратор
                            підтвердить вашу заявку, і ви зможете увійти до системи.
                        </p>
                    </>
                ) : (
                    <>
                        <p>
                            Вашу попередню заявку було відхилено адміністратором.
                        </p>

                        <p>
                            Ви можете звернутися до адміністратора для уточнення причини відхилення,
                            надати додаткову інформацію та подати заявку ще раз.
                        </p>
                    </>
                )}

                <div className="teacher-contact-box">
                    <div>
                        <strong>Email адміністратора:</strong>
                        <br />
                        admin@mymath.com
                    </div>

                    <div>
                        <strong>Telegram адміністратора:</strong>
                        <br />
                        @mymath_admin
                    </div>

                    {email && (
                        <div>
                            <strong>Ваш email:</strong>
                            <br />
                            {email}
                        </div>
                    )}
                </div>

                {error && <div className="alert alert-danger mt-3">{error}</div>}
                {message && <div className="alert alert-success mt-3">{message}</div>}

                {rejected && (
                    <button className="btn btn-dark w-100 mt-3" onClick={reapply}>
                        Подати заявку ще раз
                    </button>
                )}

                <button
                    className="btn btn-outline-danger w-100 mt-3"
                    onClick={deleteProfile}
                >
                    Видалити профіль
                </button>

                <Link to="/login" className="btn btn-outline-dark w-100 mt-3">
                    Повернутися до авторизації
                </Link>
            </div>
        </div>
    )
}

export default TeacherWaitingPage