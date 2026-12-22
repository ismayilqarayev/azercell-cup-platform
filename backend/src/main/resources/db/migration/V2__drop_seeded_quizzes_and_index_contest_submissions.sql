-- Bir buraxılışda avtomatik yaradılmış hazır testlər (cavabları açıq repoda idi) və onların nəticələri. Əvvəl bunu hər
-- başlanğıcda QuizSeedCleanup edirdi; artıq təmizlənmiş bazada bu əmrlər heç nə silmir.
DELETE FROM quiz_answer WHERE attempt_id IN (
    SELECT a.id FROM quiz_attempt a JOIN quiz q ON q.id = a.quiz_id WHERE q.seed_key IS NOT NULL);
DELETE FROM quiz_attempt WHERE quiz_id IN (SELECT id FROM quiz WHERE seed_key IS NOT NULL);
DELETE FROM quiz_question_option WHERE question_id IN (
    SELECT qq.id FROM quiz_question qq JOIN quiz q ON q.id = qq.quiz_id WHERE q.seed_key IS NOT NULL);
DELETE FROM quiz_question WHERE quiz_id IN (SELECT id FROM quiz WHERE seed_key IS NOT NULL);
DELETE FROM quiz WHERE seed_key IS NOT NULL;
ALTER TABLE quiz DROP COLUMN IF EXISTS seed_key;

-- Reytinq hər açıq səhifədən 15 saniyədə bir soruşulur; Postgres xarici açarlar üçün indeks yaratmır.
CREATE INDEX IF NOT EXISTS idx_contest_submission_contest ON contest_submission (contest_id, submitted_at);
