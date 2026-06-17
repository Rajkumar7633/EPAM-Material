import { NextRequest, NextResponse } from 'next/server';

export async function POST(request: NextRequest) {
  try {
    const body = await request.json();
    const { email, password } = body;

    // Validate input
    if (!email || !password) {
      return NextResponse.json(
        { error: 'Email and password are required' },
        { status: 400 }
      );
    }

    // In production, call your Spring Boot auth service
    // For now, mock response
    if (email === 'admin@epam.com' && password === 'password') {
      return NextResponse.json({
        success: true,
        user: {
          id: '550e8400-e29b-41d4-a716-446655440000',
          email: 'admin@epam.com',
          name: 'Admin User',
          role: 'ADMIN',
        },
        token: 'mock-jwt-token',
      });
    } else if (email === 'candidate@epam.com' && password === 'password') {
      return NextResponse.json({
        success: true,
        user: {
          id: '550e8400-e29b-41d4-a716-446655440001',
          email: 'candidate@epam.com',
          name: 'Candidate User',
          role: 'USER',
        },
        token: 'mock-jwt-token',
      });
    }

    return NextResponse.json(
      { error: 'Invalid credentials' },
      { status: 401 }
    );
  } catch (error) {
    return NextResponse.json(
      { error: 'Internal server error' },
      { status: 500 }
    );
  }
}
