-- Optional demo records. Run once, after schema.sql.
USE student_db;

INSERT INTO StudentMarks (StudentName, Subject, Marks, ExamDate) VALUES
('Aarav Sharma', 'Mathematics', 92, '2026-11-10'),
('Priya Nair',   'Science',     78, '2026-11-11'),
('Rahul Verma',  'English',     35, '2026-11-12'),
('Sneha Reddy',  'Mathematics', 85, '2026-11-10'),
('Imran Khan',   'Science',     64, '2026-11-11'),
('Ananya Das',   'English',     49, '2026-11-12');
