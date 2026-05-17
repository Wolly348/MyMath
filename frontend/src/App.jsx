import { useEffect, useState } from 'react'
import { Navigate, Route, Routes, useLocation } from 'react-router-dom'
import PlacementTestPage from './pages/PlacementTestPage'

import Header from './components/Header'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import StudentHomePage from './pages/StudentHomePage'
import TeacherHomePage from './pages/TeacherHomePage'
import AdminHomePage from './pages/AdminHomePage'
import AdminTeacherRequestsPage from './pages/AdminTeacherRequestsPage'
import TeacherWaitingPage from './pages/TeacherWaitingPage'
import AdminUsersPage from './pages/AdminUsersPage'
import SettingsPage from './pages/SettingsPage'
import TeacherCoursePage from './pages/TeacherCoursePage'
import StudentMyCoursesPage from './pages/StudentMyCoursesPage'
import StudentCoursePage from './pages/StudentCoursePage'
import AdminCoursePage from './pages/AdminCoursePage'

function App() {
    const [currentUser, setCurrentUser] = useState(null)
    const [loaded, setLoaded] = useState(false)
    const location = useLocation()

    useEffect(() => {
        const savedUser = localStorage.getItem('currentUser')
        if (savedUser) {
            setCurrentUser(JSON.parse(savedUser))
        }
        setLoaded(true)
    }, [])

    if (!loaded) {
        return <div className="container mt-5">Завантаження...</div>
    }

    const isAuthPage = location.pathname === '/login' || location.pathname === '/register'

    const getHomePathByRole = (user) => {
        if (!user) return '/login'
        if (user.role === 'ADMIN') return '/admin'
        if (user.role === 'TEACHER') return '/teacher'
        return '/student'
    }

    return (
        <>
            {!isAuthPage && currentUser && (
                <Header currentUser={currentUser} setCurrentUser={setCurrentUser} />
            )}

            <main>
                <Routes>
                    <Route
                        path="/"
                        element={<Navigate to={getHomePathByRole(currentUser)} replace />}
                    />

                    <Route
                        path="/login"
                        element={
                            currentUser
                                ? <Navigate to={getHomePathByRole(currentUser)} replace />
                                : <LoginPage setCurrentUser={setCurrentUser} />
                        }
                    />

                    <Route
                        path="/register"
                        element={
                            currentUser
                                ? <Navigate to={getHomePathByRole(currentUser)} replace />
                                : <RegisterPage />
                        }
                    />

                    <Route
                        path="/student"
                        element={
                            currentUser?.role === 'STUDENT'
                                ? <StudentHomePage currentUser={currentUser} />
                                : <Navigate to="/login" replace />
                        }
                    />

                    <Route
                        path="/placement-test"
                        element={
                            currentUser?.role === 'STUDENT'
                                ? <PlacementTestPage currentUser={currentUser} />
                                : <Navigate to="/login" replace />
                        }
                    />

                    <Route
                        path="/teacher"
                        element={
                            currentUser?.role === 'TEACHER'
                                ? <TeacherHomePage currentUser={currentUser} />
                                : <Navigate to="/login" replace />
                        }
                    />

                    <Route
                        path="/teacher-waiting"
                        element={<TeacherWaitingPage />}
                    />

                    <Route
                        path="/admin"
                        element={
                            currentUser?.role === 'ADMIN'
                                ? <AdminHomePage currentUser={currentUser} />
                                : <Navigate to="/login" replace />
                        }
                    />

                    <Route
                        path="/admin/teacher-requests"
                        element={
                            currentUser?.role === 'ADMIN'
                                ? <AdminTeacherRequestsPage currentUser={currentUser} />
                                : <Navigate to="/login" replace />
                        }
                    />

                    <Route
                        path="/admin/users"
                        element={
                            currentUser?.role === 'ADMIN'
                                ? <AdminUsersPage currentUser={currentUser} />
                                : <Navigate to="/login" replace />
                        }
                    />

                    <Route
                        path="/settings"
                        element={
                            currentUser
                                ? <SettingsPage currentUser={currentUser} setCurrentUser={setCurrentUser} />
                                : <Navigate to="/login" replace />
                        }
                    />

                    <Route
                        path="/teacher/courses/:courseId"
                        element={<TeacherCoursePage currentUser={currentUser} />}
                    />

                    <Route
                        path="/student/my-courses"
                        element={
                            currentUser?.role === 'STUDENT'
                                ? <StudentMyCoursesPage currentUser={currentUser} />
                                : <Navigate to="/login" replace />
                        }
                    />

                    <Route
                        path="/student/courses/:courseId"
                        element={
                            currentUser?.role === 'STUDENT'
                                ? <StudentCoursePage currentUser={currentUser} />
                                : <Navigate to="/login" replace />
                        }
                    />

                    <Route
                        path="/admin/courses/:courseId"
                        element={
                            currentUser?.role === 'ADMIN'
                                ? <AdminCoursePage currentUser={currentUser} />
                                : <Navigate to="/login" replace />
                        }
                    />
                </Routes>
            </main>
        </>
    )
}

export default App
