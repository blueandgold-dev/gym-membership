-- Chapter 5 reporting and PostgreSQL features.

ALTER TABLE member
ADD COLUMN IF NOT EXISTS notes varchar(2000);

ALTER TABLE payment
ADD COLUMN IF NOT EXISTS metadata jsonb;

CREATE INDEX IF NOT EXISTS idx_membership_status
ON membership(status);

CREATE INDEX IF NOT EXISTS idx_membership_member_status
ON membership(member_id, status);

CREATE INDEX IF NOT EXISTS idx_membership_plan_status_start
ON membership(plan_id, status, start_date);

CREATE INDEX IF NOT EXISTS idx_payment_metadata_provider
ON payment ((metadata ->> 'provider'));

CREATE INDEX IF NOT EXISTS idx_payment_gateway_status_code
ON payment ((metadata -> 'gateway' ->> 'statusCode'));

CREATE INDEX IF NOT EXISTS idx_payment_metadata_gin
ON payment
USING gin (metadata);

CREATE INDEX IF NOT EXISTS idx_member_full_text_search
ON member
USING gin (
    to_tsvector(
        'english',
        first_name || ' ' ||
        last_name || ' ' ||
        coalesce(notes, '')
    )
);

CREATE OR REPLACE VIEW membership_summary_view AS
SELECT
    membership.id AS membership_id,
    member.id AS member_id,
    member.first_name || ' ' || member.last_name AS member_name,
    plan.id AS plan_id,
    plan.name AS plan_name,
    membership.start_date,
    membership.end_date,
    membership.status
FROM membership
JOIN member
  ON member.id = membership.member_id
JOIN membership_plan plan
  ON plan.id = membership.plan_id;
