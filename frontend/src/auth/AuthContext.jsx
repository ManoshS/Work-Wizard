import { createContext, useContext, useState, useCallback } from 'react'
import * as auth from '../api/auth'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => auth.currentUserFromStorage())

  const login = useCallback(async (username, password) => {
    setUser(await auth.login(username, password))
  }, [])

  const logout = useCallback(() => {
    auth.clearToken()
    setUser(null)
  }, [])

  const refresh = useCallback(async () => {
    setUser(await auth.refresh())
  }, [])

  return (
    <AuthContext.Provider value={{ user, login, logout, refresh }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
