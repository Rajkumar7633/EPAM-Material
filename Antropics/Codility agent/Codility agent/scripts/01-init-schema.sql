-- Core Assessment Platform Database Schema
-- Version 1: Initial schema with all service tables

-- ============================================================================
-- Auth Service Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL CHECK (role IN ('admin', 'candidate')),
    status VARCHAR(50) DEFAULT 'active' CHECK (status IN ('active', 'inactive', 'suspended')),
    email_verified BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);

-- ============================================================================
-- Test Management Service Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS tests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(255) NOT NULL,
    description TEXT,
    created_by UUID NOT NULL REFERENCES users(id),
    difficulty VARCHAR(50) NOT NULL CHECK (difficulty IN ('Easy', 'Medium', 'Hard')),
    duration_minutes INT NOT NULL,
    status VARCHAR(50) DEFAULT 'draft' CHECK (status IN ('draft', 'active', 'archived')),
    max_score INT DEFAULT 100,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_tests_created_by ON tests(created_by);
CREATE INDEX idx_tests_status ON tests(status);

CREATE TABLE IF NOT EXISTS questions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    test_id UUID NOT NULL REFERENCES tests(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    difficulty VARCHAR(50) NOT NULL CHECK (difficulty IN ('Easy', 'Medium', 'Hard')),
    question_type VARCHAR(50) NOT NULL CHECK (question_type IN ('code', 'mcq', 'essay')),
    template_code TEXT,
    solution_code TEXT,
    points INT DEFAULT 10,
    order_index INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_questions_test_id ON questions(test_id);
CREATE INDEX idx_questions_order ON questions(test_id, order_index);

CREATE TABLE IF NOT EXISTS question_constraints (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    question_id UUID NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    constraint_text TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_question_constraints_question_id ON question_constraints(question_id);

CREATE TABLE IF NOT EXISTS question_examples (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    question_id UUID NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    input_text TEXT NOT NULL,
    output_text TEXT NOT NULL,
    explanation TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_question_examples_question_id ON question_examples(question_id);

CREATE TABLE IF NOT EXISTS test_cases (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    question_id UUID NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    input_text TEXT NOT NULL,
    expected_output TEXT NOT NULL,
    is_visible BOOLEAN DEFAULT true,
    timeout_seconds INT DEFAULT 5,
    memory_limit_mb INT DEFAULT 256,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_test_cases_question_id ON test_cases(question_id);

-- ============================================================================
-- Candidate Service Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS test_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    test_id UUID NOT NULL REFERENCES tests(id),
    candidate_id UUID NOT NULL REFERENCES users(id),
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    submitted_at TIMESTAMP,
    status VARCHAR(50) DEFAULT 'in_progress' CHECK (status IN ('not_started', 'in_progress', 'submitted', 'graded')),
    submission_data JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_test_sessions_candidate_id ON test_sessions(candidate_id);
CREATE INDEX idx_test_sessions_test_id ON test_sessions(test_id);
CREATE INDEX idx_test_sessions_status ON test_sessions(status);

CREATE TABLE IF NOT EXISTS question_submissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id UUID NOT NULL REFERENCES test_sessions(id) ON DELETE CASCADE,
    question_id UUID NOT NULL REFERENCES questions(id),
    submitted_code TEXT,
    submitted_answer TEXT,
    submission_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_final BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_question_submissions_session_id ON question_submissions(session_id);
CREATE INDEX idx_question_submissions_question_id ON question_submissions(question_id);

CREATE TABLE IF NOT EXISTS candidate_invitations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    test_id UUID NOT NULL REFERENCES tests(id),
    candidate_email VARCHAR(255) NOT NULL,
    invited_by UUID NOT NULL REFERENCES users(id),
    status VARCHAR(50) DEFAULT 'pending' CHECK (status IN ('pending', 'accepted', 'rejected', 'expired')),
    token VARCHAR(255) UNIQUE,
    expires_at TIMESTAMP,
    accepted_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_candidate_invitations_email ON candidate_invitations(candidate_email);
CREATE INDEX idx_candidate_invitations_test_id ON candidate_invitations(test_id);
CREATE INDEX idx_candidate_invitations_status ON candidate_invitations(status);

-- ============================================================================
-- Execution Service Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS code_executions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    submission_id UUID NOT NULL REFERENCES question_submissions(id),
    language VARCHAR(50) NOT NULL,
    code TEXT NOT NULL,
    status VARCHAR(50) DEFAULT 'queued' CHECK (status IN ('queued', 'running', 'completed', 'failed', 'timeout')),
    exit_code INT,
    stdout TEXT,
    stderr TEXT,
    execution_time_ms INT,
    memory_used_mb INT,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_code_executions_submission_id ON code_executions(submission_id);
CREATE INDEX idx_code_executions_status ON code_executions(status);

CREATE TABLE IF NOT EXISTS execution_test_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    execution_id UUID NOT NULL REFERENCES code_executions(id) ON DELETE CASCADE,
    test_case_id UUID NOT NULL REFERENCES test_cases(id),
    passed BOOLEAN NOT NULL,
    expected_output TEXT,
    actual_output TEXT,
    error_message TEXT,
    execution_time_ms INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_execution_test_results_execution_id ON execution_test_results(execution_id);

-- ============================================================================
-- Scoring Service Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS test_scores (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id UUID NOT NULL REFERENCES test_sessions(id) ON DELETE CASCADE,
    test_id UUID NOT NULL REFERENCES tests(id),
    candidate_id UUID NOT NULL REFERENCES users(id),
    total_score INT NOT NULL,
    max_score INT NOT NULL,
    percentage NUMERIC(5, 2),
    status VARCHAR(50) DEFAULT 'pending' CHECK (status IN ('pending', 'calculated', 'reviewed')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_test_scores_session_id ON test_scores(session_id);
CREATE INDEX idx_test_scores_candidate_id ON test_scores(candidate_id);
CREATE INDEX idx_test_scores_test_id ON test_scores(test_id);

CREATE TABLE IF NOT EXISTS question_scores (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id UUID NOT NULL REFERENCES test_sessions(id) ON DELETE CASCADE,
    question_id UUID NOT NULL REFERENCES questions(id),
    points_earned INT DEFAULT 0,
    max_points INT NOT NULL,
    test_cases_passed INT DEFAULT 0,
    test_cases_total INT NOT NULL,
    manual_review_required BOOLEAN DEFAULT false,
    reviewer_notes TEXT,
    reviewed_by UUID REFERENCES users(id),
    reviewed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_question_scores_session_id ON question_scores(session_id);
CREATE INDEX idx_question_scores_question_id ON question_scores(question_id);

CREATE TABLE IF NOT EXISTS feedback_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id UUID NOT NULL REFERENCES test_sessions(id) ON DELETE CASCADE,
    question_id UUID NOT NULL REFERENCES questions(id),
    feedback_type VARCHAR(50) NOT NULL CHECK (feedback_type IN ('automated', 'ai_generated', 'manual')),
    content TEXT NOT NULL,
    generated_by VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_feedback_records_session_id ON feedback_records(session_id);
CREATE INDEX idx_feedback_records_question_id ON feedback_records(question_id);

-- ============================================================================
-- Analytics Tables
-- ============================================================================

CREATE TABLE IF NOT EXISTS test_statistics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    test_id UUID NOT NULL REFERENCES tests(id),
    total_submissions INT DEFAULT 0,
    average_score NUMERIC(5, 2),
    highest_score INT,
    lowest_score INT,
    avg_completion_time_minutes INT,
    last_calculated TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_test_statistics_test_id ON test_statistics(test_id);

-- ============================================================================
-- Indexes for Performance
-- ============================================================================

CREATE INDEX idx_users_created_at ON users(created_at);
CREATE INDEX idx_tests_created_at ON tests(created_at);
CREATE INDEX idx_test_sessions_created_at ON test_sessions(created_at);
CREATE INDEX idx_test_sessions_submitted_at ON test_sessions(submitted_at);

-- ============================================================================
-- Functions and Triggers
-- ============================================================================

-- Update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_tests_updated_at BEFORE UPDATE ON tests
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_questions_updated_at BEFORE UPDATE ON questions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_test_sessions_updated_at BEFORE UPDATE ON test_sessions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_test_scores_updated_at BEFORE UPDATE ON test_scores
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_question_scores_updated_at BEFORE UPDATE ON question_scores
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_test_statistics_updated_at BEFORE UPDATE ON test_statistics
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- Initial Data
-- ============================================================================

-- Create demo admin user (password: "password" - bcrypt hash)
INSERT INTO users (email, password_hash, name, role, email_verified)
VALUES ('admin@example.com', '$2b$10$N9qo8uLOickgxzH8aycI1eYHsj0NYxKcEAB2cWpKVdqJFRgx1WMUi', 'Admin User', 'admin', true)
ON CONFLICT (email) DO NOTHING;

-- Create demo candidate user
INSERT INTO users (email, password_hash, name, role, email_verified)
VALUES ('candidate@example.com', '$2b$10$N9qo8uLOickgxzH8aycI1eYHsj0NYxKcEAB2cWpKVdqJFRgx1WMUi', 'Candidate User', 'candidate', true)
ON CONFLICT (email) DO NOTHING;
