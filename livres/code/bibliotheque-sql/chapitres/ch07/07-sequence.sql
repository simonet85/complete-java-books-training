CREATE SEQUENCE carte_seq START WITH 7;

SELECT 'C-' || LPAD(carte_seq.NEXTVAL, 3, '0') AS nouvelle_carte FROM dual;
SELECT 'C-' || LPAD(carte_seq.NEXTVAL, 3, '0') AS nouvelle_carte FROM dual;
