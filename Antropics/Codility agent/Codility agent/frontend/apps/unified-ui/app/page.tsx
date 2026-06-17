'use client'

import { useEffect, useState } from 'react'
import { useRouter } from 'next/navigation'

export default function Home() {
  const [userRole, setUserRole] = useState<'admin' | 'candidate' | null>(null)
  const [loading, setLoading] = useState(true)
  const router = useRouter()

  useEffect(() => {
    // Check if user is authenticated and determine role
    const checkAuth = async () => {
      try {
        const token = localStorage.getItem('authToken')
        if (!token) {
          // Redirect to login page
          router.push('/login')
          return
        }

        // Verify token and get user role
        const response = await fetch('/api/auth/verify', {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        })

        if (response.ok) {
          const data = await response.json()
          setUserRole(data.role)
          
          // Redirect based on role
          if (data.role === 'admin') {
            router.push('/admin/dashboard')
          } else if (data.role === 'candidate') {
            router.push('/candidate/dashboard')
          }
        } else {
          // Token invalid, redirect to login
          localStorage.removeItem('authToken')
          router.push('/login')
        }
      } catch (error) {
        console.error('Auth check failed:', error)
        router.push('/login')
      } finally {
        setLoading(false)
      }
    }

    checkAuth()
  }, [router])

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-32 w-32 border-b-2 border-blue-600"></div>
      </div>
    )
  }

  return (
    <div className="min-h-screen flex items-center justify-center">
      <div className="text-center">
        <h1 className="text-4xl font-bold text-gray-900 mb-4">CodEval Platform</h1>
        <p className="text-lg text-gray-600">Redirecting to your dashboard...</p>
      </div>
    </div>
  )
}
