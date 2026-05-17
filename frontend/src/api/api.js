const API_BASE_URL = 'http://localhost:8080/api'

async function handleResponse(response) {
    let data = null

    try {
        data = await response.json()
    } catch {
        data = null
    }

    if (!response.ok) {
        const error = new Error(data?.message || 'Помилка запиту')
        error.reason = data?.reason
        error.email = data?.email
        throw error
    }

    return data
}

export async function apiGet(path) {
    try {
        const response = await fetch(`${API_BASE_URL}${path}`)
        return await handleResponse(response)
    } catch (error) {
        throw error
    }
}

export async function apiPost(path, body) {
    try {
        const response = await fetch(`${API_BASE_URL}${path}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(body)
        })

        return await handleResponse(response)
    } catch (error) {
        throw error
    }
}

export async function apiPut(path, body = null) {
    const options = {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json'
        }
    }

    if (body !== null) {
        options.body = JSON.stringify(body)
    }

    const response = await fetch(`${API_BASE_URL}${path}`, options)

    return await handleResponse(response)
}

export async function apiDelete(url) {
    const response = await fetch(`http://localhost:8080/api${url}`, {
        method: 'DELETE'
    })

    const data = await response.json().catch(() => ({}))

    if (!response.ok) {
        throw new Error(data.message || 'Request failed')
    }

    return data
}

export async function apiPatch(url, body = null) {
    const response = await fetch(`http://localhost:8080/api${url}`, {
        method: 'PATCH',
        headers: {
            'Content-Type': 'application/json'
        },
        body: body ? JSON.stringify(body) : null
    })

    const data = await response.json().catch(() => ({}))

    if (!response.ok) {
        throw new Error(data.message || 'Request failed')
    }

    return data
}