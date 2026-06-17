-- CodEval Complete Database Schema
-- PostgreSQL 12+

-- Drop existing tables if they exist
DROP TABLE IF EXISTS submission_results CASCADE;
DROP TABLE IF EXISTS test_case_results CASCADE;
DROP TABLE IF EXISTS test_cases CASCADE;
DROP TABLE IF EXISTS submissions CASCADE;
DROP TABLE IF EXISTS assessment_users CASCADE;
DROP TABLE IF EXISTS assessments CASCADE;
DROP TABLE IF EXISTS question_versions CASCADE;
DROP TABLE IF EXISTS questions CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- Users table with EPAM email authentication
CREATE TABLE users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email VARCHAR(255) UNIQUE NOT NULL,
  name VARCHAR(255) NOT NULL,
  role VARCHAR(50) NOT NULL CHECK (role IN ('ADMIN', 'USER')),
  password_hash VARCHAR(255),
  is_active BOOLEAN DEFAULT true,
  last_login TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT epam_email CHECK (email LIKE '%@epam.com%' OR email LIKE '%@example.com%')
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);

-- Questions table with drafts and versions
CREATE TABLE questions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  title VARCHAR(500) NOT NULL,
  description TEXT NOT NULL,
  problem_statement TEXT NOT NULL,
  example_input TEXT,
  example_output TEXT,
  difficulty VARCHAR(20) NOT NULL CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD')),
  topic VARCHAR(100) NOT NULL,
  subtopic VARCHAR(100),
  created_by UUID NOT NULL REFERENCES users(id),
  is_draft BOOLEAN DEFAULT true,
  version INTEGER DEFAULT 1,
  status VARCHAR(50) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
  sample_code TEXT,
  explanation TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_questions_created_by ON questions(created_by);
CREATE INDEX idx_questions_difficulty ON questions(difficulty);
CREATE INDEX idx_questions_topic ON questions(topic);
CREATE INDEX idx_questions_status ON questions(status);

-- Question versions for history tracking
CREATE TABLE question_versions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  question_id UUID NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
  version INTEGER NOT NULL,
  title VARCHAR(500),
  description TEXT,
  problem_statement TEXT,
  example_input TEXT,
  example_output TEXT,
  sample_code TEXT,
  explanation TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE(question_id, version)
);

-- Assessments table
CREATE TABLE assessments (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  title VARCHAR(500) NOT NULL,
  description TEXT,
  created_by UUID NOT NULL REFERENCES users(id),
  duration_minutes INTEGER NOT NULL DEFAULT 60,
  max_submissions INTEGER NOT NULL DEFAULT 3,
  start_time TIMESTAMP,
  end_time TIMESTAMP,
  is_published BOOLEAN DEFAULT false,
  status VARCHAR(50) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'CLOSED')),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_assessments_created_by ON assessments(created_by);
CREATE INDEX idx_assessments_status ON assessments(status);
CREATE INDEX idx_assessments_dates ON assessments(start_time, end_time);

-- Questions in assessments (many-to-many)
CREATE TABLE assessment_questions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  assessment_id UUID NOT NULL REFERENCES assessments(id) ON DELETE CASCADE,
  question_id UUID NOT NULL REFERENCES questions(id),
  order_number INTEGER NOT NULL,
  points INTEGER DEFAULT 10,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE(assessment_id, question_id),
  UNIQUE(assessment_id, order_number)
);

CREATE INDEX idx_assessment_questions_assessment ON assessment_questions(assessment_id);
CREATE INDEX idx_assessment_questions_question ON assessment_questions(question_id);

-- Test cases table
CREATE TABLE test_cases (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  question_id UUID NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
  input TEXT NOT NULL,
  expected_output TEXT NOT NULL,
  is_visible BOOLEAN DEFAULT true,
  explanation TEXT,
  order_number INTEGER,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_test_cases_question ON test_cases(question_id);

-- Assessment users (invitations)
CREATE TABLE assessment_users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  assessment_id UUID NOT NULL REFERENCES assessments(id) ON DELETE CASCADE,
  user_id UUID NOT NULL REFERENCES users(id),
  token VARCHAR(500) NOT NULL UNIQUE,
  token_expiry TIMESTAMP,
  status VARCHAR(50) DEFAULT 'INVITED' CHECK (status IN ('INVITED', 'STARTED', 'COMPLETED', 'EXPIRED')),
  started_at TIMESTAMP,
  completed_at TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE(assessment_id, user_id)
);

CREATE INDEX idx_assessment_users_assessment ON assessment_users(assessment_id);
CREATE INDEX idx_assessment_users_user ON assessment_users(user_id);
CREATE INDEX idx_assessment_users_token ON assessment_users(token);
CREATE INDEX idx_assessment_users_status ON assessment_users(status);

-- Submissions table (code submissions)
CREATE TABLE submissions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  assessment_user_id UUID NOT NULL REFERENCES assessment_users(id) ON DELETE CASCADE,
  question_id UUID NOT NULL REFERENCES questions(id),
  code TEXT NOT NULL,
  language VARCHAR(50) DEFAULT 'JAVA',
  submission_number INTEGER DEFAULT 1,
  is_auto_submitted BOOLEAN DEFAULT false,
  status VARCHAR(50) DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'COMPILING', 'RUNNING', 'COMPLETED', 'FAILED')),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_submissions_assessment_user ON submissions(assessment_user_id);
CREATE INDEX idx_submissions_question ON submissions(question_id);
CREATE INDEX idx_submissions_status ON submissions(status);

-- Test case results (results for each test case)
CREATE TABLE test_case_results (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  submission_id UUID NOT NULL REFERENCES submissions(id) ON DELETE CASCADE,
  test_case_id UUID NOT NULL REFERENCES test_cases(id),
  status VARCHAR(50) NOT NULL CHECK (status IN ('PASSED', 'FAILED', 'ERROR', 'TIMEOUT')),
  actual_output TEXT,
  error_message TEXT,
  execution_time_ms INTEGER,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_test_case_results_submission ON test_case_results(submission_id);
CREATE INDEX idx_test_case_results_test_case ON test_case_results(test_case_id);

-- Submission results (overall results for a submission)
CREATE TABLE submission_results (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  submission_id UUID NOT NULL REFERENCES submissions(id) ON DELETE CASCADE UNIQUE,
  assessment_user_id UUID NOT NULL REFERENCES assessment_users(id),
  question_id UUID NOT NULL REFERENCES questions(id),
  total_test_cases INTEGER NOT NULL,
  passed_test_cases INTEGER NOT NULL DEFAULT 0,
  score INTEGER DEFAULT 0,
  percentage DECIMAL(5, 2) DEFAULT 0.00,
  passed_visible_cases INTEGER DEFAULT 0,
  passed_hidden_cases INTEGER DEFAULT 0,
  total_visible_cases INTEGER DEFAULT 0,
  total_hidden_cases INTEGER DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_submission_results_submission ON submission_results(submission_id);
CREATE INDEX idx_submission_results_assessment_user ON submission_results(assessment_user_id);
CREATE INDEX idx_submission_results_question ON submission_results(question_id);

-- Create triggers for updated_at timestamps
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = CURRENT_TIMESTAMP;
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER users_updated_at BEFORE UPDATE ON users
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER questions_updated_at BEFORE UPDATE ON questions
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER assessments_updated_at BEFORE UPDATE ON assessments
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER submissions_updated_at BEFORE UPDATE ON submissions
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER submission_results_updated_at BEFORE UPDATE ON submission_results
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Sample data for testing
INSERT INTO users (email, name, role) VALUES
('admin@epam.com', 'Admin User', 'ADMIN'),
('john.doe@epam.com', 'John Doe', 'USER'),
('jane.smith@epam.com', 'Jane Smith', 'USER');
