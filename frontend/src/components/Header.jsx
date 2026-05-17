import { useState } from 'react'
import { useNavigate } from 'react-router-dom'

function Header({ currentUser, setCurrentUser }) {
    const navigate = useNavigate()
    const [menuOpen, setMenuOpen] = useState(false)

    const logout = () => {
        localStorage.removeItem('currentUser')
        setCurrentUser(null)
        navigate('/login')
    }

    return (
        <header className="app-header">
            <div className="header-brand" onClick={() => navigate('/')}>
                <img src="/images/books-icon.png" alt="MyMath logo" />
                <span>MyMath</span>
            </div>

            <div className="header-menu-wrapper">
                <button
                    type="button"
                    className="hamburger-button"
                    onClick={() => setMenuOpen(!menuOpen)}
                    aria-label="Відкрити меню"
                >
                    <svg
                        className="hamburger-icon"
                        viewBox="0 0 32 32"
                        width="32"
                        height="32"
                        aria-hidden="true"
                    >
                        <line x1="5" y1="8" x2="27" y2="8" />
                        <line x1="5" y1="16" x2="27" y2="16" />
                        <line x1="5" y1="24" x2="27" y2="24" />
                    </svg>
                </button>

                {menuOpen && (
                    <div className="dropdown-menu-custom">
                        <div className="dropdown-user dropdown-user-with-avatar">
                            <div className="dropdown-avatar">
                                {currentUser?.avatarData ? (
                                    <img src={currentUser.avatarData} alt="Avatar" />
                                ) : (
                                    <span>{currentUser?.name?.charAt(0) || 'К'}</span>
                                )}
                            </div>

                            <div>
                                <div className="dropdown-user-name">
                                    {currentUser?.name}
                                </div>
                                <div className="dropdown-user-role">
                                    {currentUser?.role}
                                </div>
                            </div>
                        </div>

                        {currentUser?.role === 'STUDENT' && (
                            <button
                                className="dropdown-item-custom"
                                onClick={() => {
                                    setMenuOpen(false)
                                    navigate('/student/my-courses')
                                }}
                            >
                                Мої курси
                            </button>
                        )}

                        {currentUser?.role === 'ADMIN' && (
                            <button
                                className="dropdown-item-custom"
                                onClick={() => {
                                    setMenuOpen(false)
                                    navigate('/admin/teacher-requests')
                                }}
                            >
                                Заявки викладачів
                            </button>
                        )}

                        {currentUser?.role === 'ADMIN' && (
                            <button
                                className="dropdown-item-custom"
                                onClick={() => {
                                    setMenuOpen(false)
                                    navigate('/admin/users')
                                }}
                            >
                                Користувачі
                            </button>
                        )}

                        <button
                            className="dropdown-item-custom"
                            onClick={() => {
                                setMenuOpen(false)
                                navigate('/settings')
                            }}
                        >
                            Налаштування
                        </button>

                        <button className="dropdown-item-custom" onClick={logout}>
                            Вийти
                        </button>
                    </div>
                )}
            </div>
        </header>
    )
}

export default Header