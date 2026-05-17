function TeacherAvatar({ teacher }) {
    return (
        <div className="teacher-avatar">
            <div className="avatar-circle">
                {teacher?.avatarData ? (
                    <img src={teacher.avatarData} alt="Teacher avatar" />
                ) : (
                    <span>{teacher?.name?.charAt(0) || 'В'}</span>
                )}
            </div>

            <div className="teacher-name">
                {teacher?.name || 'Викладач'}
            </div>
        </div>
    )
}

export default TeacherAvatar