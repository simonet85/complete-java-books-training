DELETE FROM reservation;
SELECT COUNT(*) AS reservations FROM reservation;

ROLLBACK;
SELECT COUNT(*) AS reservations FROM reservation;
