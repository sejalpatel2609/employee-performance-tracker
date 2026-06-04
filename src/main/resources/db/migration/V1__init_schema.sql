-- ============================================================
-- Employee Performance Tracker - Initial Schema Migration
-- ============================================================

-- EMPLOYEES
CREATE TABLE employees (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(150)    NOT NULL,
    department  VARCHAR(100)    NOT NULL,
    role        VARCHAR(100)    NOT NULL,
    joining_date DATE           NOT NULL,
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_joining_date CHECK (joining_date <= CURRENT_DATE)
);

CREATE INDEX idx_employees_department ON employees(department);

-- REVIEW CYCLES
CREATE TABLE review_cycles (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100)    NOT NULL UNIQUE,
    start_date  DATE            NOT NULL,
    end_date    DATE            NOT NULL,
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_cycle_dates CHECK (end_date > start_date)
);

CREATE INDEX idx_review_cycles_dates ON review_cycles(start_date, end_date);

-- PERFORMANCE REVIEWS
-- An employee CAN be reviewed multiple times per cycle (e.g. mid-cycle + end-cycle).
-- We allow this by design; the API / business layer handles deduplication if needed.
CREATE TABLE performance_reviews (
    id              BIGSERIAL PRIMARY KEY,
    employee_id     BIGINT          NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    cycle_id        BIGINT          NOT NULL REFERENCES review_cycles(id) ON DELETE CASCADE,
    rating          SMALLINT        NOT NULL,
    reviewer_notes  TEXT,
    submitted_at    TIMESTAMP       NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_rating_range CHECK (rating BETWEEN 1 AND 5)
);

CREATE INDEX idx_reviews_employee   ON performance_reviews(employee_id);
CREATE INDEX idx_reviews_cycle      ON performance_reviews(cycle_id);
-- Composite index to speed up "all reviews for employee in cycle" query
CREATE INDEX idx_reviews_emp_cycle  ON performance_reviews(employee_id, cycle_id);

-- GOALS
CREATE TABLE goals (
    id          BIGSERIAL PRIMARY KEY,
    employee_id BIGINT          NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    cycle_id    BIGINT          NOT NULL REFERENCES review_cycles(id) ON DELETE CASCADE,
    title       VARCHAR(255)    NOT NULL,
    status      VARCHAR(20)     NOT NULL DEFAULT 'pending',
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_goal_status CHECK (status IN ('pending', 'completed', 'missed'))
);

CREATE INDEX idx_goals_employee ON goals(employee_id);
CREATE INDEX idx_goals_cycle    ON goals(cycle_id);
-- For summary query: count goals by status per cycle
CREATE INDEX idx_goals_cycle_status ON goals(cycle_id, status);
